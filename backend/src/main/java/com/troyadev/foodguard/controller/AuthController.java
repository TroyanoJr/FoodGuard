package com.troyadev.foodguard.controller;
import com.troyadev.foodguard.dto.AuthDtos.*;
import com.troyadev.foodguard.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/auth")
public class AuthController {
    private final AuthService auth;
    public AuthController(AuthService auth){this.auth=auth;}
    @PostMapping("/register") @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody Credentials input){return auth.register(input);}
    @PostMapping("/login") public AuthResponse login(@Valid @RequestBody Credentials input){return auth.login(input);}
}
