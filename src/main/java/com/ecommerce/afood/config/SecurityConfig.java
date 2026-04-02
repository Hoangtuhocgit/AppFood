package com.ecommerce.afood.config;

import com.ecommerce.afood.security.CustomOAuth2UserService;
import com.ecommerce.afood.security.CustomUserDetailsService;
import com.ecommerce.afood.security.JwtAuthFilter;
import com.ecommerce.afood.security.OAuth2LoginSuccessHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

        private final JwtAuthFilter jwtAuthFilter;
        private final CustomUserDetailsService customUserDetailsService;
        private final CustomOAuth2UserService customOAuth2UserService;
        private final OAuth2LoginSuccessHandler oAuth2LoginSuccessHandler;

        @Bean
        public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

                http
                                .cors(Customizer.withDefaults())
                                .csrf(csrf -> csrf.disable())
                                .sessionManagement(session -> session
                                                .sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                                .authorizeHttpRequests(auth -> auth

                                                .requestMatchers(
                                                                "/api/v1/auth/**",
                                                                "/api/v1/auth/google",
                                                                "/api/v1/payment-gateways/callback/**",
                                                                "/swagger-ui/**",
                                                                "/v3/api-docs/**")
                                                .permitAll()

                                                .requestMatchers(HttpMethod.GET, "/api/v1/foods/**").permitAll()
                                                .requestMatchers(HttpMethod.GET, "/api/v1/categories/**").permitAll()
                                                .requestMatchers(HttpMethod.GET, "/api/v1/restaurants").permitAll()
                                                .requestMatchers(HttpMethod.GET, "/api/v1/restaurants/*").permitAll()
                                                .requestMatchers(HttpMethod.GET, "/api/v1/discounts/**").permitAll()

                                                .requestMatchers(
                                                                "/api/v1/carts/**",
                                                                "/api/v1/cart-items/**",
                                                                "/api/v1/orders/customer/**",
                                                                "/api/v1/payment-gateways/init/**",
                                                                "/api/v1/payment-transactions/order/**",
                                                                "/api/v1/reviews/**",
                                                                "/api/v1/messages/**",
                                                                "/api/v1/chat/**",
                                                                "/api/v1/discounts/apply/**",
                                                                "/api/v1/location-tracking/order/**",
                                                                "/api/v1/users/me",
                                                                "/api/v1/orders/my/**",
                                                                "/api/v1/order-discounts",
                                                                "/api/v1/order-discounts/order/**")
                                                .hasRole("CUSTOMER")

                                                .requestMatchers(
                                                                "/api/v1/orders/shipper/**",
                                                                "/api/v1/location-tracking/**",
                                                                "/api/v1/shippers/me/**")
                                                .hasRole("SHIPPER")

                                                .requestMatchers(
                                                                "/api/v1/restaurants/me",
                                                                "/api/v1/restaurants/me/**",
                                                                "/api/v1/restaurants/report/**",
                                                                "/api/v1/shippers/online")
                                                .hasRole("RESTAURANT")

                                                .requestMatchers(
                                                                "/api/v1/restaurants/admin/**",
                                                                "/api/v1/foods/**",
                                                                "/api/v1/discounts/**",
                                                                "/api/v1/orders/*/assign-shipper",
                                                                "/api/v1/orders/*/confirm",
                                                                "/api/v1/orders/*/reject",
                                                                "/api/v1/categories/**")
                                                .hasAnyRole("RESTAURANT", "ADMIN")

                                                .requestMatchers(
                                                                "/api/v1/users/**",
                                                                "/api/v1/shippers/**",
                                                                "/api/v1/categories/**",
                                                                "/api/v1/restaurants/**",
                                                                "/api/v1/admin/**")
                                                .hasRole("ADMIN")

                                                .anyRequest().authenticated())

                        .oauth2Login(oauth2 -> oauth2
                                .userInfoEndpoint(userInfo -> userInfo
                                        .userService(customOAuth2UserService) // Bước 3
                                )
                                .successHandler(oAuth2LoginSuccessHandler) // Bước 4
                        )

                                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

                return http.build();
        }

        @Bean
        public CorsConfigurationSource corsConfigurationSource() {
                CorsConfiguration config = new CorsConfiguration();
                config.setAllowedOrigins(List.of(
                                "http://localhost:3000",
                                "http://localhost:5500",
                                "http://127.0.0.1:5500",
                                "http://localhost:5173"));
                config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
                config.setAllowedHeaders(List.of("*"));
                config.setAllowCredentials(true);

                UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
                source.registerCorsConfiguration("/**", config);
                return source;
        }

        @Bean
        public DaoAuthenticationProvider daoAuthenticationProvider() {
                DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
                provider.setUserDetailsService(customUserDetailsService);
                provider.setPasswordEncoder(passwordEncoder());
                return provider;
        }

        @Bean
        public PasswordEncoder passwordEncoder() {
                return new BCryptPasswordEncoder();
        }

        @Bean
        public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
                return config.getAuthenticationManager();
        }
}
