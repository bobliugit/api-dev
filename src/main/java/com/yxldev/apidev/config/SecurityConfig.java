package com.yxldev.apidev.config;

import com.yxldev.apidev.config.properties.ApplicationProperties;
import com.yxldev.apidev.web.filter.ClientCertificateFilter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
// import org.springframework.core.env.Environment;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.preauth.x509.X509AuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

import static com.yxldev.apidev.util.AppConstants.Regex.CN_CERTIFICATE_PRINCIPAL;

@Slf4j 
@ConfigurationProperties
@RequiredArgsConstructor
public class SecurityConfig {
    private static final String ADMIN = "ADMIN";
    private static final String USER = "USER";
    private static final String SYSTEM_ADMIN = "SYSTEM";
    private static final String BASE_URI_PATH = "/yxldev/**";

    private static final String[] PASS_THROUGH_URIS = {
            "/health.html",
            "/management/health",
            "/management/health/liveness",
            "/management/health/readiness",
            "/v3/api-docs/**",
            "/swagger-uri/**",
            "/swagger-ui.html"
    };

    // private final Environment environment;
    private final ApplicationProperties appProperties;

    @Bean
    InMemoryUserDetailsManager userDetailsManager(){
        final ApplicationProperties.User systemAdminUsers = appProperties.getSystemAdmin();
        final UserDetails systemAdmin = User
                .withUsername(systemAdminUsers.getUsername())
                .password(passwordEncoder().encode(systemAdminUsers.getPassword()))
                .roles(SYSTEM_ADMIN)
                .build();
        final InMemoryUserDetailsManager manager = new InMemoryUserDetailsManager(systemAdmin);
        getTrustedUsers().forEach(manager::createUser);
        return manager;
    }

    private Collection<UserDetails> getTrustedUsers(){
        return appProperties.getTrustedCommonNames().stream()
                .map(cn -> User.withUsername(cn).roles(ADMIN, USER).password("NOT-USED").build())
                .collect(Collectors.toList());
    }

    @Bean
    PasswordEncoder passwordEncoder(){ return new BCryptPasswordEncoder();}

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception{
        return http.headers(hds->hds.xssProtection(HeadersConfigurer.XXssConfig::disable)
                .contentSecurityPolicy(csp->csp.policyDirectives("default-src 'self'; script-src 'self'")))
            .cors(cors-> cors.configurationSource(corsConfigurationSource()))
            .sessionManagement(sesn->sesn.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .csrf(AbstractHttpConfigurer::disable)
            .httpBasic(Customizer.withDefaults())
            .build();
            // .addFilterBefore(new ClientCertificateFilter(), X509AuthenticationFilter.class)
            //     .x509(x509->x509.subjectPrincipalRegex(CN_CERTIFICATE_PRINCIPAL))
            //     .authorizeHttpRequests(auth -> {
            //         final var anyUriUnderRoot = auth.requestMatchers(BASE_URI_PATH);
            //         log.info("anyUriUnderRoot: {}", anyUriUnderRoot);
            //         // if(Arrays.stream(environment.getActiveProfiles()).anyMatch(prof -> Set.of(LOCAL, DEV).contains(prof.toLowerCase()))){
            //         //     log.debug("** SecurityConfig: Enabling all requests for local/dev environment. Active Enrironment Profiles: {}", Arrays.toString(environment.getActiveProfiles()));
            //         if(appProperties.isEnabledTrustedUsers()){
            //             log.debug("** SecurityConfig: Enabling all requests for Dev/Test");
            //             anyUriUnderRoot.permitAll();
            //         }else{
            //             anyUriUnderRoot.hasRole(USER);
            //         }
            //         auth.requestMatchers(PASS_THROUGH_URIS).permitAll();
            //     }
            // )
            // .httpBasic(Customizer.withDefaults())
            // .build();

    }

    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowCredentials(true);
        configuration.setAllowedOriginPatterns(List.of("https://*.yxldev.com", "http://localhost:*"));
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

}
