package br.com.vinicius.pedidos;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
public class PedidoPublisher {

    private final RabbitTemplate rabbitTemplate;

    public PedidoPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publicarPedido(Pedido pedido) {
        rabbitTemplate.convertAndSend(RabbitConfig.FILA_ENTRADA, pedido);
    }

    public void publicarSucesso(StatusPedido status) {
        rabbitTemplate.convertAndSend(RabbitConfig.FILA_SUCESSO, status);
    }

    public void publicarFalha(StatusPedido status) {
        rabbitTemplate.convertAndSend(RabbitConfig.FILA_FALHA, status);
    }
}