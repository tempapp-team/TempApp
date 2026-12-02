
package com.tempapp.controller;

import com.tempapp.dto.LoginRequest;
import com.tempapp.dto.LoginResponse;
import com.tempapp.dto.RefreshRequest;
import com.tempapp.service.LoginService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final LoginService loginService;

    public AuthController(LoginService loginService) {
        this.loginService = loginService;
    }

    // Вход пользователя
    @PostMapping("/login")
    @ResponseStatus(HttpStatus.OK)
    public LoginResponse login(
            @Valid @RequestBody LoginRequest request
    ) {
        return loginService.login(request);
    }

    // Обновление пары токенов
    @PostMapping("/refresh")
    @ResponseStatus(HttpStatus.OK)
    public LoginResponse refresh(
            @Valid @RequestBody RefreshRequest request
    ) {
        return loginService.refresh(request.getRefreshToken());
    }

    // Выход пользователя
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @Valid @RequestBody RefreshRequest request
    ) {
        loginService.logout(request.getRefreshToken());

        return ResponseEntity.noContent().build();
    }

}
