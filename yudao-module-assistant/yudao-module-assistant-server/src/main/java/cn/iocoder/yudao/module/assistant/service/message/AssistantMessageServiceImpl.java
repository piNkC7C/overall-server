package cn.iocoder.yudao.module.assistant.service.message;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.algorithm.core.AlgorithmHttpClient;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import cn.iocoder.yudao.framework.tenant.core.util.TenantUtils;
import cn.iocoder.yudao.module.assistant.controller.admin.message.vo.AssistantDecisionReqVO;
import cn.iocoder.yudao.module.assistant.controller.admin.message.vo.AssistantFileVO;
import cn.iocoder.yudao.module.assistant.controller.admin.message.vo.AssistantMessageRespVO;
import cn.iocoder.yudao.module.assistant.controller.admin.message.vo.AssistantMessageSendReqVO;
import cn.iocoder.yudao.module.assistant.dal.dataobject.conversation.AssistantConversationDO;
import cn.iocoder.yudao.module.assistant.dal.dataobject.message.AssistantMessageDO;
import cn.iocoder.yudao.module.assistant.dal.dataobject.message.AssistantMessageEventDO;
import cn.iocoder.yudao.module.assistant.dal.mysql.conversation.AssistantConversationMapper;
import cn.iocoder.yudao.module.assistant.dal.mysql.message.AssistantMessageEventMapper;
import cn.iocoder.yudao.module.assistant.dal.mysql.message.AssistantMessageMapper;
import cn.iocoder.yudao.module.assistant.service.conversation.AssistantConversationService;
import jakarta.annotation.PreDestroy;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.assistant.enums.AssistantMessageRoleEnum.ASSISTANT;
import static cn.iocoder.yudao.module.assistant.enums.AssistantMessageRoleEnum.USER;
import cn.iocoder.yudao.module.assistant.enums.AssistantConversationRunStatusEnum;
import static cn.iocoder.yudao.module.assistant.enums.AssistantMessageStatusEnum.AWAITING;
import static cn.iocoder.yudao.module.assistant.enums.AssistantMessageStatusEnum.DONE;
import static cn.iocoder.yudao.module.assistant.enums.AssistantMessageStatusEnum.ERROR;
import static cn.iocoder.yudao.module.assistant.enums.AssistantMessageStatusEnum.GENERATING;
import static cn.iocoder.yudao.module.assistant.enums.AssistantMessageStatusEnum.STOPPED;
import static cn.iocoder.yudao.module.assistant.enums.ErrorCodeConstants.AGENT_SESSION_FAILED;
import static cn.iocoder.yudao.module.assistant.enums.ErrorCodeConstants.MESSAGE_REQUIRED;

/**
 * 助手消息：系统会话落库；算法仅转发 messages / decision，并透传登录 token + tenant-id。
 */
@Service
@Validated
@Slf4j
public class AssistantMessageServiceImpl implements AssistantMessageService {

    @Resource
    private AssistantMessageMapper messageMapper;
    @Resource
    private AssistantMessageEventMapper messageEventMapper;
    @Resource
    private AssistantConversationMapper conversationMapper;
    @Resource
    private AssistantConversationService conversationService;
    @Resource
    private AssistantAlgorithmClient algorithmClient;
    @Resource
    private AssistantStreamHub streamHub;
    @Resource
    private AssistantAgentTokenIssuer agentTokenIssuer;

    private final ExecutorService executor = Executors.newCachedThreadPool(runnable -> {
        Thread thread = new Thread(runnable, "assistant-stream");
        thread.setDaemon(true);
        return thread;
    });
    private final ConcurrentHashMap<Long, AtomicBoolean> stops = new ConcurrentHashMap<>();

    @PreDestroy
    public void shutdown() {
        executor.shutdownNow();
    }

    @Override
    public List<AssistantMessageRespVO> getMyList(Long conversationId, Long userId) {
        conversationService.validateMy(conversationId, userId);
        // 打开会话 = 已读
        conversationService.markRead(conversationId, userId);
        List<AssistantMessageRespVO> result = new ArrayList<>();
        for (AssistantMessageDO message : messageMapper.selectListByConversationId(conversationId)) {
            result.add(toResp(message));
        }
        return result;
    }

