package com.yxldev.apidev.service.auth;

import com.yxldev.apidev.model.token.AccessTokenInfo;

public interface TokenService {

    boolean isSupportedTokenType(String tokeKey);

    AccessTokenInfo generateToken(String tokenKey, String serviceType);
}
