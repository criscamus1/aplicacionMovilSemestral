package com.example.mpaz.model;

import jakarta.persistence.*;

// Tabla "materiales" en MySQL: guías y actividades que cargan el docente y UTP
@Entity
@Table(name = "materiales")
public class Material {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titulo;
    private String asignatura;   // "Matemáticas", "Lenguaje"...
    private String unidad;       // "Unidad 1", "Unidad 2" o "Unidad 3"
    private String tipo;         // "Guía" o "Actividad"

    @Column(length = 2000)
    private String contenido;    // explicación del material

    private String pregunta;     // solo si es actividad
    private String alternativas; // separadas por coma: "9,8,10"
    private String correcta;

    private String autor;
    private String estado;       // "En revisión", "Publicado", "Rechazado" o "Deshabilitado"
    private String observacion;  // la escribe UTP al revisar

    // Constructores, Getters y Setters
    public Material() {}

    public Material(String titulo, String asignatura, String unidad, String tipo, String contenido,
                    String pregunta, String alternativas, String correcta, String autor, String estado) {
        this.titulo = titulo;
        this.asignatura = asignatura;
        this.unidad = unidad;
        this.tipo = tipo;
        this.contenido = contenido;
        this.pregunta = pregunta;
        this.alternativas = alternativas;
        this.correcta = correcta;
        this.autor = autor;
        this.estado = estado;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getAsignatura() { return asignatura; }
    public void setAsignatura(String asignatura) { this.asignatura = asignatura; }
    public String getUnidad() { return unidad; }
    public void setUnidad(String unidad) { this.unidad = unidad; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public String getContenido() { return contenido; }
    public void setContenido(String contenido) { this.contenido = contenido; }
    public String getPregunta() { return pregunta; }
    public void setPregunta(String pregunta) { this.pregunta = pregunta; }
    public String getAlternativas() { return alternativas; }
    public void setAlternativas(String alternativas) { this.alternativas = alternativas; }
    public String getCorrecta() { return correcta; }
    public void setCorrecta(String correcta) { this.correcta = correcta; }
    public String getAutor() { return autor; }
    public void setAutor(String autor) { this.autor = autor; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public String getObservacion() { return observacion; }
    public void setObservacion(String observacion) { this.observacion = observacion; }
}
