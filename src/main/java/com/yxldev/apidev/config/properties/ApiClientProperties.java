package com.yxldev.apidev.config.properties;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix="api", ignoreUnknownFields = false)
@AllArgsConstructor
@Getter
public class ApiClientProperties {

    @NotNull 
    private final GatewayProperties gatewayProperties;

    @NotNull
    private final CiscoProperties cisco;

    @NotNull
    private final RetryStrategy retry;

    @NotNull 
    private final List<String> canadaAreaCodes;

    @Validated
    @Getter
    @AllArgsConstructor
    public static class CiscoProperties {

        private final boolean logEnabled;

        @NotNull
        private final SmsSender smsService;

    }

    @Validated
    @Getter
    @AllArgsConstructor
    public static class SmsSender {

        @NotBlank
        private final String path;

        @NotBlank
        private final String fromNumber;
    }

    @Validated
    @Getter
    @AllArgsConstructor
    public static class GatewayProperties {

        @NotBlank
        private final String serverUrl;

        @NotNull
        private final Integer decodeMaxMemorySize;
    }

}
