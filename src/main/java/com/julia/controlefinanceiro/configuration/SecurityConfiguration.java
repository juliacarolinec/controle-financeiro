package com.julia.controlefinanceiro.configuration;

import com.julia.controlefinanceiro.security.CustomAuthentication;
import com.julia.controlefinanceiro.security.LoginSocialSuccessHandler;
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
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration @EnableWebSecurity @EnableMethodSecurity
public class SecurityConfiguration {
    @Bean
    @Order(2)
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   LoginSocialSuccessHandler successHandler,
                                                   SecurityContextRepository securityContextRepository)
            throws Exception {

        return http
                .cors(Customizer.withDefaults())
                .csrf(AbstractHttpConfigurer::disable)
                .securityContext(context -> {
                    context.securityContextRepository(securityContextRepository);
                })
                .httpBasic(Customizer.withDefaults())
                .authorizeHttpRequests(authorize -> {

                    authorize.dispatcherTypeMatchers(
                            DispatcherType.ERROR
                    ).permitAll();

                    authorize.requestMatchers(
                            HttpMethod.POST, "/usuarios"
                    ).permitAll();

                    authorize.requestMatchers(
                            "/oauth2/**", "/login/**", "/login"
                    ).permitAll();

                    authorize.requestMatchers(
                            HttpMethod.GET, "/categorias", "/categorias/**"
                    ).access((authentication, context) -> {
                        var auth = authentication.get();

                        return new AuthorizationDecision(
                                auth instanceof CustomAuthentication
                                        && auth.isAuthenticated()
                        );
                    });

                    authorize.requestMatchers(
                            "/categorias", "/categorias/**"
                    ).denyAll();

                    authorize.anyRequest().access((authentication, context) -> {

                        var auth = authentication.get();

                        return new AuthorizationDecision(
                                auth instanceof CustomAuthentication
                                        && auth.isAuthenticated()
                        );
                    });
                })
                .oauth2Login(oauth2 -> {
                    oauth2.successHandler(successHandler);
                })
                .build();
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

        configuration.setAllowedOrigins(List.of("http://localhost:4200"));

        configuration.setAllowedMethods(
                List.of("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS")
        );

        configuration.setAllowedHeaders(
                List.of("Authorization", "Content-Type")
        );

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }
}
