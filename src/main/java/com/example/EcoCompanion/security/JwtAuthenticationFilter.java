package com.example.EcoCompanion.security;

import com.example.EcoCompanion.repository.TokenRevocatoRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Autentica le richieste con Bearer JWT: verifica firma/scadenza, controlla la blacklist dei token
 * revocati al logout (voce 12) e imposta l'autorita' dal claim ruolo (voce 17).
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

  private final JwtUtils jwtUtils;
  private final TokenRevocatoRepository tokenRevocatoRepository;

  public JwtAuthenticationFilter(
      JwtUtils jwtUtils, TokenRevocatoRepository tokenRevocatoRepository) {
    this.jwtUtils = jwtUtils;
    this.tokenRevocatoRepository = tokenRevocatoRepository;
  }

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
      throws ServletException, IOException {
    String authHeader = request.getHeader("Authorization");
    if (authHeader != null && authHeader.startsWith("Bearer ")) {
      String token = authHeader.substring(7).trim();
      if (jwtUtils.validateToken(token) && !revocato(token)) {
        String username = jwtUtils.extractUsername(token);
        String ruolo = jwtUtils.extractRuolo(token);
        UsernamePasswordAuthenticationToken authentication =
            new UsernamePasswordAuthenticationToken(
                username, null, List.of(new SimpleGrantedAuthority("ROLE_" + ruolo)));
        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        SecurityContextHolder.getContext().setAuthentication(authentication);
      }
    }
    filterChain.doFilter(request, response);
  }

  private boolean revocato(String token) {
    String jti = jwtUtils.extractJti(token);
    return jti != null && tokenRevocatoRepository.existsByJti(jti);
  }
}
