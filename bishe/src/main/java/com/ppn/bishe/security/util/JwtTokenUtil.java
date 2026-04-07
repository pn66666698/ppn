package com.ppn.bishe.security.util;

import com.ppn.bishe.entity.ExtendedJwtUser;
import com.ppn.bishe.entity.JwtUser;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT令牌工具类：生成令牌、验证令牌、刷新令牌
 */
@Data
@Component
public class JwtTokenUtil {

    // 从配置文件读取JWT密钥（建议在application.properties中配置）
    @Value("${jwt.secret}") // 默认值为兼容旧代码，实际部署需在配置文件中修改
    private String secret;

    // 令牌过期时间（毫秒），默认1小时
    @Value("${jwt.expiration}")
    private Long expiration;

    // Token刷新阈值（毫秒），剩余时间小于此值则触发刷新，默认30分钟
    @Value("${jwt.refresh-threshold}")
    private Long refreshThreshold;

    // 请求头中携带Token的键名
    private static final String header = "Authorization";

    /**
     * 从数据声明生成令牌
     * @param claims 自定义数据声明（如用户名、角色等）
     * @return 生成的JWT令牌
     */
    private String generateToken(Map<String, Object> claims) {
        // 计算过期时间：当前时间 + 过期毫秒数
        Date expirationDate = new Date(System.currentTimeMillis() + expiration);
        return Jwts.builder()
                .setClaims(claims)                  // 设置自定义声明
                .setExpiration(expirationDate)      // 设置过期时间
                .signWith(SignatureAlgorithm.HS512, secret)  // 使用HS512算法签名
                .compact();
    }

    /**
     * 获取请求头中Token的键名
     */
    public static String getHeader() {
        return header;
    }

    /**
     * 从令牌中解析数据声明
     * @param token JWT令牌
     * @return 解析后的声明（包含用户信息、过期时间等）
     */
    private Claims getClaimsFromToken(String token) {
        try {
            return Jwts.parser()
                    .setSigningKey(secret)          // 使用相同密钥验证签名
                    .parseClaimsJws(token)          // 解析令牌
                    .getBody();                     // 获取声明体
        } catch (Exception e) {
            // 解析失败（如签名错误、令牌过期等）返回null
            return null;
        }
    }
    public Integer getUserIdFromToken(String token) {
        try {
            Claims claims = getClaimsFromToken(token);
            return claims != null ? (Integer) claims.get("user_id") : null;
        } catch (Exception e) {
            return null;
        }
    }


    /**
     * 根据用户信息生成JWT令牌
     * @param userDetails 包含用户信息的对象（用户名、角色等）
     * @return 生成的令牌
     */
    public String generateToken(UserDetails userDetails) {
        ExtendedJwtUser jwtUser = (ExtendedJwtUser) userDetails;
        Map<String, Object> claims = new HashMap<>(4);
        claims.put(Claims.SUBJECT, userDetails.getUsername()); // 标准声明：用户名
        claims.put(Claims.ISSUED_AT, new Date());// 标准声明：签发时间
        claims.put("username", jwtUser.getUsername());          // 自定义声明：用户名
        claims.put("role", jwtUser.getAuthorities());           // 自定义声明：用户角色
        claims.put("user_id", jwtUser.getUserId());
        return generateToken(claims);
    }

    /**
     * 从令牌中获取用户名
     * @param token JWT令牌
     * @return 用户名（解析失败返回null）
     */
    public String getUsernameFromToken(String token) {
        try {
            Claims claims = getClaimsFromToken(token);
            return claims != null ? claims.getSubject() : null;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 从令牌中获取过期时间
     * @param token JWT令牌
     * @return 过期时间（解析失败返回null）
     */
    public Date getExpirationDateFromToken(String token) {
        Claims claims = getClaimsFromToken(token);
        return claims != null ? claims.getExpiration() : null;
    }

    /**
     * 判断令牌是否已过期
     * @param token JWT令牌
     * @return true-已过期，false-未过期
     */
    public Boolean isTokenExpired(String token) {
        Date expirationDate = getExpirationDateFromToken(token);
        return expirationDate != null && expirationDate.before(new Date());
    }

    /**
     * 判断令牌是否需要刷新（剩余有效期小于刷新阈值）
     * @param token JWT令牌
     * @return true-需要刷新，false-不需要
     */
    public boolean needRefresh(String token) {
        Date expirationDate = getExpirationDateFromToken(token);
        if (expirationDate == null) {
            return false; // 令牌无效，无需刷新
        }
        // 计算剩余有效时间（毫秒）
        long remainTime = expirationDate.getTime() - System.currentTimeMillis();
        // 剩余时间小于阈值则需要刷新
        return remainTime > 0 && remainTime < refreshThreshold;
    }

    /**
     * 刷新令牌（延长有效期，保留原用户信息）
     * @param token 原JWT令牌
     * @return 新令牌（刷新失败返回null）
     */
    public String refreshToken(String token) {
        try {
            Claims claims = getClaimsFromToken(token);
            if (claims == null) {
                return null; // 原令牌无效，无法刷新
            }
            // 更新签发时间为当前时间
            claims.put(Claims.ISSUED_AT, new Date());
            // 重新计算过期时间（延长有效期）
            claims.put(Claims.EXPIRATION, new Date(System.currentTimeMillis() + expiration));
            return generateToken(claims);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 验证令牌（与用户信息匹配且未过期）
     * @param token 待验证的令牌
     * @param userDetails 用户信息
     * @return true-有效，false-无效
     */
    public Boolean validateToken(String token, UserDetails userDetails) {
        JwtUser user = (JwtUser) userDetails;
        String username = getUsernameFromToken(token);
        // 验证用户名匹配且令牌未过期
        return username != null
                && username.equals(user.getUsername())
                && !isTokenExpired(token);
    }

    /**
     * 仅验证令牌的签名和过期时间（不校验用户信息）
     * @param token 待验证的令牌
     * @return true-有效，false-无效
     */
    public Boolean validateToken(String token) {
        try {
            Claims claims = getClaimsFromToken(token);
            if (claims == null) {
                return false;
            }
            // 验证令牌未过期
            return !isTokenExpired(token);
        } catch (Exception e) {
            return false;
        }
    }
}
