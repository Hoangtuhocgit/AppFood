package com.ecommerce.afood.security;

import com.ecommerce.afood.enums.UserRole;
import com.ecommerce.afood.model.User;
import com.ecommerce.afood.repository.UserRepository;
import com.ecommerce.afood.util.JwtUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class OAuth2LoginSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;

    // Inject Frontend URL from application.properties to avoid hardcoding
    @Value("${app.oauth2.redirect-uri:http://localhost:3000/oauth2/redirect}")
    private String redirectUri;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();

        // 1. Safe extraction of email and name
        String email = oAuth2User.getAttribute("email");
        String name = oAuth2User.getAttribute("name");

        if (email == null) {
            // Handle case where provider doesn't return email (rare but possible)
            throw new ServletException("Email not found from OAuth2 provider");
        }

        // 2. Process User: If exists -> Update; If new -> Create
        User user = saveOrUpdateUser(email, name);

        // 3. Generate Tokens
        String accessToken = jwtUtil.generateAccessToken(email, user.getRole().name());
        String refreshToken = jwtUtil.generateRefreshToken(email);

        // 4. Redirect to Frontend
        String targetUrl = UriComponentsBuilder.fromUriString(redirectUri)
                .queryParam("accessToken", accessToken)
                .queryParam("refreshToken", refreshToken)
                .build().toUriString();

        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }

    private User saveOrUpdateUser(String email, String name) {
        Optional<User> existingUser = userRepository.findByEmail(email);

        if (existingUser.isPresent()) {
            // Optional: Update existing user info if needed (e.g., update avatar)
            return existingUser.get();
        } else {
            // Register new user
            User newUser = new User();
            newUser.setEmail(email);
            newUser.setFullName(name != null ? name : "User");
            newUser.setRole(UserRole.CUSTOMER); // Default role for new users
            // Set dummy password or mark as OAuth2 account
            newUser.setPassword(UUID.randomUUID().toString());

            return userRepository.save(newUser);
        }
    }
}