package com.example.osmfragmentsapp.model;

/**
 * Representa un marcador en el mapa con nombre, descripción y coordenadas.
 */
public class Marcador {
    private final String nombre;
    private final String descripcion;
    private final double lat;
    private final double lon;

    public Marcador(String nombre, String descripcion, double lat, double lon) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.lat = lat;
        this.lon = lon;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public double getLat() {
        return lat;
    }

    public double getLon() {
        return lon;
    }
}


