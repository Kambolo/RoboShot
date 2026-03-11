package com.kambolo.shotmachine.handler;

import com.kambolo.shotmachine.dto.PouringStatus;
import com.kambolo.shotmachine.service.PouringService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import java.util.Set;
import java.util.Collections;
import java.util.HashSet;


@Component
@RequiredArgsConstructor
public class FrontendWebSocketHandler extends TextWebSocketHandler {

    private final Set<WebSocketSession> jsSessions = Collections.synchronizedSet(new HashSet<>());
    private final PouringService pouringService;

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        jsSessions.add(session);
        sendStatusToSession(session); // send initial status
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        jsSessions.remove(session);
    }

    private void sendStatusToSession(WebSocketSession session) throws Exception {
        if (session != null && session.isOpen()) {
            PouringStatus status = pouringService.getCurrentStatus();
            String json = "{\"active\":" + status.isActive() +
                    ", \"espConnected\":" + status.isEspStatus() + "}";
            session.sendMessage(new TextMessage(json));
        }
        else{
            throw new Exception("Frontend session closed");
        }
    }

    public void sendStatusToFrontend() throws Exception {
        synchronized (jsSessions) {
            jsSessions.removeIf(session -> !session.isOpen());
            for (WebSocketSession session : jsSessions) {
                try {
                    sendStatusToSession(session);
                } catch (Exception e) {
                    throw new Exception(e.getMessage());
                }
            }
        }
    }
}
