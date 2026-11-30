package com.yxldev.apidev.model.token;

import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Optional;

@Getter
@NoArgsConstructor
public class AuthToken {

    private AccessTokenInfo tokenInfo;
    private Instant expiresAt;

    public AuthToken(AccessTokenInfo tokenInfo){
        this.tokenInfo = tokenInfo;
        this.expiresAt = Optional.ofNullable(tokenInfo)
                .map(AccessTokenInfo::getExpiresIn)
                .map(exp -> Instant.now().plusSeconds(exp - 60))
                .orElse(null);
    }

    public boolean isExpired(){
        return Optional.ofNullable(this.expiresAt)
                .map(exp -> Instant.now().isAfter(exp))
                .orElse(true);
    }
}
