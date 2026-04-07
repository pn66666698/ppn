package com.ppn.bishe.security.handler;

import com.alibaba.fastjson.JSON;
import com.ppn.bishe.common.Result;
import com.ppn.bishe.common.StatusCode;
import com.ppn.bishe.security.exception.AccountAbnormalException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import javax.servlet.ServletException;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@Component
public class MyAuthenticationFailureHandler implements AuthenticationFailureHandler {

    @Override
    public void onAuthenticationFailure(HttpServletRequest httpServletRequest,
                                        HttpServletResponse httpServletResponse,
                                        AuthenticationException e) throws IOException, ServletException {
        // 1. 设置响应格式（JSON+UTF-8）
        httpServletResponse.setContentType("application/json;charset=UTF-8");
        ServletOutputStream outputStream = httpServletResponse.getOutputStream();

        // 2. 根据异常类型区分提示信息
        String message;
        if (e instanceof AccountAbnormalException) {
            // 账号状态异常：使用自定义异常的提示
            message = e.getMessage();
        } else if (e instanceof UsernameNotFoundException) {
            // 用户不存在：自定义提示（可选，也可直接用e.getMessage()）
            message = "用户名不存在";
        } else {
            // 其他异常（如密码错误）：原有提示
            message = "账号或密码错误，请输入正确信息";
        }

        // 3. 返回失败响应（原有Result结构不变）
        String result = JSON.toJSONString(new Result(false, StatusCode.ERROR, message));
        outputStream.write(result.getBytes("UTF-8"));

        // 4. 释放资源
        outputStream.flush();
        outputStream.close();
    }
}