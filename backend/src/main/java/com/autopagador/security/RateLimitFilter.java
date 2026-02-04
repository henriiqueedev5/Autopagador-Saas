package com.autopagador.security;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class RateLimitFilter extends OncePerRequestFilter {
  private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();

  @Override
  protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
    throws ServletException, IOException {
    String key = request.getRemoteAddr();
    Bucket bucket = buckets.computeIfAbsent(key, this::createBucket);
    if (bucket.tryConsume(1)) {
      filterChain.doFilter(request, response);
      return;
    }
    response.setStatus(429);
    response.getWriter().write("Too many requests");
  }

  private Bucket createBucket(String key) {
    Bandwidth limit = Bandwidth.classic(120, Refill.intervally(120, Duration.ofMinutes(1)));
    return Bucket.builder().addLimit(limit).build();
  }
}
