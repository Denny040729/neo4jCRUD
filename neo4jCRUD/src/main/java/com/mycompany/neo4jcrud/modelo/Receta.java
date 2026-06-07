package com.mycompany.neo4jcrud.modelo;

import java.util.ArrayList;
import java.util.List;

public class Receta {
    private String id;
    private String nombre_plato;
    private int tiempo_preparacion;
    private int porciones;
    private String dificultad;
    private String tipoComida;
    private String region;
    private List<Ingrediente> ingredientes;
    private List<String> instrucciones;

    public Receta() {
        this.id = "";
        this.nombre_plato = "";
        this.tiempo_preparacion = 0;
        this.porciones = 0;
        this.dificultad = "";
        this.tipoComida = "";
        this.region = "";
        this.ingredientes = new ArrayList<>();
        this.instrucciones = new ArrayList<>();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNombre_plato() {
        return nombre_plato;
    }

    public void setNombre_plato(String nombre_plato) {
        this.nombre_plato = nombre_plato;
    }

    public int getTiempo_preparacion() {
        return tiempo_preparacion;
    }

    public void setTiempo_preparacion(int tiempo_preparacion) {
        this.tiempo_preparacion = tiempo_preparacion;
    }

    public int getPorciones() {
        return porciones;
    }

    public void setPorciones(int porciones) {
        this.porciones = porciones;
    }

    public String getDificultad() {
        return dificultad;
    }

    public void setDificultad(String dificultad) {
        this.dificultad = dificultad;
    }

    public String getTipoComida() {
        return tipoComida;
    }

    public void setTipoComida(String tipoComida) {
        this.tipoComida = tipoComida;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public List<Ingrediente> getIngredientes() {
        return ingredientes;
    }

    public void setIngredientes(List<Ingrediente> ingredientes) {
        this.ingredientes = ingredientes;
    }

    public List<String> getInstrucciones() {
        return instrucciones;
    }

    public void setInstrucciones(List<String> instrucciones) {
        this.instrucciones = instrucciones;
    }
}
