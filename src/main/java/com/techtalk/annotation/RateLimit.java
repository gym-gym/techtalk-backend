package com.techtalk.annotation;

import java.lang.annotation.*;

/**
 * 接口限流注解
 *
 * <p>基于 Redis 固定窗口计数，超过 maxRequests 则返回 429</p>
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RateLimit {

    /** 时间窗口内最大请求数 */
    int maxRequests() default 10;

    /** 时间窗口，单位秒 */
    int windowSeconds() default 60;

    /** 限流提示 */
    String message() default "请求过于频繁，请稍后再试";
}
