
package com.macro.mall.tiny.modules.ums.service;

public interface AiAuditService {
    /**
     * 分析登录行为的安全性
     */
    String analyzeLoginRisk(String ip, String address, String userAgent);

    /**
     * 通用 AI 聊天
     */
    String chat(String message);
}
