package com.mycompany.neo4jcrud.modelo;

public class PersonaRequest {
    private String id;
    private String nombres;
    private String apellidos;
    private String fechaNac;   // formato yyyy-MM-dd
    private String experiencia;

    public PersonaRequest() {}

    public PersonaRequest(String id, String nombres, String apellidos, String fechaNac, String experiencia) {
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

    public String getFechaNac() { return fechaNac; }
    public void setFechaNac(String fechaNac) { this.fechaNac = fechaNac; }

    public String getExperiencia() { return experiencia; }
    public void setExperiencia(String experiencia) { this.experiencia = experiencia; }
}