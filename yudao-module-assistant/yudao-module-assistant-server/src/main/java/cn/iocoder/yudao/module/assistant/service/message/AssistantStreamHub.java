package cn.iocoder.yudao.module.assistant.service.message;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 单机进程内流式广播：算法任务写事件，多个 SSE 订阅者（首连 / resume）共用。
 */
@Component
@Slf4j
public class AssistantStreamHub {

    private final ConcurrentHashMap<Long, Channel> channels = new ConcurrentHashMap<>();

    public void open(Long messageId) {
        open(messageId, 0L);
    }

    /** @param startSeq 已落库的最大 seq；决策续流时从该值接着编号，避免唯一键冲突 */
    public void open(Long messageId, long startSeq) {
        if (messageId == null) {
            return;
        }
        Channel channel = new Channel();
        if (startSeq > 0) {
            channel.seq.set(startSeq);
        }
        channels.put(messageId, channel);
    }

    public boolean hasChannel(Long messageId) {
        Channel channel = channels.get(messageId);
        return channel != null && !channel.finished;
    }

    public AtomicLong seqCounter(Long messageId) {
        Channel channel = channels.get(messageId);
        return channel == null ? null : channel.seq;
    }

    public void subscribe(Long messageId, SseEmitter emitter) {
        if (messageId == null || emitter == null) {
            return;
        }
        Channel channel = channels.get(messageId);
        if (channel == null || channel.finished) {
            return;
        }
        attach(channel, emitter);
    }

    /**
     * resume：先订阅再由调用方重放 DB，减小漏事件窗口；前端按 seq 去重。
     */
    public boolean subscribeIfLive(Long messageId, SseEmitter emitter) {
        Channel channel = channels.get(messageId);
        if (channel == null || channel.finished) {
            return false;
        }
        attach(channel, emitter);
        return true;
    }

    public void publish(Long messageId, long seq, String event, String dataJson) {
        Channel channel = channels.get(messageId);
        if (channel == null) {
            return;
        }
        List<SseEmitter> dead = new ArrayList<>();
        for (SseEmitter emitter : channel.subscribers) {
            try {
                send(emitter, seq, event, dataJson);
            } catch (Exception ex) {
                dead.add(emitter);
            }
        }
        if (!dead.isEmpty()) {
            channel.subscribers.removeAll(dead);
        }
    }

    public void complete(Long messageId) {
        if (messageId == null) {
            return;
        }
        Channel channel = channels.remove(messageId);
        if (channel == null) {
            return;
        }
        channel.finished = true;
        for (SseEmitter emitter : channel.subscribers) {
            try {
                emitter.complete();
            } catch (Exception ignored) {
                // already gone
            }
        }
        channel.subscribers.clear();
    }

    public static void send(SseEmitter emitter, long seq, String event, String dataJson) throws IOException {
        emitter.send(SseEmitter.event()
                .id(String.valueOf(seq))
                .name(event)
                .data(dataJson == null ? "null" : dataJson));
    }

    private void attach(Channel channel, SseEmitter emitter) {
        channel.subscribers.add(emitter);
        emitter.onCompletion(() -> channel.subscribers.remove(emitter));
        emitter.onTimeout(() -> channel.subscribers.remove(emitter));
        emitter.onError(ex -> channel.subscribers.remove(emitter));
    }

    private static final class Channel {
        private final AtomicLong seq = new AtomicLong(0);
        private final CopyOnWriteArrayList<SseEmitter> subscribers = new CopyOnWriteArrayList<>();
        private volatile boolean finished;
    }

}