    @Override
    public void stopMy(Long conversationId, Long userId) {
        conversationService.validateMy(conversationId, userId);
        AtomicBoolean stop = stops.get(conversationId);
        if (stop != null) {
            stop.set(true);
        }
        // 先关掉 Hub，避免订阅者一直挂着
        for (AssistantMessageDO row : messageMapper.selectListByConversationId(conversationId)) {
            if (row.getStatus() != null && row.getStatus() == GENERATING) {
                streamHub.complete(row.getId());
            }
        }
        messageMapper.stopGenerating(conversationId);
        conversationService.syncRunState(conversationId, AssistantConversationRunStatusEnum.IDLE, false);
    }

    @Override
    public SseEmitter sendStream(AssistantMessageSendReqVO reqVO, Long userId) {
        String content = StrUtil.trim(reqVO.getContent());
        if (StrUtil.isEmpty(content)) {
            throw exception(MESSAGE_REQUIRED);
        }
        // 请求线程解析 Locale（Accept-Language）；异步任务只带字符串，避免丢 Locale
        String lang = AlgorithmHttpClient.resolveAssistantLanguage();
        boolean chinese = AlgorithmHttpClient.isChineseLocale();
        Long tenantId = TenantContextHolder.getTenantId();
        AssistantConversationDO conversation = prepareConversation(reqVO.getConversationId(), userId, content);
        // 算法凭证：本次流专用 token，流结束撤销；签发失败直接报错，不回退用户 token
        String agentToken = agentTokenIssuer.issue(userId);
        try {
            String agentSessionId = ensureAgentSession(conversation, agentToken, tenantId, chinese);
            Long conversationId = conversation.getId();
            log.info("[sendStream][conversation({}) language={}]", conversationId, lang);

            AtomicBoolean stop = armStop(conversationId);
            messageMapper.stopGenerating(conversationId);

            AssistantMessageDO userMessage = new AssistantMessageDO();
            userMessage.setConversationId(conversationId);
            userMessage.setUserId(userId);
            userMessage.setRole(USER);
            userMessage.setContent(content);
            userMessage.setStatus(DONE);
            userMessage.setFiles(toJson(reqVO.getFiles()));
            messageMapper.insert(userMessage);

            AssistantMessageDO assistantMessage = new AssistantMessageDO();
            assistantMessage.setConversationId(conversationId);
            assistantMessage.setUserId(userId);
            assistantMessage.setRole(ASSISTANT);
            assistantMessage.setContent("");
            assistantMessage.setReasoning("");
            assistantMessage.setStatus(GENERATING);
            assistantMessage.setPayload(JsonUtils.toJsonString(Map.of("segments", List.of())));
            assistantMessage.setStreamSeq(0L);
            messageMapper.insert(assistantMessage);
            // 客户端可随时断开 SSE；任务继续写库 + Hub 广播，靠 resume-stream / 轮询续看
            conversationService.syncRunState(conversationId, AssistantConversationRunStatusEnum.GENERATING, false);

            SseEmitter emitter = new SseEmitter(0L);
            streamHub.open(assistantMessage.getId());
            streamHub.subscribe(assistantMessage.getId(), emitter);
            Runnable task = () -> {
                try {
                    runAgentStream(conversationId, userMessage.getId(), assistantMessage.getId(),
                            userId, stop, chinese, lang, agentToken, tenantId, agentSessionId, true, content, null);
                } finally {
                    agentTokenIssuer.revoke(agentToken);
                }
            };
            executor.execute(() -> {
                if (tenantId != null) {
                    TenantUtils.execute(tenantId, task);
                } else {
                    task.run();
                }
            });
            return emitter;
        } catch (RuntimeException ex) {
            // 任务未交给执行器，这里负责撤销
            agentTokenIssuer.revoke(agentToken);
            throw ex;
        }
    }

