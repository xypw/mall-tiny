package com.macro.mall.tiny.mq;

import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.toolkit.SqlRunner;
import com.macro.mall.tiny.modules.ums.model.UmsAdminLoginLog;
import com.macro.mall.tiny.modules.ums.service.AiAuditService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Component
public class LoginLogReceiver {

    private static final Logger LOGGER = LoggerFactory.getLogger(LoginLogReceiver.class);

    @Autowired
    private AiAuditService aiAuditService;

    @RabbitListener(queues = "login.log.queue")
    public void handle(UmsAdminLoginLog loginLog) {
        try {
            LOGGER.info("收到登录日志消息: adminId={}, ip={}", loginLog.getAdminId(), loginLog.getIp());

            // 1. 获取 IP 地址信息（使用免费的 IP 查询 API）
            String address = getAddressByIp(loginLog.getIp());
            loginLog.setAddress(address);

            // 2. 调用 AI 分析登录风险
            String aiResult = aiAuditService.analyzeLoginRisk(
                    loginLog.getIp(),
                    address,
                    loginLog.getUserAgent()
            );
            loginLog.setAiAnalysisResult(aiResult);

            // 3. 保存到数据库
            saveLoginLog(loginLog);

            LOGGER.info("登录日志处理完成: {}", aiResult);

        } catch (Exception e) {
            LOGGER.error("处理登录日志失败", e);
        }
    }

    /**
     * 根据 IP 获取地理位置
     */
    private String getAddressByIp(String ip) {
        try {
            // 使用淘宝 IP 查询接口（免费）
            String url = "https://ip.taobao.com/outGetIpInfo?ip=" + ip + "&accessKey=alibaba-inc";
            String result = HttpUtil.get(url);
            JSONObject json = JSONUtil.parseObj(result);
            
            if (json.getInt("code") == 0) {
                JSONObject data = json.getJSONObject("data");
                String country = data.getStr("country", "未知");
                String region = data.getStr("region", "未知");
                String city = data.getStr("city", "未知");
                return country + " " + region + " " + city;
            }
        } catch (Exception e) {
            LOGGER.warn("IP 地址查询失败: {}", ip);
        }
        return "未知地点";
    }

    /**
     * 保存登录日志到数据库
     */
    private void saveLoginLog(UmsAdminLoginLog loginLog) {
        Map<String, Object> params = new HashMap<>();
        params.put("admin_id", loginLog.getAdminId());
        params.put("create_time", loginLog.getCreateTime());
        params.put("ip", loginLog.getIp());
        params.put("address", loginLog.getAddress());
        params.put("user_agent", loginLog.getUserAgent());
        params.put("ai_analysis_result", loginLog.getAiAnalysisResult());

        SqlRunner.db().insert("ums_admin_login_log", params);
    }
}
