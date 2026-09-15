package com.senacdf.belezamobile.Admin;

public class User {
    private int id;
    private String nome;
    private String email;
    private String telefone;
    private int nivel;

    public User(int id, String nome, String email, String telefone, int nivel) {
        this.id = id;
        this.nome = nome;
        this.email = email;
        this.telefone = telefone;
        this.nivel = nivel;
    }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public String getEmail() { return email; }
    public String getTelefone() { return telefone; }
    public int getNivel() { return nivel; }
}