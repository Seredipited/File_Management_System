package com.filesystem.gateway.filter;

import com.filesystem.common.utils.JwtUtils;
import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.Arrays;
import java.util.List;

@Slf4j
@Component
public class AuthGlobalFilter implements GlobalFilter, Ordered {

    /** 不需要认证的路径 */
    private static final List<String> WHITE_LIST = Arrays.asList(
            "/auth/login", "/auth/register", "/auth/third-party",
            "/auth/callback", "/share/s/", "/share/public/",
            "/file/preview/public/", "/swagger", "/v3/api-docs",
            "/doc.html", "/webjars", "/favicon.ico"
    );

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        try {
            ServerHttpRequest request = exchange.getRequest();
            String path = request.getURI().getPath();
            String contentType = request.getHeaders().getFirst(HttpHeaders.CONTENT_TYPE);

            // 白名单放行
            for (String white : WHITE_LIST) {
                if (path.contains(white)) {
                    return chain.filter(exchange);
                }
            }

            // 获取token
            String token = null;
            String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                token = authHeader.substring(7);
            }

            if (token == null) {
                // 无token，允许通过但标记为游客
                ServerHttpRequest newRequest = request.mutate()
                        .header("X-User-Role", "GUEST")
                        .header("X-User-Id", "0")
                        .build();
                return chain.filter(exchange.mutate().request(newRequest).build());
            }

            Claims claims = JwtUtils.parseToken(token);
            if (claims == null) {
                ServerHttpResponse response = exchange.getResponse();
                response.setStatusCode(HttpStatus.UNAUTHORIZED);
                return response.setComplete();
            }

            // 安全提取 claims（jjwt 0.9.x 中数值可能为 Integer 而非 Long，直接强转会抛异常）
            String userId;
            String username;
            String role;
            try {
                Object userIdObj = claims.get("userId");
                if (userIdObj instanceof Number) {
                    userId = String.valueOf(((Number) userIdObj).longValue());
                } else {
                    userId = String.valueOf(userIdObj);
                }
                username = claims.get("username", String.class);
                role = claims.get("role", String.class);
            } catch (Exception e) {
                log.error("提取JWT Claims失败: {}", e.getMessage());
                ServerHttpResponse response = exchange.getResponse();
                response.setStatusCode(HttpStatus.UNAUTHORIZED);
                return response.setComplete();
            }

            if (userId == null || "null".equals(userId)) {
                log.warn("JWT中userId为空，拒绝访问");
                ServerHttpResponse response = exchange.getResponse();
                response.setStatusCode(HttpStatus.UNAUTHORIZED);
                return response.setComplete();
            }

            log.debug("认证用户: userId={}, username={}, path={}", userId, username, path);

            ServerHttpRequest newRequest = request.mutate()
                    .header("X-User-Id", userId)
                    .header("X-Username", username != null ? username : "")
                    .header("X-User-Role", role != null ? role : "USER")
                    .build();

            return chain.filter(exchange.mutate().request(newRequest).build());
        } catch (Throwable t) {
            log.error("AuthGlobalFilter 未捕获异常: path={}, error={}", 
                    exchange.getRequest().getURI().getPath(), t.getMessage(), t);
            ServerHttpResponse response = exchange.getResponse();
            response.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR);
            return response.setComplete();
        }
    }

    @Override
    public int getOrder() {
        return -100;
    }
}
