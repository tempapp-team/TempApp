package com.tempapp.service;

import com.tempapp.dto.UserCreateRequest;
import com.tempapp.dto.UserResponse;
import com.tempapp.entity.User;
import com.tempapp.repository.UserRepository;
import com.tempapp.exception.EmailAlreadyExistsException;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserResponse createUser(UserCreateRequest request) {

        // Проверяем, существует ли пользователь с таким email
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new EmailAlreadyExistsException(
                    "Пользователь с таким email уже существует"
            );
        }

        // Создаём пользователя
        User user = new User();

        user.setEmail(request.getEmail());
        user.setDisplayName(request.getDisplayName());

        // Хешируем пароль перед сохранением
        user.setPasswordHash(
                passwordEncoder.encode(request.getPassword())
        );

        // Устанавливаем часовой пояс
        if (request.getTimezone() != null
                && !request.getTimezone().isBlank()) {
            user.setTimezone(request.getTimezone());
        }

        // Сохраняем пользователя
        User savedUser = userRepository.saveAndFlush(user);

        // Формируем ответ
        UserResponse response = new UserResponse();

        response.setId(savedUser.getId());
        response.setEmail(savedUser.getEmail());
        response.setDisplayName(savedUser.getDisplayName());
        response.setTimezone(savedUser.getTimezone());
        response.setCreatedAt(savedUser.getCreatedAt());

        return response;
    }
}