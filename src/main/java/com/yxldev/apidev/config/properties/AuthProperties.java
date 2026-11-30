package com.yxldev.apidev.config.properties;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;


@Validated
@ConfigurationProperties(prefix="oauth", ignoreUnknownFields = false)
@AllArgsConstructor
@Getter
public class AuthProperties {

    @NotNull
    private final JwtProperties jwtProperties;

    @NotNull
    private final RetryStrategy retry;

}