    @Override
    public SseEmitter decisionStream(AssistantDecisionReqVO reqVO, Long userId) {
        String lang = AlgorithmHttpClient.resolveAssistantLanguage();
        boolean chinese = AlgorithmHttpClient.isChineseLocale();
        Long tenantId = TenantContextHolder.getTenantId();
        AssistantConversationDO conversation = conversationService.validateMy(reqVO.getConversationId(), userId);
        String agentToken = agentTokenIssuer.issue(userId);
        try {
            String agentSessionId = ensureAgentSession(conversation, agentToken, tenantId, chinese);
            AssistantMessageDO assistantMessage = messageMapper.selectById(reqVO.getMessageId());
            if (assistantMessage == null
                    || !conversation.getId().equals(assistantMessage.getConversationId())
                    || !ASSISTANT.equals(assistantMessage.getRole())) {
                throw exception(MESSAGE_REQUIRED);
            }
            log.info("[decisionStream][conversation({}) language={}]", conversation.getId(), lang);

            AtomicBoolean stop = armStop(conversation.getId());
            assistantMessage.setStatus(GENERATING);
            messageMapper.updateById(assistantMessage);
            conversationService.syncRunState(conversation.getId(), AssistantConversationRunStatusEnum.GENERATING, false);

            Map<String, Object> body = new LinkedHashMap<>();
            body.put("approve", Boolean.TRUE.equals(reqVO.getApprove()));
            if (Boolean.TRUE.equals(reqVO.getApprove()) && reqVO.getArgs() != null) {
                body.put("args", reqVO.getArgs());
            }
            if (!Boolean.TRUE.equals(reqVO.getApprove()) && StrUtil.isNotBlank(reqVO.getFeedback())) {
                body.put("feedback", reqVO.getFeedback());
            }

            SseEmitter emitter = new SseEmitter(0L);
            Long conversationId = conversation.getId();
            Long assistantMessageId = assistantMessage.getId();
            long startSeq = assistantMessage.getStreamSeq() == null ? 0L : assistantMessage.getStreamSeq();
            streamHub.open(assistantMessageId, startSeq);
            streamHub.subscribe(assistantMessageId, emitter);
            Runnable task = () -> {
                try {
                    runAgentStream(conversationId, null, assistantMessageId,
                            userId, stop, chinese, lang, agentToken, tenantId, agentSessionId, false, null, body);
                } finally {
                    agentTokenIssuer.revoke(agentToken);
                }
            };
            executor.execute(() -> {
                if (tenantId != null) {
                    TenantUtils.execute(tenantId, task);
                } else {
                    task.run();
                }
            });
            return emitter;
        } catch (RuntimeException ex) {
            agentTokenIssuer.revoke(agentToken);
            throw ex;
        }
    }

    @Override
    public SseEmitter resumeStream(Long conversationId, Long messageId, Long afterSeq, Long userId) {
        conversationService.validateMy(conversationId, userId);
        AssistantMessageDO message = messageMapper.selectById(messageId);
        if (message == null
                || !conversationId.equals(message.getConversationId())
                || !ASSISTANT.equals(message.getRole())) {
            throw exception(MESSAGE_REQUIRED);
        }
        long after = afterSeq == null ? 0L : afterSeq;
        SseEmitter emitter = new SseEmitter(0L);
        Long tenantId = TenantContextHolder.getTenantId();
        Runnable task = () -> {
            try {
                // 先挂直播再重放，漏事件由前端 seq 去重
                boolean live = streamHub.subscribeIfLive(messageId, emitter);
                List<AssistantMessageEventDO> events = messageEventMapper.selectAfterSeq(messageId, after);
                for (AssistantMessageEventDO ev : events) {
                    AssistantStreamHub.send(emitter, ev.getSeq(), ev.getEvent(), ev.getData());
                }
                AssistantMessageDO latest = messageMapper.selectById(messageId);
                Integer st = latest == null ? null : latest.getStatus();
                boolean busy = st != null && (st == GENERATING || st == AWAITING);
                if (busy && (live || streamHub.hasChannel(messageId))) {
                    if (!live) {
                        streamHub.subscribeIfLive(messageId, emitter);
                    }
                    // 等 Hub.complete
                    return;
                }
                emitter.complete();
            } catch (Exception ex) {
                log.warn("[resumeStream][conversation({}) message({}) 续订失败]", conversationId, messageId, ex);
                try {
                    emitter.completeWithError(ex);
                } catch (Exception ignored) {
                    // gone
                }
            }
        };
        executor.execute(() -> {
            if (tenantId != null) {
                TenantUtils.execute(tenantId, task);
            } else {
                task.run();
            }
        });
        return emitter;
    }


    private AtomicBoolean armStop(Long conversationId) {
        AtomicBoolean stop = new AtomicBoolean(false);
        AtomicBoolean previous = stops.put(conversationId, stop);
        if (previous != null) {
            previous.set(true);
        }
        return stop;
    }

