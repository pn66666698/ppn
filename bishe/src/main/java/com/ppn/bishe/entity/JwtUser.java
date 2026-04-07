package com.ppn.bishe.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;

/**
 * 类的作用：封装用户信息
 * JwtUser 封装了用户信息，继承了UserDetails接口
 * UserDetails 是Spring Security提供的一个接口，用于定义用户信息
 */

@Data
@NoArgsConstructor
public class JwtUser implements UserDetails {
    private String username;
    private String nickname;
    private String password;
    private String avatar;

    //权限
    //用途：权限控制
    //增么使用？：继承了UserDetails接口，所以需要实现该接口的getAuthorities方法 ，
    //getAuthorities方法返回的是一个Collection<? extends GrantedAuthority>类型的集合，
    private Collection<? extends GrantedAuthority> authorities;

    public JwtUser(String username, String nickname, String password, String avatar, Collection<? extends GrantedAuthority> authorities) {
        this.username = username;
        this.nickname = nickname;
        this.password = password;
        this.avatar = avatar;
        this.authorities = authorities;
    }

    public String getAvatar() {
        return avatar;
    }

    public String getNickname() {
        return nickname;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    @Override
    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    public void setAuthorities(Collection<? extends GrantedAuthority> authorities) {
        this.authorities = authorities;
    }
}