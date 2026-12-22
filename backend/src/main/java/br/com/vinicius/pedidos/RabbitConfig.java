package br.com.vinicius.pedidos;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String FILA_ENTRADA = "pedidos.entrada.vinicius-lopes";
    public static final String FILA_DLQ = "pedidos.entrada.vinicius-lopes.dlq";
    public static final String FILA_SUCESSO = "pedidos.status.sucesso.vinicius-lopes";
    public static final String FILA_FALHA = "pedidos.status.falha.vinicius-lopes";

    @Bean
    public Queue filaEntrada() {
        return QueueBuilder.durable(FILA_ENTRADA)
                .deadLetterExchange("")
                .deadLetterRoutingKey(FILA_DLQ)
                .build();
    }

    @Bean
    public Queue filaDlq() {
        return QueueBuilder.durable(FILA_DLQ).build();
    }

    @Bean
    public Queue filaSucesso() {
        return QueueBuilder.durable(FILA_SUCESSO).build();
    }

    @Bean
    public Queue filaFalha() {
        return QueueBuilder.durable(FILA_FALHA).build();
    }

    @Bean
    public Jackson2JsonMessageConverter conversorJson(ObjectMapper objectMapper) {
        return new Jackson2JsonMessageConverter(objectMapper);
    }
}