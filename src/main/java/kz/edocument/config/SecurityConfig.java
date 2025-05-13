package kz.edocument.config;

import kz.edocument.security.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.config.annotation.method.configuration.EnableReactiveMethodSecurity;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.SecurityWebFiltersOrder;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.authentication.AuthenticationWebFilter;
import org.springframework.security.web.server.context.NoOpServerSecurityContextRepository;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsConfigurationSource;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;
import reactor.core.publisher.Mono;

import java.util.List;

@Configuration
@EnableWebFluxSecurity
@EnableReactiveMethodSecurity
public class SecurityConfig {
    @Bean
    public SecurityWebFilterChain securityWebFilterChain(
            ServerHttpSecurity http,
            AuthenticationManager authenticationManager,
            AuthenticationConverter authenticationConverter,
            JwtConfigurationProperties jwtConfigurationProperties) {

        AuthenticationWebFilter authenticationWebFilter = new AuthenticationWebFilter(authenticationManager);
        authenticationWebFilter.setServerAuthenticationConverter(authenticationConverter);

        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .securityContextRepository(NoOpServerSecurityContextRepository.getInstance())
                .httpBasic(ServerHttpSecurity.HttpBasicSpec::disable)
                .formLogin(ServerHttpSecurity.FormLoginSpec::disable)
                .logout(ServerHttpSecurity.LogoutSpec::disable)
                .authorizeExchange(auth -> auth.pathMatchers(
                                "/api/verification",
                                "/api/verification/liveness/start",
                                "/api/verification/liveness/createEmptyLivenessSession",
                                "/api/verification/stage/status",
                                "/api/otp/send",
                                "/api/otp/status",
                                "/api/otp/verify",
                                "/api/admin/auth/login",
                                "/swagger/**",
                                "/actuator/**")
                        .permitAll())
                .authorizeExchange(auth -> auth
                        .pathMatchers(
                                "/api/verification/organization/token",
                                "/api/verification/status/{userId}",
                                "/api/verification/personal/data/{userId}",
                                "/api/verification/personal/data/{userId}/photo",
                                "/api/blacklist/iin",
                                "/api/blacklist/name")
                        .hasRole(IdentificationRoles.ORGANIZATION.name()))
                .authorizeExchange(auth -> auth.pathMatchers("/api/photo/iin/{iin}").hasRole(IdentificationRoles.SERVICE.name()))
                .authorizeExchange(auth -> auth
                        .pathMatchers("/api/admin/verification/report").hasAnyRole(Role.ADMIN.name(), Role.USER.name(), Role.HELP_DESK.name())
                        .pathMatchers("/api/admin/kisc/report/transactions").hasRole(Role.ADMIN.name())
                        .pathMatchers("/api/admin/kisc/report/act").hasRole(Role.ADMIN.name())
                        .pathMatchers("/api/admin/organization/save").hasRole(Role.ADMIN.name())
                        .pathMatchers(HttpMethod.GET, "/api/admin/settings").hasRole(Role.ADMIN.name())
                        .pathMatchers(HttpMethod.PUT, "/api/admin/settings").hasRole(Role.ADMIN.name())
                        .pathMatchers("/api/admin/verification/sessions/{userId}").hasRole(Role.HELP_DESK.name())
                )
//                .oauth2ResourceServer(oauth2 -> oauth2
//                        .jwt(jwt -> jwt.jwtAuthenticationConverter(grantedAuthoritiesExtractor()).jwkSetUri(jwtConfigurationProperties.getJwkSetUri())))
                .addFilterAt(authenticationWebFilter, SecurityWebFiltersOrder.AUTHENTICATION)
                .build();
    }

/*
    @Bean
    public Converter<Jwt, Mono<AbstractAuthenticationToken>> grantedAuthoritiesExtractor() {
        JwtAuthenticationConverter jwtAuthenticationConverter = new JwtAuthenticationConverter();
        jwtAuthenticationConverter.setJwtGrantedAuthoritiesConverter(new JwtAuthoritiesExtractor());
        return new ReactiveJwtAuthenticationConverterAdapter(jwtAuthenticationConverter);
    }
*/

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("*"));
        configuration.setAllowedMethods(List.of("*"));
        configuration.setAllowedHeaders(List.of("*"));
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

}
