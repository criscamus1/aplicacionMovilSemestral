package com.example.mpaz.controller;

import com.example.mpaz.model.Material;
import com.example.mpaz.model.Usuario;
import com.example.mpaz.repository.MaterialRepository;
import com.example.mpaz.repository.UsuarioRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

// Todos estos endpoints piden token (ver SecurityConfig)
@RestController
@RequestMapping("/api/materiales")
public class MaterialController {

    // Lo que manda UTP al autorizar o rechazar
    public record EstadoRequest(String estado, String observacion) {}

    private final MaterialRepository materialRepository;
    private final UsuarioRepository usuarioRepository;

    public MaterialController(MaterialRepository materialRepository, UsuarioRepository usuarioRepository) {
        this.materialRepository = materialRepository;
        this.usuarioRepository = usuarioRepository;
    }

    // Docente y UTP: todo el material
    @GetMapping
    public List<Material> listar() {
        return materialRepository.findAll();
    }

    // Estudiante: solo el material publicado (autorizado por UTP)
    @GetMapping("/publicados")
    public List<Material> publicados() {
        return materialRepository.findByEstado("Publicado");
    }

    // Docente y UTP: cargar material
    @PostMapping
    public ResponseEntity<?> crear(@RequestBody Material material, Principal principal) {
        // principal.getName() = el correo que venía dentro del token
        Usuario usuario = usuarioRepository.findByCorreo(principal.getName()).orElse(null);
        if (usuario == null || usuario.getPerfil().equals("Estudiante")) {
            return ResponseEntity.status(403).body("Solo docentes y UTP pueden cargar material.");
        }

        material.setAutor(usuario.getNombre());
        // Lo que carga UTP queda publicado; lo del docente espera la autorización de UTP
        if (usuario.getPerfil().equals("UTP")) {
            material.setEstado("Publicado");
        } else {
            material.setEstado("En revisión");
        }
        return ResponseEntity.ok(materialRepository.save(material));
    }

    // Solo UTP: autorizar, rechazar o deshabilitar
    @PutMapping("/{id}/estado")
    public ResponseEntity<?> cambiarEstado(@PathVariable Long id, @RequestBody EstadoRequest request, Principal principal) {
        Usuario usuario = usuarioRepository.findByCorreo(principal.getName()).orElse(null);
        if (usuario == null || !usuario.getPerfil().equals("UTP")) {
            return ResponseEntity.status(403).body("Solo UTP puede autorizar material.");
        }

        Material material = materialRepository.findById(id).orElse(null);
        if (material == null) {
            return ResponseEntity.notFound().build();
        }

        material.setEstado(request.estado());
        material.setObservacion(request.observacion());
        return ResponseEntity.ok(materialRepository.save(material));
    }
}
