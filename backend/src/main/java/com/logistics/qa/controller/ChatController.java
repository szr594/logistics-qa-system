package com.logistics.qa.controller;

import com.logistics.qa.dto.ChatDTO;
import com.logistics.qa.entity.ChatHistory;
import com.logistics.qa.service.ChatService;
import com.logistics.qa.utils.Result;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    @Autowired
    private ChatService chatService;

    private final ExecutorService executorService = Executors.newCachedThreadPool();

    @PostMapping("/sync-ask")
    public Result<String> askSync(@Valid @RequestBody ChatDTO chatDTO,
                                  @RequestAttribute(value = "userId", required = false) Long userId) {
        String answer = chatService.askQuestion(
                userId, chatDTO.getQuestion(), chatDTO.getSessionId(), chatDTO.getPromptMode());
        return Result.ok(answer);
    }

    @PostMapping(value = "/ask", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter askQuestion(@Valid @RequestBody ChatDTO chatDTO,
                                  @RequestAttribute(value = "userId", required = false) Long userId) {
        SseEmitter emitter = new SseEmitter(120000L);

        executorService.execute(() -> {
            BufferedReader reader = null;
            StringBuilder sb = new StringBuilder();
            try {
                reader = chatService.askQuestionStream(
                        userId, chatDTO.getQuestion(), chatDTO.getSessionId(), chatDTO.getPromptMode());

                if (reader == null) {
                    emitter.send(SseEmitter.event().name("message")
                            .data("抱歉，AI服务暂时不可用，请稍后再试。"));
                    emitter.send(SseEmitter.event().name("done").data("[DONE]"));
                    emitter.complete();
                    return;
                }

                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.startsWith("data: ")) {
                        String chunk = line.substring(6);
                        if ("[DONE]".equals(chunk)) {
                            break;
                        }
                        sb.append(chunk);
                        emitter.send(SseEmitter.event().name("message").data(chunk));
                    }
                }

                if (userId != null && sb.length() > 0) {
                    saveChatHistory(userId, chatDTO.getQuestion(), sb.toString());
                }

                emitter.send(SseEmitter.event().name("done").data("[DONE]"));
                emitter.complete();
            } catch (IOException e) {
                logError("SSE推送中断", e);
                emitter.completeWithError(e);
            } catch (Exception e) {
                logError("SSE流式回答失败", e);
                try {
                    emitter.send(SseEmitter.event().name("message")
                            .data("抱歉，回答生成失败：" + e.getMessage()));
                    emitter.send(SseEmitter.event().name("done").data("[DONE]"));
                    emitter.complete();
                } catch (IOException ex) {
                    emitter.completeWithError(ex);
                }
            } finally {
                if (reader != null) {
                    try { reader.close(); } catch (IOException ignored) {}
                }
            }
        });

        return emitter;
    }

    @GetMapping("/history/{userId}")
    public Result<List<ChatHistory>> getChatHistory(@PathVariable Long userId) {
        List<ChatHistory> history = chatService.getChatHistory(userId);
        return Result.ok(history);
    }

    private void saveChatHistory(Long userId, String question, String answer) {
    }

    private void logError(String msg, Exception e) {
        System.err.println("[ChatController] " + msg + ": " + e.getMessage());
    }
}
