package com.filalab.filalabapi.messaging;

import com.filalab.filalabapi.service.RequisicaoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class RequisicaoConsumidor {

    private static final Logger log = LoggerFactory.getLogger(RequisicaoConsumidor.class);

    private final RequisicaoService requisicaoService;
    private final long atrasoMs;

    public RequisicaoConsumidor(
            RequisicaoService requisicaoService,
            @Value("${app.consumer.delay-ms:300}") long atrasoMs) {
        this.requisicaoService = requisicaoService;
        this.atrasoMs = atrasoMs;
    }

    @RabbitListener(queues = "${app.rabbitmq.queue:fila.requisicoes}")
    public void consumir(String mensagem) {
        log.info("[RABBITMQ] Consumindo mensagem da fila -> payload={}", mensagem);
        try {
            if (atrasoMs > 0) {
                Thread.sleep(atrasoMs);
            }
            Long requisicaoId = Long.parseLong(mensagem.trim());
            requisicaoService.marcarComoProcessada(requisicaoId);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("[RABBITMQ] Consumo interrompido para payload={}", mensagem);
        } catch (NumberFormatException e) {
            log.error("[RABBITMQ] Payload invalido ignorado: {}", mensagem, e);
        }
    }
}