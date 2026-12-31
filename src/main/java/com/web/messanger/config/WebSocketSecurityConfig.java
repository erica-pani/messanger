package com.web.messanger.config;

import com.web.messanger.service.CustomUserDetailsService;
import com.web.messanger.service.GroupService;
import com.web.messanger.service.JWTService;
import java.util.List;
import java.util.Map;
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@AllArgsConstructor
public class WebSocketSecurityConfig implements WebSocketMessageBrokerConfigurer {

  private final GroupService groupService;
  private final CustomUserDetailsService userDetailsService;
  private final JWTService jwtService;

  @Override
  public void configureClientInboundChannel(ChannelRegistration registration) {
    registration.interceptors(new JwtChannelInterceptor());
  }

  class JwtChannelInterceptor implements ChannelInterceptor {

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
      StompHeaderAccessor accessor =
          MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
      if (accessor == null || accessor.getMessageType() == null) {
        return message;
      }

      switch (accessor.getMessageType()) {
        case CONNECT -> handleConnect(accessor);
        case SUBSCRIBE -> handleSubscribe(accessor);
        default -> {}
      }

      return message;
    }

    private void handleConnect(StompHeaderAccessor accessor) {
      String token = extractBearerToken(accessor);
      if (token == null) {
        return;
      }

      try {
        String username = jwtService.extractUsername(token);
        UserDetails userDetails = userDetailsService.loadUserByUsername(username);
        if (!jwtService.isTokenValid(token, userDetails)) {
          throw new AccessDeniedException("Ungültiges JWT beim WebSocket-Connect.");
        }

        Map<String, Object> sessionAttributes = accessor.getSessionAttributes();
        if (sessionAttributes != null) {
          sessionAttributes.put("username", userDetails.getUsername());
        }
        accessor.setUser(
            new UsernamePasswordAuthenticationToken(
                userDetails, null, userDetails.getAuthorities()));
      } catch (AccessDeniedException ex) {
        throw ex;
      } catch (Exception ex) {
        throw new AccessDeniedException("Ungültiges JWT beim WebSocket-Connect.");
      }
    }

    private void handleSubscribe(StompHeaderAccessor accessor) {
      Map<String, Object> sessionAttributes = accessor.getSessionAttributes();
      String username =
          sessionAttributes != null ? (String) sessionAttributes.get("username") : null;
      if (username == null) {
        throw new AccessDeniedException("Nicht autorisiert: Kein Benutzer gefunden.");
      }

      String destination = accessor.getDestination();
      if (destination == null || !destination.startsWith("/topic/public/")) {
        return;
      }

      Long groupId = parseGroupId(destination);
      if (!groupService.isUserinGroup(username, groupId)) {
        throw new AccessDeniedException("Nicht autorisiert für diese Gruppe.");
      }
    }

    private String extractBearerToken(StompHeaderAccessor accessor) {
      List<String> headers = accessor.getNativeHeader("Authorization");
      if (headers == null || headers.isEmpty()) {
        return null;
      }

      String header = headers.get(0);
      if (header == null || !header.startsWith("Bearer ")) {
        return null;
      }

      String token = header.substring(7).trim();
      return token.isEmpty() ? null : token;
    }

    private Long parseGroupId(String destination) {
      String[] parts = destination.split("/");
      if (parts.length < 4) {
        throw new AccessDeniedException("Ungültiges Topic-Format.");
      }
      try {
        return Long.valueOf(parts[3]);
      } catch (NumberFormatException ex) {
        throw new AccessDeniedException("Ungültige Gruppen-ID im Topic.");
      }
    }
  }
}
