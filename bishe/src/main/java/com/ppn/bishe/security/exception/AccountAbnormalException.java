package com.ppn.bishe.security.exception;

import org.springframework.security.core.AuthenticationException;

/**
 * 必须继承 AuthenticationException（Spring Security的认证异常根类）
 */
public class AccountAbnormalException extends AuthenticationException {

    // 必须提供构造方法，调用父类构造器
    public AccountAbnormalException(String message) {
        super(message); // 关键：调用父类的构造方法
    }
}