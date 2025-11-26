package com.rbac.filter;

import com.rbac.security.AuthenticatedUser;
import com.rbac.service.UserService;
import com.rbac.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * JWT认证过滤器
 * 
 * @author System
 * @since 2024-01-01
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

  private final JwtUtil jwtUtil;
  private final UserService userService;

  @Override
  protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
      FilterChain filterChain) throws ServletException, IOException {

    String requestURI = request.getRequestURI();
    log.debug("处理请求: {}", requestURI);

    // 跳过不需要认证的路径
    if (isPublicPath(requestURI)) {
      filterChain.doFilter(request, response);
      return;
    }

    String authHeader = request.getHeader("Authorization");
    String token = null;
    String username = null;
    Long userId = null;

    // 提取token
    if (authHeader != null && authHeader.startsWith("Bearer ")) {
      token = authHeader.substring(7);
      try {
        username = jwtUtil.getUsernameFromToken(token);
        userId = jwtUtil.getUserIdFromToken(token);
        log.debug("从token中提取用户名: {}", username);
      } catch (Exception e) {
        log.error("从token中提取用户名失败: {}", e.getMessage());
      }
    }

    // 验证token
    if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
      if (jwtUtil.validateToken(token, username)) {
        log.debug("Token验证成功，用户: {}", username);

        AuthenticatedUser principal = buildAuthenticatedUser(userId);
        if (principal != null) {
          List<SimpleGrantedAuthority> authorities = principal.getPermissions() == null
              ? Collections.emptyList()
              : principal.getPermissions().stream()
                  .map(SimpleGrantedAuthority::new)
                  .collect(Collectors.toList());

          UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(principal, null,
              authorities);
          authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

          SecurityContextHolder.getContext().setAuthentication(authToken);
        } else {
          log.warn("用户不存在或已禁用: {}", userId);
        }
      } else {
        log.warn("Token验证失败，用户: {}", username);
      }
    }

    filterChain.doFilter(request, response);
  }

  /**
   * 判断是否为公开路径
   */
  private boolean isPublicPath(String requestURI) {
    return requestURI.startsWith("/api/auth/login") ||
        requestURI.startsWith("/api/auth/logout") ||
        requestURI.startsWith("/api/health") ||
        requestURI.startsWith("/swagger-ui/") ||
        requestURI.startsWith("/v3/api-docs/");
  }

  /**
   * 构建认证用户信息
   */
  private AuthenticatedUser buildAuthenticatedUser(Long userId) {
    if (userId == null) {
      return null;
    }
    try {
      com.rbac.dto.UserDTO user = userService.getUserById(userId);
      if (user == null || !"active".equals(user.getStatus())) {
        return null;
      }
      List<String> permissions = userService.getUserPermissions(userId);
      return new AuthenticatedUser(
          user.getId(),
          user.getUsername(),
          user.getRealName(),
          user.getEmail(),
          user.getStatus(),
          permissions);
    } catch (Exception e) {
      log.error("加载用户信息失败: {}", e.getMessage());
      return null;
    }
  }
}
