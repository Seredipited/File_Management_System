package com.filesystem.gateway.config;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.web.reactive.error.ErrorWebExceptionHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Gateway 全局异常处理（WebFlux）
 * 处理后端服务不可用、连接超时等场景
 */
@Slf4j
@Configuration
@Order(-1)
@RequiredArgsConstructor
public class GatewayExceptionHandler implements ErrorWebExceptionHandler {

    private final ObjectMapper objectMapper;

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
        ServerHttpResponse response = exchange.getResponse();
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", System.currentTimeMillis());

        // 获取根本原因
        Throwable rootCause = ex;
        while (rootCause.getCause() != null && rootCause.getCause() != rootCause) {
            rootCause = rootCause.getCause();
        }
        String message = rootCause.getMessage() != null ? rootCause.getMessage() : "";
        String fullMessage = ex.getMessage() != null ? ex.getMessage() : "网关内部错误";

        if (fullMessage.contains("Connection refused") || fullMessage.contains("finishConnect")
                || message.contains("Connection refused") || message.contains("finishConnect")) {
            response.setStatusCode(HttpStatus.SERVICE_UNAVAILABLE);
            body.put("code", 503);
            body.put("message", "后端服务不可用，请确认所有微服务已启动");
        } else if (fullMessage.contains("timeout") || fullMessage.contains("TimeoutException")
                || message.contains("timeout") || message.contains("TimeoutException")) {
            response.setStatusCode(HttpStatus.GATEWAY_TIMEOUT);
            body.put("code", 504);
            body.put("message", "服务响应超时，请稍后重试");
        } else if (fullMessage.contains("Unable to find instance") || message.contains("Unable to find instance")) {
            response.setStatusCode(HttpStatus.SERVICE_UNAVAILABLE);
            body.put("code", 503);
            body.put("message", "服务未注册到Nacos，请检查Nacos和服务状态");
        } else if (fullMessage.contains("MaxContentLength") || fullMessage.contains("maxContentLength")
                || fullMessage.contains("exceeded") || fullMessage.contains("too large")
                || fullMessage.contains("413") || fullMessage.contains("Request Entity Too Large")
                || message.contains("MaxContentLength") || message.contains("maxContentLength")) {
            response.setStatusCode(HttpStatus.PAYLOAD_TOO_LARGE);
            body.put("code", 413);
            body.put("message", "请求体过大，文件大小超出限制");
        } else {
            response.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR);
            body.put("code", 500);
            body.put("message", "服务器内部错误: " + fullMessage);
        }

        log.error("Gateway异常: fullMsg={}, rootMsg={}, type={}", fullMessage, message, rootCause.getClass().getName(), ex);

        try {
            byte[] bytes = objectMapper.writeValueAsBytes(body);
            DataBuffer buffer = response.bufferFactory().wrap(bytes);
            return response.writeWith(Mono.just(buffer));
        } catch (JsonProcessingException e) {
            log.error("写入错误响应失败", e);
            return response.setComplete();
        }
    }
}
