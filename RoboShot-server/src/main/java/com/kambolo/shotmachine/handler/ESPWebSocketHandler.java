package com.kambolo.shotmachine.handler;

import com.kambolo.shotmachine.dto.PouringStatus;
import com.kambolo.shotmachine.exception.ESPException;
import com.kambolo.shotmachine.service.PouringService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;

@RequiredArgsConstructor
@Component
public class ESPWebSocketHandler extends TextWebSocketHandler {

    private WebSocketSession espSession;
    private long lastPongTime = System.currentTimeMillis();

    private final PouringService pouringService;
    private final FrontendWebSocketHandler frontendWebSocketHandler;


    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        this.espSession = session;
        PouringStatus status = pouringService.getCurrentStatus();
        status.setEspStatus(true);
        pouringService.setCurrentStatus(status);
        System.out.println("ESP32 connected");
        frontendWebSocketHandler.sendStatusToFrontend();
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        PouringStatus pouringStatus = pouringService.getCurrentStatus();
        pouringStatus.setEspStatus(false);
        pouringService.setCurrentStatus(pouringStatus);
        System.out.println("ESP32 disconnected.");
        frontendWebSocketHandler.sendStatusToFrontend();
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        System.out.println("Transport error: " + exception.getMessage());
        PouringStatus status = pouringService.getCurrentStatus();
        status.setEspStatus(false);
        pouringService.setCurrentStatus(status);
    }

    @Override
    public void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        if (message.getPayload().contains("\"type\":\"heartbeat\"")) {
            lastPongTime = System.currentTimeMillis();
            PouringStatus status = pouringService.getCurrentStatus();
            status.setEspStatus(true);
            pouringService.setCurrentStatus(status);
        }
        if(message.getPayload().contains("\"type\":\"stop\"")) {
            System.out.println("Received stop from ESP");
            PouringStatus status = pouringService.getCurrentStatus();
            status.setActive(false);
            pouringService.setCurrentStatus(status);
            lastPongTime = System.currentTimeMillis();
            frontendWebSocketHandler.sendStatusToFrontend();
        }
        if(message.getPayload().contains("\"type\":\"error\"")){
            int messageIndex =  message.getPayload().indexOf("\"message\":");
            String errorMessage = messageIndex == -1 ? "" :
                    message.getPayload().substring(messageIndex + +"\"message\":".length());

            System.out.print("ESP32 Sends error message: " + errorMessage);
            lastPongTime = System.currentTimeMillis();
            throw new ESPException(errorMessage.isEmpty() ? "Some ESP error" : errorMessage);
        }
    }

    @Scheduled(fixedRate = 5000)
    public void checkHeartbeat() throws Exception {
        if (espSession != null && espSession.isOpen()) {
            if(!pouringService.getCurrentStatus().isActive()){
                if (System.currentTimeMillis() - lastPongTime > 6000) {
                    System.out.println("Heartbeat timeout, marking ESP disconnected");
                    PouringStatus status = pouringService.getCurrentStatus();
                    status.setEspStatus(false);
                    pouringService.setCurrentStatus(status);
                    espSession.close();
                    espSession = null;
                }
            }

        }
        if (System.currentTimeMillis() - lastPongTime > 11000) {
            System.out.println("No stop puring command, marking ESP disconnected");
            PouringStatus status = pouringService.getCurrentStatus();
            status.setEspStatus(false);
            status.setActive(false);
            pouringService.setCurrentStatus(status);
            espSession = null;
            frontendWebSocketHandler.sendStatusToFrontend();
        }
    }

    public void sendPourCommand() throws Exception {
        if (espSession != null && espSession.isOpen()) {
            String json = "{\"pour\":true, \"amount\":" + pouringService.getCurrentStatus().getAmount() + "}";
            lastPongTime = System.currentTimeMillis();
            espSession.sendMessage(new TextMessage(json));
            System.out.println("Pour command sent");
        }
        else {
            throw new Exception("ESP session not open");
        }
    }


}