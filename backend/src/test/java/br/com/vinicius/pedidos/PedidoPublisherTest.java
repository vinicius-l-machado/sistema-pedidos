package br.com.vinicius.pedidos;

import static org.mockito.Mockito.verify;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

@ExtendWith(MockitoExtension.class)
class PedidoPublisherTest {

    @Mock
    private RabbitTemplate rabbitTemplate;

    @InjectMocks
    private PedidoPublisher publisher;

    @Test
    void devePublicarPedidoNaFilaDeEntrada() {
        Pedido pedido = new Pedido();
        pedido.setId(UUID.randomUUID());

        publisher.publicarPedido(pedido);

        verify(rabbitTemplate).convertAndSend("pedidos.entrada.vinicius-lopes", pedido);
    }
}