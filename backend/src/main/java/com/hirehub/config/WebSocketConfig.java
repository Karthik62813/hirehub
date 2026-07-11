package com.hirehub.config;

import com.hirehub.security.JwtChannelInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/**
 * WebSocket + STOMP configuration for realtime notifications.
 *
 *  - Clients connect (handshake) at  ws://localhost:8080/ws  (SockJS-compatible for browsers).
 *  - enableSimpleBroker("/topic","/queue") -> an in-memory message broker (fine for a single
 *    instance; in production you'd back this with RabbitMQ/Redis so it works across many instances).
 *  - user destination prefix "/user" -> lets us send PRIVATE messages to one user via
 *    convertAndSendToUser(...). Clients subscribe to "/user/queue/notifications".
 *  - the JwtChannelInterceptor authenticates the STOMP CONNECT frame (see that class).
 */
@Configuration
@EnableWebSocketMessageBroker
@RequiredArgsConstructor
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    private final JwtChannelInterceptor jwtChannelInterceptor;

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws")
                .setAllowedOriginPatterns("*")   // dev: allow the React app to connect
                .withSockJS();
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        registry.enableSimpleBroker("/topic", "/queue");
        registry.setApplicationDestinationPrefixes("/app");
        registry.setUserDestinationPrefix("/user");
    }

    @Override
    public void configureClientInboundChannel(ChannelRegistration registration) {
        registration.interceptors(jwtChannelInterceptor);
    }
}
