package com.filalab.filalabapi.service;

import com.filalab.filalabapi.dto.RequisicaoResponseDTO;
import com.filalab.filalabapi.messaging.RequisicaoProdutor;
import com.filalab.filalabapi.model.Requisicao;
import com.filalab.filalabapi.model.StatusRequisicao;
import com.filalab.filalabapi.repository.RequisicaoRepository;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RequisicaoService {

    private static final Logger log = LoggerFactory.getLogger(RequisicaoService.class);
    private static final String CHAVE_RESUMO = "filalab:resumo";

    private final RequisicaoRepository repository;
    private final RequisicaoProdutor produtor;
    private final StringRedisTemplate redisTemplate;
    private final long cacheTtlSeconds;

    public RequisicaoService(
            RequisicaoRepository repository,
            @Lazy RequisicaoProdutor produtor,
            StringRedisTemplate redisTemplate,
            @Value("${app.cache.ttl-seconds:15}") long cacheTtlSeconds) {
        this.repository = repository;
        this.produtor = produtor;
        this.redisTemplate = redisTemplate;
        this.cacheTtlSeconds = cacheTtlSeconds;
    }

    @Transactional
    public List<RequisicaoResponseDTO> criarEEnfileirar(String descricaoBase, int quantidade) {
        String base = (descricaoBase == null || descricaoBase.isBlank())
                ? "Requisicao de teste"
                : descricaoBase.trim();

        int qtd = Math.max(1, Math.min(quantidade, 500));
        List<RequisicaoResponseDTO> criadas = new ArrayList<>();

        for (int i = 1; i <= qtd; i++) {
            String desc = (qtd == 1) ? base : base + " #" + i;
            Requisicao salva = repository.save(
                    new Requisicao(desc, StatusRequisicao.PENDENTE, Instant.now())
            );
            produtor.enviarRequisicao(salva.getId());
            criadas.add(RequisicaoResponseDTO.fromEntity(salva));
        }

        invalidarCacheResumo();
        return criadas;
    }

    @Transactional
    public void marcarComoProcessada(Long id) {
        repository.findById(id).ifPresentOrElse(req -> {
            if (req.getStatus() == StatusRequisicao.PROCESSADO) {
                log.info("[IDEMPOTENCIA] Requisicao id={} ja estava PROCESSADA, ignorando.", id);
                return;
            }
            req.setStatus(StatusRequisicao.PROCESSADO);
            req.setProcessadoEm(Instant.now());
            repository.save(req);
            invalidarCacheResumo();
            log.info("[BANCO] Requisicao id={} atualizada para PROCESSADO.", id);
        }, () -> log.warn("[BANCO] Requisicao id={} nao encontrada para processar.", id));
    }

    @Transactional(readOnly = true)
    public List<RequisicaoResponseDTO> listarRecentes() {
        return repository.findTop50ByOrderByIdDesc()
                .stream()
                .map(RequisicaoResponseDTO::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Object> obterResumoComCache() {
        try {
            String cached = redisTemplate.opsForValue().get(CHAVE_RESUMO);
            if (cached != null) {
                log.info("[REDIS] CACHE HIT na chave '{}'", CHAVE_RESUMO);
                String[] partes = cached.split("\\|");
                Map<String, Object> resposta = new LinkedHashMap<>();
                resposta.put("origem", "REDIS_CACHE");
                resposta.put("total", Long.parseLong(partes[0]));
                resposta.put("pendentes", Long.parseLong(partes[1]));
                resposta.put("processados", Long.parseLong(partes[2]));
                return resposta;
            }
            log.info("[REDIS] CACHE MISS na chave '{}' -> consultando PostgreSQL", CHAVE_RESUMO);
        } catch (Exception e) {
            log.warn("[REDIS] Indisponivel ao ler resumo, fazendo fallback para PostgreSQL: {}", e.getMessage());
        }

        long total = repository.count();
        long pendentes = repository.countByStatus(StatusRequisicao.PENDENTE);
        long processados = repository.countByStatus(StatusRequisicao.PROCESSADO);

        try {
            String valorCache = total + "|" + pendentes + "|" + processados;
            redisTemplate.opsForValue().set(CHAVE_RESUMO, valorCache, Duration.ofSeconds(cacheTtlSeconds));
            log.info("[REDIS] Resumo salvo no cache por {}s", cacheTtlSeconds);
        } catch (Exception e) {
            log.warn("[REDIS] Nao foi possivel salvar cache: {}", e.getMessage());
        }

        Map<String, Object> resposta = new LinkedHashMap<>();
        resposta.put("origem", "POSTGRESQL");
        resposta.put("total", total);
        resposta.put("pendentes", pendentes);
        resposta.put("processados", processados);
        return resposta;
    }

    private void invalidarCacheResumo() {
        try {
            redisTemplate.delete(CHAVE_RESUMO);
        } catch (Exception e) {
            log.warn("[REDIS] Falha ao invalidar cache '{}': {}", CHAVE_RESUMO, e.getMessage());
        }
    }
}