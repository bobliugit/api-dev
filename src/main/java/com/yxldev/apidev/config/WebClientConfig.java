package com.yxldev.apidev.config;

import com.yxldev.apidev.config.properties.ApiClientProperties;
import com.yxldev.apidev.config.properties.ApplicationProperties;
import com.yxldev.apidev.config.properties.AuthProperties;
import com.yxldev.apidev.exception.HttpStatusAwareException;
import io.netty.handler.logging.LogLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.reactive.ClientHttpConnector;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.netty.http.client.HttpClient;
import reactor.netty.transport.ProxyProvider;
import reactor.netty.transport.logging.AdvancedByteBufFormat;

import static com.yxldev.apidev.util.AppConstants.EnvironmentProfile.*;


@Configuration
@RequiredArgsConstructor
@Slf4j
public class WebClientConfig {
    private final ApiClientProperties appClientProperties;
    private final ApplicationProperties appProperties;
    private final Environment environment;


    // Singleton bean/object used globally in SprintBootContext

    @Bean("loggableHttpClient")
    HttpClient loggableHttpClient(){
        return HttpClient.create()
                .wiretap("httpClientLogger", LogLevel.DEBUG, AdvancedByteBufFormat.TEXTUAL);
    }


    // required only if sending request directly to cloud server
    // from local or test
    private boolean isRequiredProxyConnector(){
        return environment.acceptsProfiles(Profiles.of(LOCAL, TEST));
    }

    private ClientHttpConnector proxyClientHttpConnector(){
        final ApplicationProperties.Proxy proxyProperties = appProperties.getProxy();
        return new ReactorClientHttpConnector(HttpClient.create()
            .proxy(prox->prox
                .type(ProxyProvider.Proxy.HTTP)
                .host(proxyProperties.getHost())
                .port(proxyProperties.getPort())
                .username(proxyProperties.getUserDomain()+"\\"+proxyProperties.getUser())
                .nonProxyHosts(proxyProperties.getNonProxyHosts())
                .password(username -> proxyProperties.getPassword())
            ).wiretap("httpClientLogger", LogLevel.DEBUG, AdvancedByteBufFormat.TEXTUAL));
    }

    @Bean
    @DependsOn("loggableHttpClient")
    WebClient gatewayWebClient(final HttpClient loggableHttpClient){
        return baseWebClient(errorHandlerFitler())
                .baseUrl(appClientProperties.getGatewayProperties().getServerUrl())
                .clientConnector(new ReactorClientHttpConnector(loggableHttpClient))
                .build();
    }

    WebClient.Builder baseWebClient(ExchangeFilterFunction filterFunction){
        return WebClient.builder()
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .filter(filterFunction);
    }

    public static ExchangeFilterFunction errorHandlerFitler(){
        return ExchangeFilterFunction.ofResponseProcessor(response -> {
            final HttpStatus httpStatus = HttpStatus.valueOf(response.statusCode().value());
            if(httpStatus.isError())
                return throwStatusAwareException(response, httpStatus);
            return Mono.just(response);
        });
    }

    private static Mono<ClientResponse> throwStatusAwareException(ClientResponse response, HttpStatus httpStatus){
        return response.bodyToMono(String.class)
                .defaultIfEmpty(String.valueOf(response.statusCode()))
                .flatMap(errorBody -> Mono.error(new HttpStatusAwareException(httpStatus, errorBody)));
    }
}
