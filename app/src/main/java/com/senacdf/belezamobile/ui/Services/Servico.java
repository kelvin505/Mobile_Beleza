package com.senacdf.belezamobile.ui.Services;

public class Servico {
    private int id;
    private String nome;
    private String descricao;
    private String imagemAnexo;

    public Servico(int id, String nome, String descricao, String imagemAnexo) {
        this.id = id;
        this.nome = nome;
        this.descricao = descricao;
        this.imagemAnexo = imagemAnexo;
    }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public String getDescricao() { return descricao; }
    public String getImagemAnexo() { return imagemAnexo; }

    @Override
    public String toString() {
        return nome;
    }
}
