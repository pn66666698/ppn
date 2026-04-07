package com.ppn.bishe.security.service;


import com.ppn.bishe.entity.ExtendedJwtUser;
import com.ppn.bishe.entity.TUser;
import com.ppn.bishe.security.exception.AccountAbnormalException;
import com.ppn.bishe.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class JwtUserDetailsServiceImpl implements UserDetailsService {
    @Autowired
    private UserService userService;


    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        TUser user = userService.getUserByName(username);
        if (user == null ) {
                throw new UsernameNotFoundException(String.format("%s.这个用户不存在", username));
        }
        // 3. 核心优化：校验账号状态，状态为0时抛出“账号异常”
        if (user.getStatus() == 0) { // 假设status=0代表异常（待审核/禁用）
            throw new AccountAbnormalException("账号异常，请联系管理员");
        }
        String role = user.getRole().toString();
        return new ExtendedJwtUser(
                user.getUserId(),      // 添加用户ID
                user.getUsername(),
                user.getNickname(),
                user.getPassword(),
                user.getAvatar(),
                AuthorityUtils.commaSeparatedStringToAuthorityList(role)
        );
    }
}
