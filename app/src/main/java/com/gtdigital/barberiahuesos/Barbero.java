package com.gtdigital.barberiahuesos;

public class Barbero {
    public String nombre;
    public String urlFoto;
    public String especialidad; // Por si lo agregaste en la base de datos

    // Constructor vacío obligatorio para Firebase
    public Barbero() {}

    // Constructor para usarlo en el código
    public Barbero(String nombre, String urlFoto, String especialidad) {
        this.nombre = nombre;
        this.urlFoto = urlFoto;
        this.especialidad = especialidad;
    }
}