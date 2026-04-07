package com.ppn.bishe.security.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ppn.bishe.entity.AuthenticationBean;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;


// 定义一个自定义的认证过滤器，继承自Spring Security的UsernamePasswordAuthenticationFilter
public class CustomAuthenticationFilter extends UsernamePasswordAuthenticationFilter {

    // 重写attemptAuthentication方法，用于自定义认证逻辑
    @Override
    public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse response) throws AuthenticationException {
        // 判断请求的内容类型是否为JSON格式（支持两种JSON媒体类型）
        if(request.getContentType().equals(MediaType.APPLICATION_JSON_UTF8_VALUE)
                ||request.getContentType().equals(MediaType.APPLICATION_JSON_VALUE)){
            // 创建Jackson ObjectMapper用于解析JSON数据
            ObjectMapper mapper = new ObjectMapper();
            // 声明认证令牌变量
            UsernamePasswordAuthenticationToken authRequest = null;
            // 使用try-with-resources语句自动关闭输入流
            try (InputStream is = request.getInputStream()){
                // 将请求中的JSON数据解析为AuthenticationBean对象
                AuthenticationBean authenticationBean = mapper.readValue(is, AuthenticationBean.class);
                // 根据解析出的用户名和密码创建认证令牌
                authRequest = new UsernamePasswordAuthenticationToken(
                        authenticationBean.getUsername(), authenticationBean.getPassword());
                // 捕获IO异常（如JSON解析失败等）
            }catch (IOException e) {
                // 打印异常堆栈信息
                e.printStackTrace();
                // 发生异常时创建一个空的认证令牌
                authRequest = new UsernamePasswordAuthenticationToken(
                        "", "");
                // finally块确保无论是否发生异常都会执行
            }finally {
                // 设置认证请求的详细信息（如IP地址等）
                setDetails(request, authRequest);
                // 调用认证管理器进行实际的认证操作，并返回认证结果
                return this.getAuthenticationManager().authenticate(authRequest);
            }
        }
        // 如果请求内容类型不是JSON格式
        else {
            // 调用父类的默认认证方法处理表单登录等其他方式
            return super.attemptAuthentication(request, response);
        }
    }
}
