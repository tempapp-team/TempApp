
package com.tempapp.security;

import com.tempapp.entity.User;
import com.tempapp.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserRepository userRepository;

    public JwtAuthenticationFilter(
            JwtService jwtService,
            UserRepository userRepository
    ) {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        // Получаем заголовок Authorization
        String authHeader = request.getHeader("Authorization");

        // Если Bearer-токена нет, передаём запрос дальше
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // Извлекаем сам токен
        String token = authHeader.substring(7);

        UUID userId;

        // Проверяем подпись, срок действия и содержимое токена
        try {
            if (!jwtService.isTokenValid(token)) {
                filterChain.doFilter(request, response);
                return;
            }

            userId = jwtService.extractUserId(token);

        } catch (RuntimeException exception) {
            // Некорректный токен не должен приводить к ошибке сервера
            filterChain.doFilter(request, response);
            return;
        }

        // Не перезаписываем уже установленную авторизацию
        if (SecurityContextHolder.getContext().getAuthentication() == null) {

            // Ищем пользователя по UUID из JWT
            User user = userRepository.findById(userId).orElse(null);

            if (user != null) {

                // Создаём данные авторизованного пользователя
                UserDetails userDetails = org.springframework.security.core.userdetails.User
                        .withUsername(user.getEmail())
                        .password(user.getPasswordHash())
                        .roles("USER")
                        .build();

                // Создаём объект аутентификации
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,
                                userDetails.getAuthorities()
                        );

                authentication.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request)
                );

                // Сохраняем авторизацию в контексте Spring Security
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        }

        // Передаём запрос следующему фильтру
        filterChain.doFilter(request, response);
    }
}
