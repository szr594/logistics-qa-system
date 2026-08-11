package com.logistics.qa.service;

import com.logistics.qa.entity.ChatHistory;

import java.io.BufferedReader;
import java.util.List;

public interface ChatService {

    String askQuestion(Long userId, String question, String sessionId, String promptMode);

    BufferedReader askQuestionStream(Long userId, String question, String sessionId, String promptMode);

    List<ChatHistory> getChatHistory(Long userId);
}
