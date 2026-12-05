package com.cubetech.eventqr.shared.web;

import com.cubetech.eventqr.shared.error.ApiException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.HandlerInterceptor;

/** Turns a request away with "429 Too Many Requests" once a client has used up its allowance. */
public class RateLimitInterceptor implements HandlerInterceptor {

    private final RateLimiter limiter;

    public RateLimitInterceptor(RateLimiter limiter) {
        this.limiter = limiter;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // Browser pre-checks for CORS are not real attempts, so they aren't counted.
        if ("OPTIONS".equals(request.getMethod())) {
            return true;
        }
        if (!limiter.tryAcquire(request.getRemoteAddr())) {
            throw ApiException.tooManyRequests("Too many attempts. Please wait a minute and try again.");
        }
        return true;
    }
}
