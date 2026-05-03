package com.example.studyhelper.config;

import java.util.Optional;

public final class RequestContext {

    private static final ThreadLocal<Long> USER_ID_HOLDER = new ThreadLocal<>();

    private RequestContext() {}

    public static void setUserId(Long userId) {
        if (userId != null) {
            USER_ID_HOLDER.set(userId);
        }
    }

    public static Long getUserId() {
        return USER_ID_HOLDER.get();
    }

    public static Optional<Long> getUserIdOptional() {
        return Optional.ofNullable(USER_ID_HOLDER.get());
    }

    public static Long requireUserId() {
        return getUserIdOptional().orElseThrow(() ->
                new IllegalStateException("RequestContext 中没有 userId，请确保请求通过了认证拦截器")
        );
    }

    public static void clear() {
        USER_ID_HOLDER.remove();
    }
}