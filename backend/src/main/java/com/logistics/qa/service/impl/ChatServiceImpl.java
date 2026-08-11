package com.logistics.qa.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.logistics.qa.entity.ChatHistory;
import com.logistics.qa.mapper.ChatHistoryMapper;
import com.logistics.qa.service.ChatService;
import com.logistics.qa.utils.RedisUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class ChatServiceImpl implements ChatService {

    @Autowired
    private ChatHistoryMapper chatHistoryMapper;

    @Autowired
    private RedisUtils redisUtils;

    @Value("${ai-service.url}")
    private String aiServiceUrl;

    @Override
    public String askQuestion(Long userId, String question, String sessionId, String promptMode) {
        String cacheKey = "chat:hot:" + question;
        if (redisUtils.hasKey(cacheKey)) {
            String cached = (String) redisUtils.get(cacheKey);
            saveChatHistory(userId, question, cached);
            return cached;
        }

        Map<String, Object> params = buildParams(question, sessionId, userId, promptMode);

        try {
            String response = HttpUtil.post(aiServiceUrl + "/api/chat/ask", JSONUtil.toJsonStr(params));
            Map<String, Object> responseMap = JSONUtil.toBean(response, Map.class);
            String answer = (String) responseMap.get("answer");

            saveChatHistory(userId, question, answer);
            redisUtils.set(cacheKey, answer, 30, TimeUnit.MINUTES);

            return answer;
        } catch (Exception e) {
            log.error("调用AI服务失败: {}", e.getMessage());
            String fallback = "抱歉，AI服务暂时不可用，请稍后再试。";
            saveChatHistory(userId, question, fallback);
            return fallback;
        }
    }

    @Override
    public BufferedReader askQuestionStream(Long userId, String question, String sessionId, String promptMode) {
        Map<String, Object> params = buildParams(question, sessionId, userId, promptMode);

        try {
            URI uri = new URI(aiServiceUrl + "/api/chat/ask/stream");
            HttpURLConnection conn = (HttpURLConnection) uri.toURL().openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(60000);

            String body = JSONUtil.toJsonStr(params);
            conn.getOutputStream().write(body.getBytes(StandardCharsets.UTF_8));
            conn.getOutputStream().flush();
            conn.getOutputStream().close();

            return new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
        } catch (Exception e) {
            log.error("创建SSE流式连接失败: {}", e.getMessage());
            return null;
        }
    }

    @Override
    public List<ChatHistory> getChatHistory(Long userId) {
        LambdaQueryWrapper<ChatHistory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatHistory::getUserId, userId)
                .orderByDesc(ChatHistory::getCreateTime);
        return chatHistoryMapper.selectList(wrapper);
    }

    private Map<String, Object> buildParams(String question, String sessionId, Long userId, String promptMode) {
        Map<String, Object> params = new HashMap<>();
        params.put("question", question);
        params.put("session_id", sessionId);
        params.put("user_id", userId);
        if (StrUtil.isNotBlank(promptMode)) {
            params.put("prompt_mode", promptMode);
        }
        return params;
    }

    private void saveChatHistory(Long userId, String question, String answer) {
        ChatHistory history = new ChatHistory();
        history.setUserId(userId);
        history.setQuestion(question);
        history.setAnswer(answer);
        history.setCreateTime(LocalDateTime.now());
        chatHistoryMapper.insert(history);
    }
}
