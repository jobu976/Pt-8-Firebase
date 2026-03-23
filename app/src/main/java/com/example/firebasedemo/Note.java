package com.example.firebasedemo;

public class Note {
    private String id;
    private String titulo;
    private String contenido;
    private Boolean importante;

    // Default constructor required for calls to DataSnapshot.getValue(Note.class)
    public Note() { }

    public Note(String titulo, String contenido, Boolean importante) {
        this.titulo = titulo;
        this.contenido = contenido;
        this.importante = importante;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getContenido() {
        return contenido;
    }

    public void setContenido(String contenido) {
        this.contenido = contenido;
    }

    public Boolean getImportante() {
        return importante;
    }

    public void setImportante(Boolean importante) {
        this.importante = importante;
    }
}

