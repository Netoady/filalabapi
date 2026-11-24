package com.filalab.filalabapi.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class RequisicaoProdutor {

    private static final Logger log = LoggerFactory.getLogger(RequisicaoProdutor.class);

    private final RabbitTemplate rabbitTemplate;
    private final String nomeFila;

    public RequisicaoProdutor(
            RabbitTemplate rabbitTemplate,
            @Value("${app.rabbitmq.queue:fila.requisicoes}") String nomeFila) {
        this.rabbitTemplate = rabbitTemplate;
        this.nomeFila = nomeFila;
    }

    public void enviarRequisicao(Long requisicaoId) {
        rabbitTemplate.convertAndSend(nomeFila, String.valueOf(requisicaoId));
        log.info("[RABBITMQ] Mensagem enviada para a fila '{}' -> requisicaoId={}", nomeFila, requisicaoId);
    }
}