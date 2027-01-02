package com.julia.controlefinanceiro.configuration;

import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import com.julia.controlefinanceiro.security.CustomAuthentication;
import com.julia.controlefinanceiro.security.LoginSocialSuccessHandler;
import com.julia.controlefinanceiro.security.CustomAuthenticationProvider;
import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.security.config.http.SessionCreationPolicy;

import java.util.List;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Configuration @EnableWebSecurity @EnableMethodSecurity
public class SecurityConfiguration {
    @Bean
    @Order(3)
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JWKSource<SecurityContext> jwkSource,
            @Value("${saveflow.oauth2.issuer}") String issuer)
            throws Exception {

        return http
                .cors(Customizer.withDefaults())
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.decoder(
                                criarApiJwtDecoder(jwkSource, issuer)
                        )))
                .authorizeHttpRequests(authorize -> {

                    authorize.dispatcherTypeMatchers(
                            DispatcherType.ERROR
                    ).permitAll();

                    authorize.requestMatchers(
                            HttpMethod.POST, "/usuarios"
                    ).permitAll();

                    authorize.requestMatchers(
                            HttpMethod.GET, "/categorias", "/categorias/**"
                    ).hasAuthority("SCOPE_saveflow.api");

                    authorize.requestMatchers(
                            "/categorias", "/categorias/**"
                    ).denyAll();

                    authorize.anyRequest()
                            .hasAuthority("SCOPE_saveflow.api");
                })
                .build();
    }

    @Bean
    @Order(2)
    public SecurityFilterChain loginSecurityFilterChain(
            HttpSecurity http,
            CustomAuthenticationProvider provider,
            LoginSocialSuccessHandler successHandler,
            SecurityContextRepository securityContextRepository)
            throws Exception {

        return http
                .securityMatcher(
                        "/login",
                        "/login/**",
                        "/oauth2/authorization/**",
                        "/logout",
                        "/default-ui.css",
                        "/favicon.ico"
                )
                .cors(Customizer.withDefaults())
                .authenticationProvider(provider)
                .securityContext(context -> context
                        .securityContextRepository(securityContextRepository))
                .authorizeHttpRequests(authorize -> {
                    authorize.requestMatchers(
                            "/login",
                            "/login/**",
                            "/oauth2/authorization/**"
                    ).permitAll();

                    authorize.requestMatchers(
                            HttpMethod.GET, "/default-ui.css", "/favicon.ico"
                    ).permitAll();

                    authorize.anyRequest().authenticated();
                })
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .failureUrl("/login?error")
                        .permitAll())
                .oauth2Login(oauth2 -> oauth2
                        .loginPage("/login")
                        .failureUrl("/login?error")
                        .successHandler(successHandler))
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .invalidateHttpSession(true)
                        .clearAuthentication(true)
                        .deleteCookies("JSESSIONID")
                        .logoutSuccessHandler(
                                new HttpStatusReturningLogoutSuccessHandler(
                                        HttpStatus.NO_CONTENT
                                )
                        )
                        .permitAll())
                .build();
    }

    private JwtDecoder criarApiJwtDecoder(
            JWKSource<SecurityContext> jwkSource,
            String issuer) {

        NimbusJwtDecoder decoder = NimbusJwtDecoder
                .withJwkSource(jwkSource)
                .jwsAlgorithm(SignatureAlgorithm.RS256)
                .build();

        decoder.setJwtValidator(
                new DelegatingOAuth2TokenValidator<>(
                        JwtValidators.createDefaultWithIssuer(issuer),
                        new JwtAudienceValidator("saveflow-api"),
                        new JwtClaimValidator<String>(
                                "usuario_id", this::uuidValido
                        ),
                        new JwtClaimValidator<Instant>(
                                "exp", Objects::nonNull
                        )
                )
        );

        return decoder;
    }

    private boolean uuidValido(String usuarioId) {
        if (usuarioId == null) {
            return false;
        }

        try {
            return UUID.fromString(usuarioId)
                    .toString().equalsIgnoreCase(usuarioId);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(10);
    }
    @Bean
    public SecurityContextRepository securityContextRepository(){
        return new HttpSessionSecurityContextRepository();
    }
    @Bean
    public UrlBasedCorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(
                List.of("http://localhost:4200")
        );

        configuration.setAllowedMethods(
                List.of("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS")
        );

        configuration.setAllowedHeaders(
                List.of("Authorization", "Content-Type")
        );

        CorsConfiguration loginConfiguration =
                new CorsConfiguration(configuration);

        loginConfiguration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/login", loginConfiguration);
        source.registerCorsConfiguration("/login/**", loginConfiguration);
        source.registerCorsConfiguration("/logout", loginConfiguration);
        source.registerCorsConfiguration("/**", configuration);

        return source;
    }
}
