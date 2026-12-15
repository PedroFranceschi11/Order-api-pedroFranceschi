package com.pedrofranceschi.orderapi.controller;

import com.pedrofranceschi.orderapi.dto.LoginRequestDTO;
import com.pedrofranceschi.orderapi.dto.RegisterRequestDTO;
import com.pedrofranceschi.orderapi.dto.LoginResponseDTO;
import com.pedrofranceschi.orderapi.services.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@RequestBody @Valid LoginRequestDTO body) {
        return ResponseEntity.ok(authService.login(body));
    }

    @PostMapping("/register")
    public ResponseEntity<LoginResponseDTO> register(@RequestBody @Valid RegisterRequestDTO body) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(body));
    }
}

