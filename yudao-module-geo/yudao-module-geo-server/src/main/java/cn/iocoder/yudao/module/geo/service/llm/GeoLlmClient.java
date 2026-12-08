package cn.iocoder.yudao.module.geo.service.llm;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.iocoder.yudao.module.geo.dal.dataobject.aimodel.GeoAiModelDO;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 第三方 OpenAI-compatible Chat / Embeddings 客户端（对齐 fzgeo 编排契约）。
 */
@Component
@Slf4j
public class GeoLlmClient {

    @Data
    public static class ChatMessage {
        private String role;
        private String content;

        public static ChatMessage of(String role, String content) {
            ChatMessage m = new ChatMessage();
            m.setRole(role);
            m.setContent(content);
            return m;
        }
    }

    public String chat(GeoAiModelDO model, String userPrompt) {
        return chat(model, List.of(ChatMessage.of("user", userPrompt)));
    }

    public String chat(GeoAiModelDO model, String systemPrompt, String userPrompt) {
        List<ChatMessage> messages = new ArrayList<>();
        if (StrUtil.isNotBlank(systemPrompt)) {
            messages.add(ChatMessage.of("system", systemPrompt));
        }
        messages.add(ChatMessage.of("user", userPrompt));
        return chat(model, messages);
    }

    public String chat(GeoAiModelDO model, List<ChatMessage> messages) {
        String base = normalizeBase(model.getApiUrl());
        JSONObject body = new JSONObject();
        body.set("model", model.getModelId());
        JSONArray arr = new JSONArray();
        for (ChatMessage message : messages) {
            arr.add(new JSONObject().set("role", message.getRole()).set("content", message.getContent()));
        }
        body.set("messages", arr);
        if (model.getMaxTokens() != null && model.getMaxTokens() > 0) {
            body.set("max_tokens", model.getMaxTokens());
        }
        try (HttpResponse response = HttpRequest.post(base + "/chat/completions")
                .header("Authorization", "Bearer " + StrUtil.nullToEmpty(model.getApiKey()))
                .header("Content-Type", "application/json")
                .timeout(120_000)
                .body(body.toString())
                .execute()) {
            if (!response.isOk()) {
                throw new IllegalStateException("LLM chat HTTP " + response.getStatus() + ": " + StrUtil.maxLength(response.body(), 500));
            }
            JSONObject json = JSONUtil.parseObj(response.body());
            return json.getByPath("choices[0].message.content", String.class);
        }
    }

    public String embed(GeoAiModelDO model, String input) {
        String base = normalizeBase(model.getApiUrl());
        JSONObject body = new JSONObject();
        body.set("model", model.getModelId());
        body.set("input", input);
        try (HttpResponse response = HttpRequest.post(base + "/embeddings")
                .header("Authorization", "Bearer " + StrUtil.nullToEmpty(model.getApiKey()))
                .header("Content-Type", "application/json")
                .timeout(120_000)
                .body(body.toString())
                .execute()) {
            if (!response.isOk()) {
                throw new IllegalStateException("LLM embed HTTP " + response.getStatus() + ": " + StrUtil.maxLength(response.body(), 500));
            }
            return response.body();
        }
    }

    private static String normalizeBase(String apiUrl) {
        String base = StrUtil.removeSuffix(StrUtil.nullToEmpty(apiUrl).trim(), "/");
        if (base.endsWith("/v1")) {
            return base;
        }
        if (base.endsWith("/chat/completions")) {
            return StrUtil.removeSuffix(base, "/chat/completions");
        }
        return base + "/v1";
    }

}
