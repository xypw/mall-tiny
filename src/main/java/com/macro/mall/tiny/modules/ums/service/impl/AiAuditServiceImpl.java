package com.macro.mall.tiny.modules.ums.service.impl;

import com.macro.mall.tiny.modules.ums.service.AiAuditService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class AiAuditServiceImpl implements AiAuditService {

    private static final Logger LOGGER = LoggerFactory.getLogger(AiAuditServiceImpl.class);

    private final ChatClient chatClient;

    public AiAuditServiceImpl(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    @Override
    public String analyzeLoginRisk(String ip, String address, String userAgent) {
        String prompt = String.format(
                "你是一名网络安全专家。请分析以下后台管理员的登录信息：\n" +
                        "- IP地址: %s\n" +
                        "- 地理位置: %s\n" +
                        "- 设备信息: %s\n\n" +
                        "请给出一个简短的安全评估（正常/可疑/高危），并用一句话说明理由。",
                ip,
                address != null ? address : "未知地点",
                userAgent != null ? userAgent : "未知设备"
        );

        try {
            String result = chatClient.prompt()
                    .user(prompt)
                    .call()
                    .content();
            return result;
        } catch (Exception e) {
            LOGGER.error("AI 风险分析调用失败", e);
            return "正常 — AI 服务暂时不可用，默认放行";
        }
    }

    @Override
    public String chat(String message) {
        try {
            return chatClient.prompt()
                    .user(message)
                    .call()
                    .content();
        } catch (Exception e) {
            LOGGER.error("AI 对话调用失败", e);
            return "AI 服务暂时不可用，请稍后重试: " + e.getMessage();
        }
    }
}

