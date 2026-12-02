package com.example.mpaz.config;

import com.example.mpaz.model.Material;
import com.example.mpaz.model.Usuario;
import com.example.mpaz.repository.MaterialRepository;
import com.example.mpaz.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

// Se ejecuta al iniciar el backend: crea los 3 usuarios de prueba y material de ejemplo (datos ficticios)
@Component
public class DatosIniciales implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final MaterialRepository materialRepository;
    private final PasswordEncoder passwordEncoder;

    public DatosIniciales(UsuarioRepository usuarioRepository, MaterialRepository materialRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.materialRepository = materialRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        // 3 usuarios, uno por perfil (clave 123456)
        crearUsuario("Sofía Pérez", "estudiante@prueba.com", "Estudiante");
        crearUsuario("Andrea Rojas", "docente@prueba.com", "Docente");
        crearUsuario("Jefatura UTP", "utp@prueba.com", "UTP");

        // Material de ejemplo (solo si la tabla está vacía)
        if (materialRepository.count() == 0) {
            materialRepository.save(new Material("Sumar es juntar", "Matemáticas", "Unidad 2", "Actividad",
                    "Sumar es juntar. Tienes 3 manzanas y te regalan 2. ¡Ahora tienes 5!",
                    "¿Cuánto es 3 + 6?", "9,8,10", "9", "Andrea Rojas", "Publicado"));
            materialRepository.save(new Material("Palabras con H", "Lenguaje", "Unidad 1", "Guía",
                    "La H no suena, pero se escribe: helado, hola, huevo.",
                    "", "", "", "Andrea Rojas", "Publicado"));
            materialRepository.save(new Material("Partes de la planta", "Ciencias", "Unidad 2", "Actividad",
                    "Las plantas tienen raíz, tallo, hojas y flores. La raíz está bajo la tierra.",
                    "¿Qué parte de la planta está bajo la tierra?", "Raíz,Flor,Hoja", "Raíz", "Andrea Rojas", "En revisión"));
        }
    }

    private void crearUsuario(String nombre, String correo, String perfil) {
        if (usuarioRepository.findByCorreo(correo).isEmpty()) {
            usuarioRepository.save(new Usuario(nombre, correo, passwordEncoder.encode("123456"), perfil));
        }
    }
}
