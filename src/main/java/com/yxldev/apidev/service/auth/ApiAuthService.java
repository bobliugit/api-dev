package com.yxldev.apidev.service.auth;

import com.yxldev.apidev.model.token.AccessTokenInfo;
import com.yxldev.apidev.model.token.AuthToken;

import io.micrometer.common.util.StringUtils;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Slf4j
@Getter(AccessLevel.PACKAGE)
@Service
@RequiredArgsConstructor
public class ApiAuthService {

    private final List<TokenService> tokenServiceList;
    private final ConcurrentMap<String, AuthToken> tokenCache = new ConcurrentHashMap<>();

    public AccessTokenInfo getToken(String tokenKey) {
        return getToken(tokenKey, null);
    }

    public AccessTokenInfo getToken(String tokenKey, String serviceType){
        AuthToken authToken = tokenCache.get(tokenKey);
        if(authToken!=null && authToken.isExpired()){
            tokenCache.remove(tokenKey);
            authToken = null;
        }

        if(authToken==null){
            synchronized (tokenCache){
                authToken=tokenCache.get(tokenKey);
                if(authToken==null){
                    authToken = new AuthToken(getNewToken(tokenKey, serviceType));
                    tokenCache.put(tokenKey, authToken);
                }
            }
        }
        return authToken.getTokenInfo();
    }

    private AccessTokenInfo getNewToken(String tokenKey, String serviceType){
        if(StringUtils.isEmpty(tokenKey))
            throw new IllegalArgumentException("Token key cannot be null or empty");

        return getTokenService(tokenKey).generateToken(tokenKey, serviceType);
    }

    private TokenService getTokenService(String tokenKey){
        return tokenServiceList.stream()
                .filter(ts -> ts.isSupportedTokenType(tokenKey))
                .findFirst()
                .orElseThrow(()->new IllegalArgumentException("tokenType not supported"));

    }

}
