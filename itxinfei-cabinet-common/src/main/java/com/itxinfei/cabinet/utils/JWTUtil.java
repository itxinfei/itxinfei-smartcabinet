package com.itxinfei.cabinet.utils;

import com.itxinfei.cabinet.http.view.TokenObject;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.Jwts;
import lombok.Data;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Base64;
import java.util.Date;

public class JWTUtil {
private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(JWTUtil.class);
    /**
     * 签发JWT
     *
     * @param tokenObject
     * @param secret
     * @return
     * @throws IOException
     */
    public static String createJWTByObj(TokenObject tokenObject, String secret) throws IOException {
        SecretKey secretKey = generalKey(secret);

        ZoneId zoneId = ZoneId.systemDefault();
        ZonedDateTime zdt = LocalDateTime.now().plusDays(7).atZone(zoneId);
        //添加构成JWT的参数
        JwtBuilder builder = Jwts.builder()
                .header().type("JWT").and()
                .id("itxinfei-cabinet") //签发应用Id
                .issuedAt(Date.from(zdt.toInstant())) //签发时间
                .claims().add(JsonUtil.convertToMap(tokenObject)).and()
                .expiration(Date.from(zdt.toInstant()))  //设置过期时间
                .signWith(secretKey, Jwts.SIG.HS256);  //用密钥签名


        //生成JWT
        return builder.compact();
    }

    /**
     * 验证jwt
     */
    public static VerifyResult verifyJwt(String token, String secret) {
        //签名秘钥，和生成的签名的秘钥一模一样
        SecretKey key = generalKey(secret);
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            Date date = claims.getExpiration();
            if (date == null) {
                return new VerifyResult(false, 5002);
            }
            LocalDateTime expires = LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
            if (expires.isBefore(LocalDateTime.now())) {
                return new VerifyResult(false, 5001);
            }

            return new VerifyResult(true, 200);
        } catch (Exception e) {
            log.error("if", e);

            return new VerifyResult(false, 5002);
        }
    }

    public static TokenObject decode(String token) throws IOException {
        String bodyData = token.split("\\.")[1];
        String bodyStr = new String(Base64.getDecoder().decode(bodyData), StandardCharsets.UTF_8);

        return JsonUtil.getByJson(bodyStr, TokenObject.class);
    }

    /**
     * 生成key
     *
     * @param jwtSecret
     * @return
     */
    private static SecretKey generalKey(String jwtSecret) {
        byte[] encodedKey = Base64.getMimeDecoder().decode(jwtSecret);
        return new SecretKeySpec(encodedKey, "HmacSHA256");
    }

    @Data
    public static class VerifyResult {
        private boolean isValidate;
        /**
         * 5001:token过期;5002:无效token;5003:token校验异常
         */
        private int code;

        private TokenObject tokenObject;

        public VerifyResult(boolean isValidate, int code) {
            this.isValidate = isValidate;
            this.code = code;
        }
    }
}