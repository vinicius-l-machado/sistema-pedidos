package br.com.vinicius.pedidos;

import java.util.Random;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class PedidoConsumer {

    private static final Logger log = LoggerFactory.getLogger(PedidoConsumer.class);

    private final PedidoPublisher publisher;
    private final StatusRepository statusRepository;
    private final Random random = new Random();

    public PedidoConsumer(PedidoPublisher publisher, StatusRepository statusRepository) {
        this.publisher = publisher;
        this.statusRepository = statusRepository;
    }

    @RabbitListener(queues = RabbitConfig.FILA_ENTRADA)
    public void receber(Pedido pedido) throws InterruptedException {
        log.info("Inicio do processamento do pedido {}", pedido.getId());
        statusRepository.salvar(pedido.getId(), Status.PROCESSANDO);
        try {
            processar();
            publisher.publicarSucesso(new StatusPedido(pedido.getId(), Status.SUCESSO, null));
            statusRepository.salvar(pedido.getId(), Status.SUCESSO);
            log.info("Fim do processamento do pedido {}: SUCESSO", pedido.getId());
        } catch (ExcecaoDeProcessamento e) {
            publisher.publicarFalha(new StatusPedido(pedido.getId(), Status.FALHA, e.getMessage()));
            statusRepository.salvar(pedido.getId(), Status.FALHA);
            log.error("Fim do processamento do pedido {}: FALHA - {}", pedido.getId(), e.getMessage());
            throw new AmqpRejectAndDontRequeueException(e.getMessage(), e);
        }
    }

    private void processar() throws InterruptedException, ExcecaoDeProcessamento {
        Thread.sleep(1000 + random.nextInt(2001));
        if (random.nextDouble() < 0.2) {
            throw new ExcecaoDeProcessamento("Falha simulada no processamento");
        }
    }
}