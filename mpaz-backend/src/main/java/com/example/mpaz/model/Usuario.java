package com.example.mpaz.model;

import jakarta.persistence.*;

// Tabla "usuarios" en MySQL
@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;

    @Column(unique = true)
    private String correo;

    private String clave;    // se guarda encriptada (BCrypt)
    private String perfil;   // "Estudiante", "Docente" o "UTP"

    // Constructores, Getters y Setters
    public Usuario() {}

    public Usuario(String nombre, String correo, String clave, String perfil) {
        this.nombre = nombre;
        this.correo = correo;
        this.clave = clave;
        this.perfil = perfil;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    public String getClave() { return clave; }
    public void setClave(String clave) { this.clave = clave; }
    public String getPerfil() { return perfil; }
    public void setPerfil(String perfil) { this.perfil = perfil; }
}