    private void runAgentStream(Long conversationId, Long userMessageId, Long assistantMessageId,
                                Long userId, AtomicBoolean stop, boolean chinese, String language, String accessToken, Long tenantId,
                                String agentSessionId, boolean sendMessage, String content, Map<String, Object> decisionBody) {
        StringBuilder reasoning = new StringBuilder();
        StringBuilder text = new StringBuilder();
        List<Map<String, Object>> segments = new ArrayList<>();
        AtomicReference<Object> approval = new AtomicReference<>(null);
        // 必须从 GENERATING 起：若初始 DONE，工具立刻 flush 会误标 idle+未读
        int[] status = {GENERATING};
        String[] error = {null};
        int[] ticks = {0};

        AtomicLong seqCounter = streamHub.seqCounter(assistantMessageId);
        if (seqCounter == null) {
            streamHub.open(assistantMessageId);
            seqCounter = streamHub.seqCounter(assistantMessageId);
        }
        final AtomicLong seq = seqCounter;

        Map<String, Object> start = new HashMap<>();
        start.put("conversationId", conversationId);
        if (userMessageId != null) {
            start.put("userMessageId", userMessageId);
        }
        start.put("assistantMessageId", assistantMessageId);
        publishEvent(conversationId, assistantMessageId, seq, "start", start, userId);

        AssistantMessageDO existing = messageMapper.selectById(assistantMessageId);
        if (existing != null) {
            if (StrUtil.isNotBlank(existing.getReasoning())) {
                reasoning.append(existing.getReasoning());
            }
            if (StrUtil.isNotBlank(existing.getContent())) {
                text.append(existing.getContent());
            }
            Map<String, Object> payload = parsePayload(existing.getPayload());
            Object segs = payload.get("segments");
            if (segs instanceof List<?> list) {
                for (Object item : list) {
                    if (item instanceof Map<?, ?> map) {
                        segments.add(new LinkedHashMap<>((Map<String, Object>) map));
                    }
                }
            }
            if (payload.get("approval") != null) {
                approval.set(payload.get("approval"));
            }
        }

        // 文本增量先缓冲成较长一段再发，前端再自适应吐字
        final AssistantDeltaCoalescer coalescer = new AssistantDeltaCoalescer(
                (deltaType, deltaText) -> publishEvent(conversationId, assistantMessageId, seq, deltaType, deltaText, userId),
                runnable -> {
                    if (tenantId != null) {
                        TenantUtils.execute(tenantId, runnable);
                    } else {
                        runnable.run();
                    }
                });

        try {
            AssistantAlgorithmClient.Listener listener = new AssistantAlgorithmClient.Listener() {
                @Override
                public void onEvent(String type, Object data) {
                    if (cancelled()) {
                        return;
                    }
                    // 结构/终态事件前先冲掉文本缓冲，保证 seq 顺序
                    if (!"thinking".equals(type) && !"content".equals(type)) {
                        coalescer.flush();
                    }
                    // 结构事件立刻落消息快照；所有事件都写 event 表并广播
                    boolean flushNow = false;
                    switch (type) {
                        case "thinking" -> {
                            String delta = data == null ? "" : String.valueOf(data);
                            if (StrUtil.isBlank(delta)) {
                                return;
                            }
                            reasoning.append(delta);
                            coalescer.add("thinking", delta);
                        }
                        case "content" -> {
                            String delta = data == null ? "" : String.valueOf(data);
                            if (StrUtil.isBlank(delta)) {
                                return;
                            }
                            appendTextSegment(segments, delta);
                            text.append(delta);
                            coalescer.add("content", delta);
                        }
                        case "tool_call" -> {
                            Map<String, Object> tool = castMap(data);
                            if (tool.get("state") == null) {
                                tool.put("state", "running");
                            }
                            Map<String, Object> toolSeg = new LinkedHashMap<>();
                            toolSeg.put("type", "tool");
                            toolSeg.put("tool", tool);
                            segments.add(toolSeg);
                            segments.add(newSegmentText(""));
                            approval.set(null);
                            publishEvent(conversationId, assistantMessageId, seq, "tool_call", tool, userId);
                            flushNow = true;
                        }
                        case "tool_result" -> {
                            Map<String, Object> resultEvent = castMap(data);
                            applyToolResult(segments, resultEvent);
                            if (approval.get() instanceof Map<?, ?> ap
                                    && String.valueOf(ap.get("id")).equals(String.valueOf(resultEvent.get("id")))) {
                                approval.set(null);
                            }
                            publishEvent(conversationId, assistantMessageId, seq, "tool_result", resultEvent, userId);
                            flushNow = true;
                        }
                        case "approval_required" -> {
                            Map<String, Object> card = castMap(data);
                            approval.set(card);
                            ensureToolForApproval(segments, card);
                            status[0] = AWAITING;
                            publishEvent(conversationId, assistantMessageId, seq, "approval_required", card, userId);
                            flushNow = true;
                        }
                        case "done" -> {
                            Map<String, Object> done = castMap(data);
                            if (Boolean.TRUE.equals(done.get("awaiting_approval"))) {
                                status[0] = AWAITING;
                            } else if (status[0] == GENERATING || status[0] == DONE) {
                                status[0] = DONE;
                            }
                            publishEvent(conversationId, assistantMessageId, seq, "done",
                                    done.isEmpty() ? Map.of("stopped", false) : done, userId);
                            flushNow = true;
                        }
                        case "error" -> {
                            status[0] = ERROR;
                            error[0] = data == null ? null : String.valueOf(data);
                            publishEvent(conversationId, assistantMessageId, seq, "error", error[0], userId);
                            flushNow = true;
                        }
                        default -> {
                        }
                    }
                    int persistStatus = persistStatusOf(status[0]);
                    if (flushNow) {
                        save(conversationId, assistantMessageId, reasoning.toString(), text.toString(), segments,
                                approval.get(), persistStatus, userId);
                        ticks[0] = 0;
                    } else {
                        maybeFlush(ticks, conversationId, assistantMessageId, reasoning, text, segments, approval.get(),
                                persistStatus, userId);
                    }
                }

                @Override
                public boolean cancelled() {
                    return stop.get();
                }
            };

            if (sendMessage) {
                algorithmClient.streamMessages(agentSessionId, content, language, accessToken, tenantId, listener, chinese);
            } else {
                algorithmClient.streamDecision(agentSessionId, decisionBody, language, accessToken, tenantId, listener, chinese);
            }
            if (stop.get() && status[0] != ERROR && status[0] != AWAITING) {
                status[0] = STOPPED;
            }
            if (status[0] == GENERATING) {
                status[0] = DONE;
            }
        } catch (Exception ex) {
            log.warn("[runAgentStream][对话({}) 转发失败]", conversationId, ex);
            status[0] = ERROR;
            error[0] = chinese ? "算法服务调用失败，请重试。" : "The algorithm service failed. Try again.";
            coalescer.flush();
            publishEvent(conversationId, assistantMessageId, seq, "error", error[0], userId);
        } finally {
            coalescer.flush();
            save(conversationId, assistantMessageId, reasoning.toString(), text.toString(), segments, approval.get(),
                    status[0], userId);
            if (status[0] == STOPPED) {
                publishEvent(conversationId, assistantMessageId, seq, "done", Map.of("stopped", true), userId);
            }
            stops.remove(conversationId, stop);
            streamHub.complete(assistantMessageId);
        }
    }

