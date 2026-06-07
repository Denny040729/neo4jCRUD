/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.neo4jcrud.modelo;

public class RelacionRequest {
    private String personaOrigenId;
    private String personaOrigenNombre;
    private String personaDestinoId;
    private String personaDestinoNombre;
    private String tipoRelacion;

    public RelacionRequest() {
        this.tipoRelacion = "CONOCE";
    }

    public String getPersonaOrigenId() {
        return personaOrigenId;
    }

    public void setPersonaOrigenId(String personaOrigenId) {
        this.personaOrigenId = personaOrigenId;
    }

    public String getPersonaOrigenNombre() {
        return personaOrigenNombre;
    }

    public void setPersonaOrigenNombre(String personaOrigenNombre) {
        this.personaOrigenNombre = personaOrigenNombre;
    }

    public String getPersonaDestinoId() {
        return personaDestinoId;
    }

    public void setPersonaDestinoId(String personaDestinoId) {
        this.personaDestinoId = personaDestinoId;
    }

    public String getPersonaDestinoNombre() {
        return personaDestinoNombre;
    }

    public void setPersonaDestinoNombre(String personaDestinoNombre) {
        this.personaDestinoNombre = personaDestinoNombre;
    }

    public String getTipoRelacion() {
        return tipoRelacion;
    }

    public void setTipoRelacion(String tipoRelacion) {
        this.tipoRelacion = tipoRelacion;
    }
}