package com.filalab.filalabapi.config;

import org.springframework.amqp.core.Queue;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMqConfig {

    @Value("${app.rabbitmq.queue:fila.requisicoes}")
    private String nomeFila;

    @Bean
    public Queue filaRequisicoes() {
        return new Queue(nomeFila, true);
    }
}