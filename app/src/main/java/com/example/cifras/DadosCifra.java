package com.example.cifras;

public class DadosCifra {
    private String mensagem;
    private String chave;
    private String direcao;
    private String tipo;

    public DadosCifra() {
        this.mensagem = "";
        this.chave = "";
        this.direcao = "";
        this.tipo = "";
    }

    // Apenas mensagem (cifras simples)
    public DadosCifra(String mensagem) {
        this.mensagem = mensagem;
        this.chave = "";
        this.direcao = "";
        this.tipo = "";
    }

    // Mensagem + chave (chaveiros)
    public DadosCifra(String mensagem, String chave) {
        this.mensagem = mensagem;
        this.chave = chave;
        this.direcao = "";
        this.tipo = "";
    }

    // Mensagem + chave + direção (Vertical/Horizontal)
    public DadosCifra(String mensagem, String chave, String direcao) {
        this.mensagem = mensagem;
        this.chave = chave;
        this.direcao = direcao;
        this.tipo = "";
    }

    // Completo (usado pelo Model com tipo de algoritmo)
    public DadosCifra(String mensagem, String chave, String direcao, String tipo) {
        this.mensagem = mensagem;
        this.chave = chave;
        this.direcao = direcao;
        this.tipo = tipo;
    }

    public String getMensagem() { return mensagem; }
    public void setMensagem(String mensagem) { this.mensagem = mensagem; }

    public String getChave() { return chave; }
    public void setChave(String chave) { this.chave = chave; }

    public String getDirecao() { return direcao; }
    public void setDirecao(String direcao) { this.direcao = direcao; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
}

