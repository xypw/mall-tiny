package com.macro.mall.tiny.modules.ums.controller;

import com.macro.mall.tiny.common.api.CommonResult;
import com.macro.mall.tiny.modules.ums.service.AiAuditService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * AI 功能测试接口
 */
@Tag(name = "AiController", description = "AI 功能测试接口")
@RestController
@RequestMapping("/ai")
public class AiController {

    @Autowired
    private AiAuditService aiAuditService;

    @Operation(summary = "AI 聊天测试")
    @GetMapping("/chat")
    public CommonResult<String> chat(@RequestParam String message) {
        if (message == null || message.trim().isEmpty()) {
            return CommonResult.failed("请输入消息内容");
        }

        try {
            // 调用 AI 聊天服务
            String response = aiAuditService.chat(message);
            return CommonResult.success(response);
        } catch (Exception e) {
            return CommonResult.failed("AI 服务调用失败: " + e.getMessage());
        }
    }

    @Operation(summary = "登录风险分析")
    @PostMapping("/analyze-login")
    public CommonResult<String> analyzeLogin(
            @RequestParam String ip,
            @RequestParam(required = false) String address,
            @RequestParam(required = false) String userAgent) {

        try {
            String result = aiAuditService.analyzeLoginRisk(
                    ip,
                    address != null ? address : "未知地点",
                    userAgent != null ? userAgent : "未知设备"
            );
            return CommonResult.success(result);
        } catch (Exception e) {
            return CommonResult.failed("分析失败: " + e.getMessage());
        }
    }
}
