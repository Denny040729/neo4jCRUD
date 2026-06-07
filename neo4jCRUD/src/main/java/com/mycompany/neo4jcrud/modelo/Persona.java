package com.mycompany.neo4jcrud.modelo;

import java.time.LocalDate;
import java.util.UUID;

public class Persona {
    private String id;
    private String nombres;
    private String apellidos;
    private LocalDate fechaNac;
    private int experiencia;

    public Persona() {
        this.id = null;
        this.nombres = "";
        this.apellidos = "";
        this.fechaNac = null;
        this.experiencia = 0;
    }

    // Constructor para NUEVA persona (genera ID automático)
    public Persona(String nombres, String apellidos, LocalDate fechaNac, int experiencia) {
        this.id = UUID.randomUUID().toString();
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.fechaNac = fechaNac;
        this.experiencia = experiencia;
    }

    // Constructor para recuperar desde BD (ID ya existe)
    public Persona(String id, String nombres, String apellidos, LocalDate fechaNac, int experiencia) {
        this.id = id;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.fechaNac = fechaNac;
        this.experiencia = experiencia;
    }

    // Getters y Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNombres() { return nombres; }
    public void setNombres(String nombres) { this.nombres = nombres; }

    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }

    public LocalDate getFechaNac() { return fechaNac; }
    public void setFechaNac(LocalDate fechaNac) { this.fechaNac = fechaNac; }

    public int getExperiencia() { return experiencia; }
    public void setExperiencia(int experiencia) { this.experiencia = experiencia; }
}