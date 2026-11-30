package com.yxldev.apidev.config;

import com.yxldev.apidev.config.properties.ApplicationProperties;
import com.yxldev.apidev.web.filter.RequestInfoFilter;
import jakarta.servlet.ServletContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.boot.web.servlet.ServletContextInitializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

import java.util.List;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class ServletConfig implements ServletContextInitializer {

    private final Environment environment;

    @Override
    public void onStartup(ServletContext servletContext){
        log.info("Servlet context configuration sis done. Active profiles[{}]", List.of(environment.getActiveProfiles()));
    }

    @Bean
    FilterRegistrationBean<RequestInfoFilter> registerRequestInfoFilter(RequestInfoFilter filter, ApplicationProperties appProperties){
        FilterRegistrationBean<RequestInfoFilter> filterBean = new FilterRegistrationBean<>();
        filterBean.setFilter(filter);
        filterBean.setUrlPatterns(appProperties.getRequestInfoCollectionUriPaths());
        return filterBean;
    }
}
