package com.yxldev.apidev.config.properties;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;
import java.lang.String;

import java.util.List;

@Validated
@ConfigurationProperties(prefix="app", ignoreUnknownFields = false)
@AllArgsConstructor
@Getter
public class ApplicationProperties {

    private final boolean enabledTrustedUsers;  

    @NotEmpty
    private final List<@NotBlank String> trustedCommonNames;
    
    @NotEmpty
    private final List<String> requestInfoCollectionUriPaths;

    @NotNull
    private final String actuatorBasePath;

    @NotNull
    private final ApiInfo apiInfo;

    @NotNull
    private final User systemAdmin;

    @NotNull
    private final Proxy proxy;

    
    @Validated
    @Getter
    @AllArgsConstructor
    public static class ApiInfo{
        @NotNull
        private final String title;
        private final String description;
        private final String contactUrl;
        private final String licenseName;
        private final String version;
        @NotEmpty
        private final List<Server> servers;
    }

    @Validated
    @Getter
    @AllArgsConstructor
    public static class Server{
        @NotBlank
        private final String name;
        @NotBlank
        private final String url;
    }

    @Validated
    @Getter
    @AllArgsConstructor
    public static class User{
        @NotBlank
        private final String username;
        @NotBlank
        private final String password;
    }

    @Validated
    @Getter
    @AllArgsConstructor
    public static class Proxy{
        @NotBlank
        private final String host;
        @NotNull
        private final Integer port;

        private final String nonProxyHosts;
        @NotNull
        private final String user;
        @NotNull
        private final String password;
        @NotNull
        private final String userDomain;
    }

}
