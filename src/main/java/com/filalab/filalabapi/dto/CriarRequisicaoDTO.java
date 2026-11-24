package com.filalab.filalabapi.dto;

public class CriarRequisicaoDTO {

    private String descricao;
    private Integer quantidade;

    public CriarRequisicaoDTO() {
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public Integer getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(Integer quantidade) {
        this.quantidade = quantidade;
    }
}