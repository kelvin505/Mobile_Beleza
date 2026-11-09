package com.senacdf.belezamobile.ui.Services;

public class Servico {
    private int id;
    private String nome;
    private String descricao;
    private String imagemAnexo;
    private boolean disponivel;

    public Servico(int id, String nome, String descricao, String imagemAnexo) {
        this(id, nome, descricao, imagemAnexo, true);
    }

    public Servico(int id, String nome, String descricao, String imagemAnexo, boolean disponivel) {
        this.id = id;
        this.nome = nome;
        this.descricao = descricao;
        this.imagemAnexo = imagemAnexo;
        this.disponivel = disponivel;
    }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public String getDescricao() { return descricao; }
    public String getImagemAnexo() { return imagemAnexo; }
    public boolean isDisponivel() { return disponivel; }

    @Override
    public String toString() {
        return nome;
    }
}
