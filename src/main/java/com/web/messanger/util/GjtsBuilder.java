package com.web.messanger.util;

import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Map;

public class GjtsBuilder {

  Map<String, Object> claims;

  public GjtsBuilder claims(Map<String, Object> claims) {
    this.claims = claims;
    return this;
  }

  public GjtsBuilder subject(String subject) {
    this.claims.put("sub", subject);
    return this;
  }

  public GjtsBuilder issuedAt(LocalDateTime issuedAt) {
    this.claims.put("iat", issuedAt);
    return this;
  }

  public GjtsBuilder expirationDate(LocalDateTime expirationDate) {
    this.claims.put("exp", expirationDate);
    return this;
  }

  public String build() {
    return Base64.getEncoder().encodeToString(claims.toString().getBytes());
  }
}
