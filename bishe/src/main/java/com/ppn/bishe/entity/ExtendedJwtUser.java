package com.ppn.bishe.entity;

import lombok.Data;
import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;

@Data
public class ExtendedJwtUser extends JwtUser {
    private Integer userId;
    private String phone;
    private String email;

    public ExtendedJwtUser(Integer userId, String username, String nickname, String password, String avatar,
                           Collection<? extends GrantedAuthority> authorities) {
        super(username, nickname, password, avatar, authorities);
        this.userId = userId;
    }
}