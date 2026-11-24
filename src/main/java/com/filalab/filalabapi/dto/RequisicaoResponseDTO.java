package com.filalab.filalabapi.dto;

import com.filalab.filalabapi.model.Requisicao;
import com.filalab.filalabapi.model.StatusRequisicao;
import java.time.Instant;

public class RequisicaoResponseDTO {

    private Long id;
    private String descricao;
    private StatusRequisicao status;
    private Instant criadoEm;
    private Instant processadoEm;

    public RequisicaoResponseDTO() {
    }

    public static RequisicaoResponseDTO fromEntity(Requisicao r) {
        RequisicaoResponseDTO dto = new RequisicaoResponseDTO();
        dto.setId(r.getId());
        dto.setDescricao(r.getDescricao());
        dto.setStatus(r.getStatus());
        dto.setCriadoEm(r.getCriadoEm());
        dto.setProcessadoEm(r.getProcessadoEm());
        return dto;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public StatusRequisicao getStatus() {
        return status;
    }

    public void setStatus(StatusRequisicao status) {
        this.status = status;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }

    public void setCriadoEm(Instant criadoEm) {
        this.criadoEm = criadoEm;
    }

    public Instant getProcessadoEm() {
        return processadoEm;
    }

    public void setProcessadoEm(Instant processadoEm) {
        this.processadoEm = processadoEm;
    }
}