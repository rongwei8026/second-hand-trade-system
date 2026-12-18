package com.campus.secondhand.ws;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class WebSocketManager {
    private final Map<Long, Set<WebSocketSession>> sessions = new ConcurrentHashMap<>();

    public void add(Long userId, WebSocketSession session) {
        sessions.computeIfAbsent(userId, k -> ConcurrentHashMap.newKeySet()).add(session);
        log.info("用户 {} 建立 WebSocket 连接，当前连接数 {}", userId, count());
    }

    public void remove(Long userId, WebSocketSession session) {
        Set<WebSocketSession> set = sessions.get(userId);
        if (set != null) {
            set.remove(session);
            if (set.isEmpty()) {
                sessions.remove(userId);
            }
        }
    }

    public void sendToUser(Long userId, String message) {
        Set<WebSocketSession> set = sessions.get(userId);
        if (set == null || set.isEmpty()) {
            log.info("用户 {} 不在线，消息已入库", userId);
            return;
        }
        TextMessage textMessage = new TextMessage(message);
        set.forEach(session -> {
            try {
                if (session.isOpen()) {
                    synchronized (session) {
                        session.sendMessage(textMessage);
                    }
                } else {
                    remove(userId, session);
                }
            } catch (IOException e) {
                log.error("WebSocket 推送失败 userId={}", userId, e);
                remove(userId, session);
            }
        });
    }

    public int count() {
        return sessions.values().stream().mapToInt(Set::size).sum();
    }
}
