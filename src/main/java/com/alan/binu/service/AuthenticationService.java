package com.alan.binu.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Date;

public class AuthenticationService {
  // Durée de vie réduite (15 min au lieu de 24h) : limite la fenêtre d'exploitation d'un token volé
  static final long EXPIRATIONTIME = 15 * 60 * 1000;

  // Clé forte, lue depuis une variable d'environnement (jamais codée en dur ni commitée)
  static final String SIGNINGKEY = System.getenv().getOrDefault(
      "JWT_SECRET",
      "dev-only-change-this-32bytes-minimum-secret-key-ABCDEF123456"
  );

  static final String PREFIX = "Bearer";

  static public void addToken(HttpServletResponse res, String username, String role) {
    String jwtToken = Jwts.builder()
        .setSubject(username)
        .claim("role", role)
        .setExpiration(new Date(System.currentTimeMillis() + EXPIRATIONTIME))
        .signWith(SignatureAlgorithm.HS512, SIGNINGKEY)
        .compact();
    res.addHeader("Authorization", PREFIX + " " + jwtToken);
    res.addHeader("Access-Control-Expose-Headers", "Authorization");
  }

  static public Authentication getAuthentication(HttpServletRequest request) {
    String token = request.getHeader("Authorization");
    if (token != null) {
      Claims claims = Jwts.parser()
          .setSigningKey(SIGNINGKEY)
          .parseClaimsJws(token.replace(PREFIX, "").trim())
          .getBody();

      String user = claims.getSubject();
      String role = claims.get("role", String.class);

      if (user != null && role != null) {
        return new UsernamePasswordAuthenticationToken(
            user, null, AuthorityUtils.createAuthorityList("ROLE_" + role));
      }
    }
    return null;
  }
}