    /** seq++ → 事件表 → 更新 stream_seq → Hub 广播 */
    private void publishEvent(Long conversationId, Long messageId, AtomicLong seqCounter,
                              String event, Object data, Long userId) {
        if (seqCounter == null) {
            return;
        }
        long seq = seqCounter.incrementAndGet();
        String dataJson = JsonUtils.toJsonString(data);
        try {
            AssistantMessageEventDO row = new AssistantMessageEventDO();
            row.setMessageId(messageId);
            row.setConversationId(conversationId);
            row.setSeq(seq);
            row.setEvent(event);
            row.setData(dataJson);
            if (userId != null) {
                row.setCreator(String.valueOf(userId));
                row.setUpdater(String.valueOf(userId));
            }
            messageEventMapper.insert(row);

            AssistantMessageDO upd = new AssistantMessageDO();
            upd.setId(messageId);
            upd.setStreamSeq(seq);
            messageMapper.updateById(upd);
        } catch (Exception ex) {
            log.warn("[publishEvent][message({}) seq={} 落库失败]", messageId, seq, ex);
        }
        streamHub.publish(messageId, seq, event, dataJson);
    }

    private String ensureAgentSession(AssistantConversationDO conversation, String accessToken,
                                      Long tenantId, boolean chinese) {
        if (StrUtil.isNotBlank(conversation.getAgentSessionId())) {
            return conversation.getAgentSessionId();
        }
        try {
            String sessionId = algorithmClient.createSession(accessToken, tenantId, chinese);
            AssistantConversationDO update = new AssistantConversationDO();
            update.setId(conversation.getId());
            update.setAgentSessionId(sessionId);
            conversationMapper.updateById(update);
            conversation.setAgentSessionId(sessionId);
            return sessionId;
        } catch (Exception ex) {
            log.warn("[ensureAgentSession][conversation({}) 创建算法会话失败]", conversation.getId(), ex);
            throw exception(AGENT_SESSION_FAILED);
        }
    }

