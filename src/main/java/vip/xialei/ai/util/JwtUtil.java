package vip.xialei.ai.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import vip.xialei.ai.config.JwtConfig;
import vip.xialei.ai.model.dto.JwtUser;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;

/**
 * JWT工具类
 */
public class JwtUtil {

    /**
     * 生成JWT Token
     *
     * @param userId 用户ID
     * @param phone  手机号
     * @param roles  角色列表
     * @param config JWT配置
     * @return Token字符串
     */
    public static String generateToken(Long userId, String phone, List<String> roles, JwtConfig config) {
        SecretKey key = Keys.hmacShaKeyFor(config.getSecret().getBytes(StandardCharsets.UTF_8));
        Date now = new Date();
        Date expiration = new Date(now.getTime() + config.getExpiration());

        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("phone", phone)
                .claim("roles", roles)
                .issuer(config.getIssuer())
                .issuedAt(now)
                .expiration(expiration)
                .signWith(key)
                .compact();
    }

    /**
     * 解析JWT Token
     *
     * @param token  Token字符串
     * @param config JWT配置
     * @return Claims对象
     */
    public static Claims parseToken(String token, JwtConfig config) {
        SecretKey key = Keys.hmacShaKeyFor(config.getSecret().getBytes(StandardCharsets.UTF_8));
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * 验证Token是否有效
     *
     * @param token  Token字符串
     * @param config JWT配置
     * @return true=有效, false=无效
     */
    public static boolean validateToken(String token, JwtConfig config) {
        try {
            parseToken(token, config);
            return true;
        } catch (ExpiredJwtException e) {
            System.out.println("Token已过期: " + e.getMessage());
            return false;
        } catch (Exception e) {
            System.out.println("Token验证失败: " + e.getClass().getName() + " - " + e.getMessage());
            return false;
        }
    }

    /**
     * 从Token中获取用户信息
     *
     * @param token  Token字符串
     * @param config JWT配置
     * @return JwtUser对象
     */
    public static JwtUser getUserFromToken(String token, JwtConfig config) {
        Claims claims = parseToken(token, config);
        Long userId = Long.parseLong(claims.getSubject());
        String phone = claims.get("phone", String.class);

        @SuppressWarnings("unchecked")
        List<String> roles = claims.get("roles", List.class);

        JwtUser user = new JwtUser();
        user.setId(userId);
        user.setPhone(phone);
        user.setRoles(roles);
        return user;
    }

    /**
     * 从Token中获取用户ID
     *
     * @param token  Token字符串
     * @param config JWT配置
     * @return 用户ID
     */
    public static Long getUserIdFromToken(String token, JwtConfig config) {
        Claims claims = parseToken(token, config);
        return Long.parseLong(claims.getSubject());
    }

    /**
     * 从Token中获取手机号
     *
     * @param token  Token字符串
     * @param config JWT配置
     * @return 手机号
     */
    public static String getPhoneFromToken(String token, JwtConfig config) {
        Claims claims = parseToken(token, config);
        return claims.get("phone", String.class);
    }

    /**
     * 从Token中获取角色列表
     *
     * @param token  Token字符串
     * @param config JWT配置
     * @return 角色列表
     */
    @SuppressWarnings("unchecked")
    public static List<String> getRolesFromToken(String token, JwtConfig config) {
        Claims claims = parseToken(token, config);
        return claims.get("roles", List.class);
    }

    /**
     * 移除Token前缀
     *
     * @param tokenWithPrefix 带前缀的Token
     * @param config          JWT配置
     * @return 纯Token字符串
     */
    public static String removePrefix(String tokenWithPrefix, JwtConfig config) {
        if (tokenWithPrefix != null && tokenWithPrefix.startsWith(config.getTokenPrefix())) {
            return tokenWithPrefix.substring(config.getTokenPrefix().length());
        }
        return tokenWithPrefix;
    }
}
