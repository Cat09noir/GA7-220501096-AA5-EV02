package com.mascotaspino.modelo;

/** Representa las credenciales almacenadas para un usuario de Mascotas Pino. */
public class Usuario {
    private int id;
    private String usuario;
    private String claveHash;
    private String sal;

    public Usuario(String usuario, String claveHash, String sal) {
        this.usuario = usuario; this.claveHash = claveHash; this.sal = sal;
    }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getUsuario() { return usuario; }
    public String getClaveHash() { return claveHash; }
    public String getSal() { return sal; }
}
