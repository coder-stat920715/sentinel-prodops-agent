package com.prodops.sentinel.config;

import jakarta.servlet.http.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.*;

/** Separate operator and approver keys. Fails closed when a key is not configured. */
@Configuration
public class ApprovalSecurity implements WebMvcConfigurer {
    private final byte[] approver, operator;
    public ApprovalSecurity(@Value("${APPROVAL_API_KEY:}") String approver, @Value("${APP_API_KEY:}") String operator) {
        this.approver = approver.getBytes(StandardCharsets.UTF_8);
        this.operator = operator.getBytes(StandardCharsets.UTF_8);
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        String approve = "/api/v1/approvals/*/approve";
        registry.addInterceptor(require(approver)).addPathPatterns(approve);
        registry.addInterceptor(require(operator)).addPathPatterns("/api/v1/**").excludePathPatterns(approve);
    }

    private HandlerInterceptor require(byte[] key) {
        return new HandlerInterceptor() {
            @Override
            public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler) {
                var given = req.getHeader("X-API-Key");
                if (key.length > 0 && given != null && MessageDigest.isEqual(key, given.getBytes(StandardCharsets.UTF_8))) return true;
                res.setStatus(401);
                return false;
            }
        };
    }
}
