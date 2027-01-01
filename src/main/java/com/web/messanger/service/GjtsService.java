package com.web.messanger.service;

import com.web.messanger.util.Gjts;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class GjtsService {

  private static final String BASE_URL = "http://192.168.178.68:3000/group?join=";

  public String generateUrl(Long groupId) {

    Map<String, Object> claims = new HashMap<>();

    String gjts =
        Gjts.builder()
            .claims(claims)
            .subject(groupId)
            .issuedAt(LocalDateTime.now())
            .expirationDate(LocalDateTime.now().plusHours(24L))
            .build();

    return BASE_URL + gjts;
  }
}
