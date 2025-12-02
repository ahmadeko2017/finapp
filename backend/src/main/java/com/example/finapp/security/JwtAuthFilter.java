package com.example.finapp.security;

import com.example.finapp.domain.entity.User;
import com.example.finapp.exception.ApiException;
import com.example.finapp.repository.UserRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.io.IOException;
import java.util.Optional;

@Component
@Slf4j
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtTokenProvider tokenProvider;
    private final UserRepository userRepo;
    private final HandlerExceptionResolver resolver; // Field ini sekarang diinisialisasi melalui konstruktor

    /**
     * FIX KRITIS: Konstruktor eksplisit dengan @Qualifier pada parameter
     * untuk menyelesaikan UnsatisfiedDependencyException.
     */
    @Autowired
    public JwtAuthFilter(
            JwtTokenProvider tokenProvider,
            UserRepository userRepo,
            @Qualifier("handlerExceptionResolver") HandlerExceptionResolver resolver) { // Qualifier DITEMPATKAN DI SINI
        this.tokenProvider = tokenProvider;
        this.userRepo = userRepo;
        this.resolver = resolver;
    }


    @Override
    protected void doFilterInternal(HttpServletRequest req,
                                    HttpServletResponse res,
                                    FilterChain chain) throws ServletException, IOException {

        // Menggunakan try-catch di luar untuk menangani semua exception (termasuk ApiException)
        // dan mendelegasikannya ke Spring MVC untuk respons yang benar.
        try {
            if (SecurityContextHolder.getContext().getAuthentication() != null) {
                chain.doFilter(req, res);
                return;
            }

            String authHeader = req.getHeader("Authorization");

            // 1. Ekstraksi Token
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                chain.doFilter(req, res);
                return;
            }

            String token = authHeader.substring(7);

            // 2. Validasi Token & Ambil Claims
            Claims c;
            try {
                if (!tokenProvider.isValid(token)) {
                    throw ApiException.unauthorized("INVALID_TOKEN", "Token is not valid.");
                }
                c = tokenProvider.parse(token);

            } catch (JwtException e) {
                // Tangkap pengecualian seperti Token Expired
                log.warn("JWT Exception: {}", e.getMessage());
                throw ApiException.unauthorized("INVALID_TOKEN", "Invalid or expired token.");
            }

            // Ambil User ID dari Subject
            Long userId;
            try {
                userId = Long.valueOf(c.getSubject());
            } catch (NumberFormatException e) {
                log.error("Token Subject is not a valid User ID: {}", c.getSubject(), e);
                throw ApiException.unauthorized("INVALID_TOKEN", "Token contains invalid subject format.");
            }

            // 3. Muat User dari Database
            Optional<User> maybeUser = userRepo.findById(userId);

            if (maybeUser.isPresent()) {

                // 4. Set Otentikasi
                UserPrincipal principal = new UserPrincipal(maybeUser.get());
                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());

                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(req));
                SecurityContextHolder.getContext().setAuthentication(authToken);
                log.debug("Authentication set for User ID: {}", userId);
            } else {
                log.warn("User ID {} found in token but not in database.", userId);
                throw ApiException.unauthorized("USER_NOT_FOUND", "User associated with token not found.");
            }

            // Lanjutkan ke filter berikutnya dalam chain
            chain.doFilter(req, res);

        } catch (ApiException e) {
            log.warn("API Exception during JWT validation: {}", e.getMessage());
            // Gunakan resolver untuk mendelegasikan ApiException (mis. 401 Unauthorized)
            resolver.resolveException(req, res, null, e);
        } catch (Exception e) {
            log.error("Unhandled Exception during JWT filter: {}", e.getMessage(), e);
            // Tangani pengecualian tak terduga lainnya
            resolver.resolveException(req, res, null, e);
        }
    }
}