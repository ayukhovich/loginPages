package com.example.auth.config;

import com.example.auth.entity.User;
import com.example.auth.repository.UserRepository;
import com.example.auth.service.ApiKeyService;
import com.example.auth.service.DeactivationService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.Optional;

@Component
public class ApiKeyAuthenticationFilter extends OncePerRequestFilter {

    private final ApiKeyService apiKeyService;
    private final DeactivationService deactivationService;
    private final UserRepository userRepository;

    @Autowired
    public ApiKeyAuthenticationFilter(ApiKeyService apiKeyService, 
                                     DeactivationService deactivationService,
                                     UserRepository userRepository) {
        this.apiKeyService = apiKeyService;
        this.deactivationService = deactivationService;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String apiKey = request.getHeader("Authorization");

        if (apiKey != null && apiKey.startsWith("Bearer ")) {
            Optional<com.example.auth.entity.ApiKey> validKey = apiKeyService.validateApiKey(apiKey);

            if (validKey.isPresent()) {
                com.example.auth.entity.ApiKey key = validKey.get();
                String userId = key.getUserId();
                
                if (deactivationService.isUserDeactivated(userId)) {
                    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    response.setContentType("application/json");
                    response.getWriter().write("{\"error\":\"USER_DEACTIVATED\",\"message\":\"Your account has been temporarily deactivated\"}");
                    return;
                }
                
                Optional<User> userOpt = userRepository.findByUserId(userId);
                if (userOpt.isPresent()) {
                    User user = userOpt.get();
                    UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                        userId,
                        null,
                        Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + user.getRole().getName()))
                    );

                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            }
        }

        filterChain.doFilter(request, response);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return path.startsWith("/swagger-ui") ||
               path.startsWith("/v3/api-docs") ||
               path.startsWith("/generateKey") ||
               !path.startsWith("/api/");
    }
}
