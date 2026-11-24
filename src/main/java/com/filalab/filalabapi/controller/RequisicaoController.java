package com.filalab.filalabapi.controller;

import com.filalab.filalabapi.dto.CriarRequisicaoDTO;
import com.filalab.filalabapi.dto.RequisicaoResponseDTO;
import com.filalab.filalabapi.service.RequisicaoService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/requisicoes")
public class RequisicaoController {

  private final RequisicaoService service;

  public RequisicaoController(RequisicaoService service) {
    this.service = service;
  }

  @PostMapping
  public ResponseEntity<List<RequisicaoResponseDTO>> criar(
      @RequestBody(required = false) CriarRequisicaoDTO dto,
      @RequestParam(name = "quantidade", defaultValue = "1") int quantidade) {
    String descricao = (dto != null) ? dto.getDescricao() : "Requisicao via API";
    int qtd = (dto != null && dto.getQuantidade() != null) ? dto.getQuantidade() : quantidade;
    List<RequisicaoResponseDTO> criadas = service.criarEEnfileirar(descricao, qtd);
    return ResponseEntity.status(HttpStatus.ACCEPTED).body(criadas);
  }

  @GetMapping
  public ResponseEntity<List<RequisicaoResponseDTO>> listar() {
    return ResponseEntity.ok(service.listarRecentes());
  }

  @GetMapping("/resumo")
  public ResponseEntity<?> resumo() {
    return ResponseEntity.ok(service.obterResumoComCache());
  }
}