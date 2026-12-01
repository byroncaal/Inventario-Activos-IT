package com.example.activo_it.data.model;

public class Usuario {

    public static final String ROL_ADMIN = "admin";
    public static final String ROL_USUARIO = "usuario";

    private final String uid;
    private String nombre;
    private final String email;
    private String rol;
    private boolean activo;

    public Usuario(String uid, String nombre, String email, String rol, boolean activo) {
        this.uid = uid;
        this.nombre = nombre == null ? "" : nombre;
        this.email = email == null ? "" : email;
        this.rol = rol == null ? ROL_USUARIO : rol;
        this.activo = activo;
    }

    public String getUid() { return uid; }
    public String getNombre() { return nombre; }
    public String getEmail() { return email; }
    public String getRol() { return rol; }
    public boolean isActivo() { return activo; }
    public boolean isAdmin() { return ROL_ADMIN.equals(rol); }

    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setRol(String rol) { this.rol = rol; }
    public void setActivo(boolean activo) { this.activo = activo; }
}