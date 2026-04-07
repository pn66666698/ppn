package com.ppn.bishe.security.handler;

import com.alibaba.fastjson.JSON;
import com.ppn.bishe.common.Result;
import com.ppn.bishe.common.StatusCode;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import javax.servlet.ServletException;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

// 声明一个未授权处理组件，实现Spring Security的AuthenticationEntryPoint接口
@Component
public class EntryPointUnauthorizedHandler implements AuthenticationEntryPoint {

    // 重写commence方法，处理未认证用户访问受保护资源的情况
    @Override
    public void commence(HttpServletRequest request,
                         HttpServletResponse response,
                         AuthenticationException authException) throws IOException, ServletException {
        // 获取响应的输出流，用于向客户端写入数据
        ServletOutputStream outputStream = response.getOutputStream();
        // 创建一个Result对象表示错误响应，然后使用FastJSON将其序列化为JSON字符串
        String s = JSON.toJSONString(new Result(false, StatusCode.ERROR,
                "您未登录，请先登录"));
        response.setStatus(401);
        // 将JSON字符串以UTF-8编码的字节数组形式写入输出流
        outputStream.write(s.getBytes("UTF-8"));
        // 刷新输出流，确保数据被发送到客户端
        outputStream.flush();
        // 关闭输出流，释放资源
        outputStream.close();
    }
}

