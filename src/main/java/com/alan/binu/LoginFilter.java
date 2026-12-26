package com.alan.binu;

import java.io.IOException;
import java.util.Collections;
import java.util.concurrent.ConcurrentHashMap;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AbstractAuthenticationProcessingFilter;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.alan.binu.domain.AccountCredentials;
import com.alan.binu.service.AuthenticationService;

public class LoginFilter extends AbstractAuthenticationProcessingFilter {

  private static final int MAX_ATTEMPTS = 5;
  private static final long LOCK_TIME_MS = 2 * 60 * 1000; // 2 minutes

  private static class AttemptInfo {
    int count = 0;
    long lockedUntil = 0;
  }

  // NB: en mémoire, donc réinitialisé à chaque redémarrage — suffisant pour la démo.
  // En production : utiliser Redis ou une table dédiée pour un verrouillage persistant.
  private static final ConcurrentHashMap<String, AttemptInfo> attempts = new ConcurrentHashMap<>();

  public LoginFilter(String url, AuthenticationManager authManager) {
    super(new AntPathRequestMatcher(url));
    setAuthenticationManager(authManager);
  }

  @Override
  public Authentication attemptAuthentication(
      HttpServletRequest req, HttpServletResponse res)
      throws AuthenticationException, IOException, ServletException {

    AccountCredentials creds = new ObjectMapper()
        .readValue(req.getInputStream(), AccountCredentials.class);
    String username = creds.getUsername();

    AttemptInfo info = attempts.computeIfAbsent(username, k -> new AttemptInfo());
    long now = System.currentTimeMillis();

    synchronized (info) {
      if (info.lockedUntil > now) {
        long secondsLeft = (info.lockedUntil - now) / 1000;
        throw new LockedException(
            "Compte temporairement verrouillé suite à des tentatives répétées. Réessayez dans " + secondsLeft + "s.");
      }
    }

    try {
      Authentication result = getAuthenticationManager().authenticate(
          new UsernamePasswordAuthenticationToken(username, creds.getPassword(), Collections.emptyList())
      );
      attempts.remove(username); // succès -> on remet le compteur à zéro
      return result;
    } catch (AuthenticationException ex) {
      synchronized (info) {
        info.count++;
        if (info.count >= MAX_ATTEMPTS) {
          info.lockedUntil = System.currentTimeMillis() + LOCK_TIME_MS;
          info.count = 0;
        }
      }
      throw ex;
    }
  }

  @Override
  protected void successfulAuthentication(
      HttpServletRequest req,
      HttpServletResponse res, FilterChain chain,
      Authentication auth) throws IOException, ServletException {
    String role = auth.getAuthorities().stream()
        .findFirst()
        .map(a -> a.getAuthority())
        .orElse("USER");
    AuthenticationService.addToken(res, auth.getName(), role);
  }
}
