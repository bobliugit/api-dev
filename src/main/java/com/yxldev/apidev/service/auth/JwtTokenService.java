package com.yxldev.apidev.service.auth;

import com.yxldev.apidev.config.properties.AuthProperties;
import com.yxldev.apidev.config.properties.JwtProperties;
import com.yxldev.apidev.exception.InvalidInputException;
import com.yxldev.apidev.model.token.AccessTokenInfo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import java.time.Instant;
import java.util.Base64;
import java.util.Date;

import static com.yxldev.apidev.util.AppConstants.Authorization.*;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtTokenService implements TokenService {

    private final AuthProperties authProperties;

    private static String generateJwtToken(JwtProperties jwtProperties, String serviceType){
        try{
        final Instant now = Instant.now();
        final String clientId = jwtProperties.getCredentialMap().get(serviceType).clientId();
        final String clientSecret = jwtProperties.getCredentialMap().get(serviceType).clientSecret();

        return Jwts.builder()
                .claim(ISSUER, clientId)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(jwtProperties.getDuration())))
                .signWith(Keys.hmacShaKeyFor(Base64.getDecoder().decode(clientSecret)))
                .header()
                .add(ALGORITHM, jwtProperties.getAlgorithm())
                .add(TYPE, jwtProperties.getType())
                .and()
                .compact();
        }catch(Exception ex){
            log.error("Error generating JWT token for serviceType [{}]: {}", serviceType, ex.getMessage(), ex);
            throw new InvalidInputException("Error generating JWT token for serviceType [" + serviceType + "]: " + ex.getMessage(), ex);
        }
    }

    @Override
    public boolean isSupportedTokenType(String tokenKey){
        return JWT_TOKEN_KEY.equalsIgnoreCase(tokenKey);
    }

    @Override
    public AccessTokenInfo generateToken(String tokenKey, String serviceType){
        return AccessTokenInfo.builder()
                .accessToken(generateJwtToken(authProperties.getJwtProperties(), serviceType))
                .expiresIn(authProperties.getJwtProperties().getDuration())
                .tokenType("jwt")
                .build();
    }
}
