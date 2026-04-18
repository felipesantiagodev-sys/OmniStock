package com.projeto.omnistock.service;

import com.projeto.omnistock.dto.LoginRequest;
import com.projeto.omnistock.dto.LoginResponse;
import com.projeto.omnistock.repository.UsuarioRepository;
import com.projeto.omnistock.security.JwtUtil;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AuthenticationManager authManager;
    private final JwtUtil jwtUtil;
    private final UsuarioRepository usuarioRepository;

    public AuthService(AuthenticationManager authManager, JwtUtil jwtUtil,
                       UsuarioRepository usuarioRepository) {
        this.authManager = authManager;
        this.jwtUtil = jwtUtil;
        this.usuarioRepository = usuarioRepository;
    }

    public LoginResponse login(LoginRequest request) {
        Authentication auth = authManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.login(), request.senha())
        );
        String token = jwtUtil.generateToken(auth.getName());
        var usuario = usuarioRepository.findByLogin(auth.getName()).orElseThrow();
        return new LoginResponse(token, 86400000L, usuario.getPerfil().name());
    }
}
