package com.ppn.bishe.security.handler;

import com.alibaba.fastjson.JSON;
import com.ppn.bishe.common.Result;
import com.ppn.bishe.common.StatusCode;
import com.ppn.bishe.entity.ExtendedJwtUser;
import com.ppn.bishe.entity.JwtUser;
import com.ppn.bishe.security.util.JwtTokenUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import javax.servlet.ServletException;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Collection;

@Component
public class MyAuthenticationSuccessHandler implements AuthenticationSuccessHandler {
    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        // 1. 获取当前登录用户的权限（角色）信息
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        JwtUser jwtUser = (JwtUser) userDetails;
        ExtendedJwtUser user = (ExtendedJwtUser) jwtUser;
        Collection<? extends GrantedAuthority> authorities = user.getAuthorities();
        // 2. 根据角色生成差异化提示语
        String message = getRoleLoginMessage(authorities);
        // 3. 生成JWT Token
        String token = jwtTokenUtil.generateToken(user);
        SecurityContextHolder.getContext().setAuthentication(authentication);
        // 4. 返回带角色提示的成功响应
        renderToken(response, token, message);
        System.out.println(message); // 控制台打印提示（可选）
    }

    /**
     * 根据角色权限生成登录提示语
     * @param authorities 权限集合（包含角色信息）
     * @return 角色对应的登录提示
     */
    private String getRoleLoginMessage(Collection<? extends GrantedAuthority> authorities) {
        for (GrantedAuthority authority : authorities) {
            String role = authority.getAuthority();
            switch (role) {
                case "admin":
                    return "管理员登录成功，欢迎进入系统管理后台！";
                case "hotel_merchant":
                    return "酒店商家登录成功，欢迎进入商家管理中心！";
                case "user":
                    return "普通用户登录成功，欢迎使用旅游服务平台！";
                default:
                    return "旅游商家，欢迎使用系统！";
            }
        }
        return "用户登录成功，欢迎使用系统！";
    }

    // 原渲染Token方法（保持不变）
    public void renderToken(HttpServletResponse response, String token, String message) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        ServletOutputStream out = response.getOutputStream();
        String str = JSON.toJSONString(new Result<String>(true, StatusCode.OK, message, token));
        out.write(str.getBytes("UTF-8"));
        out.flush();
        out.close();
    }
}