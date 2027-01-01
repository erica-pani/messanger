package com.web.messanger.util;

import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

public class Gjts {

  public static GjtsBuilder builder() {
    return new GjtsBuilder();
  }

  public static Map<String, Object> parse(String token) {
    String decoded = new String(Base64.getDecoder().decode(token));
    // Assuming the claims are stored in a simple key-value format
    // This is a placeholder for actual parsing logic
    Map<String, Object> claims = new HashMap<>();
    String[] entries = decoded.substring(1, decoded.length() - 1).split(", ");
    for (String entry : entries) {
      String[] keyValue = entry.split("=");
      claims.put(keyValue[0], keyValue[1]);
    }
    return Map.copyOf(claims);
  }
}
