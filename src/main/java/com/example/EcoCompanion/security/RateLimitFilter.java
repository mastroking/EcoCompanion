package com.example.EcoCompanion.security;

import com.example.EcoCompanion.config.EcoProperties;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Rate limiting in memoria per IP su login e registrazione (voce 15). Limiti configurabili in
 * eco.sicurezza. Nota: con piu' istanze serve un contatore condiviso (es. Redis).
 */
@Component
public class RateLimitFilter extends OncePerRequestFilter {

  private final EcoProperties properties;
  private final Map<String, Deque<Long>> richieste = new ConcurrentHashMap<>();

  public RateLimitFilter(EcoProperties properties) {
    this.properties = properties;
  }

  @Override
  protected boolean shouldNotFilter(HttpServletRequest request) {
    if (!"POST".equalsIgnoreCase(request.getMethod())) {
      return true;
    }
    String path = request.getRequestURI();
    return !(path.endsWith("/api/auth/login")
        || path.endsWith("/api/v1/auth/login")
        || path.endsWith("/api/register")
        || path.endsWith("/api/v1/register"));
  }

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
      throws ServletException, IOException {
    String chiave = request.getRemoteAddr() + " " + request.getRequestURI();
    long adesso = System.currentTimeMillis();
    long finestraMs = properties.getSicurezza().getRateLimitFinestraSecondi() * 1000L;
    int limite = properties.getSicurezza().getRateLimitRichieste();

    Deque<Long> istanti = richieste.computeIfAbsent(chiave, k -> new ArrayDeque<>());
    boolean superato;
    synchronized (istanti) {
      while (!istanti.isEmpty() && adesso - istanti.peekFirst() > finestraMs) {
        istanti.pollFirst();
      }
      superato = istanti.size() >= limite;
      if (!superato) {
        istanti.addLast(adesso);
      }
    }
    if (superato) {
      response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
      response.setContentType(MediaType.APPLICATION_JSON_VALUE);
      response.setCharacterEncoding("UTF-8");
      response
          .getWriter()
          .write(
              "{\"status\":429,\"error\":\"Too Many Requests\",\"code\":\"TROPPE_RICHIESTE\","
                  + "\"message\":\"Troppe richieste, riprova tra poco\"}");
      return;
    }
    filterChain.doFilter(request, response);
  }
}
