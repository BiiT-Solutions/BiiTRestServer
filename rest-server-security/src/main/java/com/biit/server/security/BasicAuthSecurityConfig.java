package com.biit.server.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.Collections;
import java.util.List;

@Configuration
@EnableWebSecurity
@Order(2)
public class BasicAuthSecurityConfig implements WebMvcConfigurer {

    private static final String PROTECTED_ENDPOINTS = "/*/basic-auth/**";
    private static final String DEFAULT_USER = "guest";
    private static final String DEFAULT_PASSWORD = "password";

    @Value("${server.cors.domains:#{null}}")
    private List<String> serverCorsDomains;

    @Value("${spring.api.basic-auth.username:#{null}}")
    private String propertyUsername;

    @Value("${spring.api.basic-auth.password:#{null}}")
    private String propertyPassword;

    @Value("#{'${spring.api.basic-auth.roles:VIEWER}'.split(',')}")
    private List<String> authorities;


    @Bean
    public SecurityFilterChain simpleUserAndPassword(HttpSecurity http) throws Exception {
        http
                //Disable cors headers
                .cors(cors -> cors.configurationSource(generateCorsConfigurationSource()))
                //Disable csrf protection
                .csrf(AbstractHttpConfigurer::disable)
                .securityMatcher(PROTECTED_ENDPOINTS)
                .authenticationManager(adminAuthenticationProvider())
                .authorizeHttpRequests(authorize -> authorize.anyRequest().authenticated())
                .httpBasic(Customizer.withDefaults());
        return http.build();
    }

    private CorsConfigurationSource generateCorsConfigurationSource() {
        final CorsConfiguration configuration = new CorsConfiguration();
        if (serverCorsDomains == null || serverCorsDomains.contains("*")) {
            configuration.setAllowedOriginPatterns(Collections.singletonList("*"));
        } else {
            configuration.setAllowedOrigins(serverCorsDomains);
            configuration.setAllowCredentials(true);
        }
        configuration.addAllowedHeader("*");
        configuration.addAllowedMethod("*");
        configuration.addExposedHeader(HttpHeaders.AUTHORIZATION);
        final UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }


    private AuthenticationManager adminAuthenticationProvider() {
        final DaoAuthenticationProvider authenticationProvider = new DaoAuthenticationProvider();
        authenticationProvider.setUserDetailsService(adminUsers());
        return new ProviderManager(authenticationProvider);
    }


    private InMemoryUserDetailsManager adminUsers() {
        final String username = this.propertyUsername != null ? this.propertyUsername : DEFAULT_USER;
        final String password = this.propertyPassword != null ? this.propertyPassword : DEFAULT_PASSWORD;

        final UserDetails user = User.withDefaultPasswordEncoder()
                .username(username)
                .password(password)
                .roles(authorities.toArray(new String[0]))
                .build();
        return new InMemoryUserDetailsManager(user);
    }

}
