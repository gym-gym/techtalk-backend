package com.techtalk.annotation;

import java.lang.annotation.*;

/**
 * 在 Controller 方法参数上使用，自动注入当前登录用户ID
 *
 * <pre>{@code
 * @GetMapping("/me")
 * public Result<UserVO> me(@CurrentUser Long userId) {
 *     return Result.success(userService.getUserById(userId));
 * }
 * }</pre>
 */
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface CurrentUser {
}