    private void maybeFlush(int[] ticks, Long conversationId, Long messageId, StringBuilder reasoning,
                            StringBuilder content, List<Map<String, Object>> segments, Object approval,
                            int status, Long userId) {
        // 思考/正文节流：约每 5 个增量落一次，断连后续看少丢字
        if (++ticks[0] % 5 != 0) {
            return;
        }
        save(conversationId, messageId, reasoning.toString(), content.toString(), segments, approval, status, userId);
    }

    /** done/error 按终态落库，避免结构 flush 把已完成又写成 GENERATING */
    private static int persistStatusOf(int status) {
        if (status == AWAITING || status == DONE || status == ERROR || status == STOPPED) {
            return status;
        }
        return GENERATING;
    }

    private void save(Long conversationId, Long messageId, String reasoning, String content,
                      List<Map<String, Object>> segments, Object approval, int status, Long userId) {
        try {
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("segments", segments == null ? List.of() : segments);
            if (approval != null) {
                payload.put("approval", approval);
            }
            AssistantMessageDO update = new AssistantMessageDO();
            update.setId(messageId);
            update.setReasoning(reasoning);
            update.setContent(content);
            update.setStatus(status);
            update.setPayload(JsonUtils.toJsonString(payload));
            update.setUpdater(String.valueOf(userId));
            messageMapper.updateById(update);
            syncConversationRunState(conversationId, status);
        } catch (Exception ex) {
            log.warn("[save][消息({}) 回写失败]", messageId, ex);
        }
    }

    private void syncConversationRunState(Long conversationId, int messageStatus) {
        if (conversationId == null) {
            return;
        }
        if (messageStatus == GENERATING) {
            conversationService.syncRunState(conversationId, AssistantConversationRunStatusEnum.GENERATING, false);
        } else if (messageStatus == AWAITING) {
            // 待确认：黄点；不算「未读蓝点」
            conversationService.syncRunState(conversationId, AssistantConversationRunStatusEnum.AWAITING, false);
        } else if (messageStatus == DONE || messageStatus == ERROR || messageStatus == STOPPED) {
            // 完成且用户可能已离开：标未读，回页靠蓝点提示
            conversationService.syncRunState(conversationId, AssistantConversationRunStatusEnum.IDLE, true);
        }
    }

    private AssistantConversationDO prepareConversation(Long conversationId, Long userId, String content) {
        if (conversationId == null) {
            AssistantConversationDO conversation = new AssistantConversationDO();
            conversation.setUserId(userId);
            conversation.setTitle(brief(content, 40));
            conversation.setPreview(brief(content, 200));
            conversationMapper.insert(conversation);
            return conversation;
        }
        AssistantConversationDO conversation = conversationService.validateMy(conversationId, userId);
        touchConversationTitle(conversation.getId(), content, userId);
        conversation.setTitle(brief(content, 40));
        conversation.setPreview(brief(content, 200));
        return conversation;
    }

    private void touchConversationTitle(Long conversationId, String content, Long userId) {
        if (conversationId == null || StrUtil.isBlank(content)) {
            return;
        }
        AssistantConversationDO update = new AssistantConversationDO();
        update.setId(conversationId);
        update.setTitle(brief(content, 40));
        update.setPreview(brief(content, 200));
        update.setUpdater(String.valueOf(userId));
        conversationMapper.updateById(update);
    }

    private static void appendTextSegment(List<Map<String, Object>> segments, String delta) {
        if (segments.isEmpty() || !"text".equals(segments.get(segments.size() - 1).get("type"))) {
            segments.add(newSegmentText(delta));
            return;
        }
        Map<String, Object> last = segments.get(segments.size() - 1);
        last.put("content", String.valueOf(last.getOrDefault("content", "")) + delta);
    }

