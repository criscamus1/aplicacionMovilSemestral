package com.example.mpaz.controller;

import com.example.mpaz.model.Usuario;
import com.example.mpaz.repository.UsuarioRepository;
import com.example.mpaz.security.JwtUtils;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    // Lo que manda la app para iniciar sesión
    public record LoginRequest(String correo, String clave) {}

    // Lo que devuelve el backend: el token + quién es
    public record LoginResponse(String token, String nombre, String perfil) {}

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    public AuthController(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder, JwtUtils jwtUtils) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtils = jwtUtils;
    }

    // 1. Registrarse
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Usuario usuario) {
        if (usuarioRepository.findByCorreo(usuario.getCorreo()).isPresent()) {
            return ResponseEntity.badRequest().body("Ese correo ya está registrado.");
        }
        // Encriptamos la contraseña antes de guardarla
        usuario.setClave(passwordEncoder.encode(usuario.getClave()));
        usuarioRepository.save(usuario);
        return ResponseEntity.ok("Usuario registrado exitosamente.");
    }

    // 2. Iniciar sesión (devuelve el token, el nombre y el perfil)
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        var encontrado = usuarioRepository.findByCorreo(request.correo());

        if (encontrado.isPresent() && passwordEncoder.matches(request.clave(), encontrado.get().getClave())) {
            Usuario usuario = encontrado.get();
            String token = jwtUtils.generateToken(usuario.getCorreo());
            return ResponseEntity.ok(new LoginResponse(token, usuario.getNombre(), usuario.getPerfil()));
        }

        return ResponseEntity.status(401).body("Correo o contraseña incorrectos.");
    }
}
