package com.kambolo.shotmachine.config;

import com.kambolo.shotmachine.handler.ESPWebSocketHandler;
import com.kambolo.shotmachine.handler.FrontendWebSocketHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
@RequiredArgsConstructor
public class WebSocketConfig implements WebSocketConfigurer {

    private final ESPWebSocketHandler espWebSocketHandler;
    private final FrontendWebSocketHandler frontendWebSocketHandler;

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(espWebSocketHandler, "/ws/esp")
                .setAllowedOrigins("*");
        registry.addHandler(frontendWebSocketHandler, "/ws/front")
                .setAllowedOrigins("*");
    }
}