package com.gtdigital.barberiahuesos;

public class Usuario {
    public String nombre;
    public String correo;
    public String rol;
    public String urlFoto;

    // Constructor vacío (Obligatorio para Firebase)
    public Usuario() {}

    // Constructor completo
    public Usuario(String nombre, String correo, String rol, String urlFoto) {
        this.nombre = nombre;
        this.correo = correo;
        this.rol = rol;
        this.urlFoto = urlFoto;
    }
}