package com.ppn.bishe.security.filter;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

// 实现Servlet过滤器接口，用于处理跨域资源共享(CORS)问题
public class WebSecurityCorsFilter implements Filter {

    // 初始化方法，在过滤器创建时调用，这里为空实现
    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
    }

    // 核心过滤方法，处理每个HTTP请求和响应
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException, IOException {
        // 将ServletResponse转换为HttpServletResponse以便设置响应头
        HttpServletResponse res = (HttpServletResponse) response;
        // 设置允许所有域访问（*表示允许所有源），解决跨域问题
        res.setHeader("Access-Control-Allow-Origin", "*");
        // 设置允许的HTTP方法
        res.setHeader("Access-Control-Allow-Methods", "POST, GET, OPTIONS, DELETE, PUT, Upgrade, Connection,Authorization");
        // 设置预检请求的缓存时间（秒），在此时间内不再发送预检请求
        res.setHeader("Access-Control-Max-Age", "3600");
        // 设置允许的请求头字段
        res.setHeader("Access-Control-Allow-Headers", "Authorization," +
                " Content-Type, Accept, x-requested-with, Cache-Control");
        // 将ServletRequest转换为HttpServletRequest以便获取请求方法
        HttpServletRequest req = (HttpServletRequest) request;
        // 判断是否为预检请求(OPTIONS方法)
        if (req.getMethod().equals("OPTIONS")){
            // 设置响应状态为200(成功)，直接返回，不继续执行后续过滤器
            res.setStatus(HttpServletResponse.SC_OK);
            return;
        }
        // 继续执行过滤器链中的下一个过滤器
        chain.doFilter(request, res);
    }

    // 销毁方法，在过滤器销毁时调用，这里为空实现
    @Override
    public void destroy() {
    }
}