    private static Map<String, Object> newSegmentText(String content) {
        Map<String, Object> seg = new LinkedHashMap<>();
        seg.put("type", "text");
        seg.put("content", content == null ? "" : content);
        return seg;
    }

    @SuppressWarnings("unchecked")
    private static void applyToolResult(List<Map<String, Object>> segments, Map<String, Object> resultEvent) {
        String id = String.valueOf(resultEvent.get("id"));
        for (Map<String, Object> seg : segments) {
            if (!"tool".equals(seg.get("type"))) {
                continue;
            }
            Object toolObj = seg.get("tool");
            if (!(toolObj instanceof Map<?, ?> toolMap)) {
                continue;
            }
            if (!id.equals(String.valueOf(toolMap.get("id")))) {
                continue;
            }
            Map<String, Object> tool = (Map<String, Object>) toolMap;
            tool.put("result", resultEvent.get("result"));
            Object result = resultEvent.get("result");
            if (result instanceof Map<?, ?> rm && Boolean.TRUE.equals(rm.get("rejected"))) {
                tool.put("state", "rejected");
            } else {
                tool.put("state", "done");
            }
            tool.remove("approval");
            return;
        }
    }

    @SuppressWarnings("unchecked")
    private static void ensureToolForApproval(List<Map<String, Object>> segments, Map<String, Object> card) {
        String id = String.valueOf(card.get("id"));
        for (Map<String, Object> seg : segments) {
            if (!"tool".equals(seg.get("type"))) {
                continue;
            }
            Object toolObj = seg.get("tool");
            if (toolObj instanceof Map<?, ?> toolMap && id.equals(String.valueOf(toolMap.get("id")))) {
                Map<String, Object> tool = (Map<String, Object>) toolMap;
                tool.put("approval", card);
                tool.put("state", "running");
                return;
            }
        }
        Map<String, Object> tool = new LinkedHashMap<>(card);
        tool.put("write", true);
        tool.put("state", "running");
        tool.put("approval", card);
        Map<String, Object> toolSeg = new LinkedHashMap<>();
        toolSeg.put("type", "tool");
        toolSeg.put("tool", tool);
        segments.add(toolSeg);
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> castMap(Object data) {
        if (data instanceof Map<?, ?> map) {
            return new LinkedHashMap<>((Map<String, Object>) map);
        }
        return new LinkedHashMap<>();
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> parsePayload(String json) {
        if (StrUtil.isBlank(json)) {
            return new LinkedHashMap<>();
        }
        try {
            Map<String, Object> map = JsonUtils.parseObject(json, Map.class);
            return map == null ? new LinkedHashMap<>() : map;
        } catch (RuntimeException ex) {
            return new LinkedHashMap<>();
        }
    }

    private AssistantMessageRespVO toResp(AssistantMessageDO message) {
        AssistantMessageRespVO resp = new AssistantMessageRespVO();
        resp.setId(message.getId());
        resp.setConversationId(message.getConversationId());
        resp.setRole(message.getRole());
        resp.setContent(message.getContent());
        resp.setReasoning(message.getReasoning());
        resp.setStatus(message.getStatus());
        resp.setFiles(parseFiles(message.getFiles()));
        resp.setPayload(parsePayload(message.getPayload()));
        resp.setStreamSeq(message.getStreamSeq() == null ? 0L : message.getStreamSeq());
        resp.setCreateTime(message.getCreateTime());
        return resp;
    }

    private String toJson(List<AssistantFileVO> files) {
        if (CollUtil.isEmpty(files)) {
            return null;
        }
        return JsonUtils.toJsonString(files);
    }

    private List<AssistantFileVO> parseFiles(String json) {
        if (StrUtil.isBlank(json)) {
            return List.of();
        }
        try {
            List<AssistantFileVO> files = JsonUtils.parseArray(json, AssistantFileVO.class);
            return files == null ? List.of() : files;
        } catch (RuntimeException ex) {
            return List.of();
        }
    }

    private static String brief(String text, int max) {
        String normalized = text.strip().replaceAll("\\s+", " ");
        return normalized.length() <= max ? normalized : normalized.substring(0, max);
    }

}
