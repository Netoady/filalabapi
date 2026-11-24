package com.filalab.filalabapi.repository;

import com.filalab.filalabapi.model.Requisicao;
import com.filalab.filalabapi.model.StatusRequisicao;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RequisicaoRepository extends JpaRepository<Requisicao, Long> {

    List<Requisicao> findTop50ByOrderByIdDesc();

    long countByStatus(StatusRequisicao status);
}