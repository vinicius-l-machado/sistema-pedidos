package br.com.vinicius.pedidos;

import java.util.Collections;
import java.util.Map;
import java.util.UUID;
import javax.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private static final Logger log = LoggerFactory.getLogger(PedidoController.class);

    private final PedidoPublisher publisher;
    private final StatusRepository statusRepository;

    public PedidoController(PedidoPublisher publisher, StatusRepository statusRepository) {
        this.publisher = publisher;
        this.statusRepository = statusRepository;
    }

    @PostMapping
    public ResponseEntity<Map<String, String>> criar(@Valid @RequestBody Pedido pedido) {
        statusRepository.salvar(pedido.getId(), Status.RECEBIDO);
        try {
            publisher.publicarPedido(pedido);
        } catch (AmqpException e) {
            statusRepository.remover(pedido.getId());
            log.error("Erro ao publicar o pedido {}", pedido.getId(), e);
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Collections.singletonMap("erro", "Fila indisponível, tente novamente"));
        }
        log.info("Pedido {} recebido", pedido.getId());
        return ResponseEntity.accepted()
                .body(Collections.singletonMap("id", pedido.getId().toString()));
    }

    @GetMapping("/status/{id}")
    public ResponseEntity<Map<String, String>> consultarStatus(@PathVariable UUID id) {
        Status status = statusRepository.buscar(id);
        if (status == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(Collections.singletonMap("status", status.name()));
    }
}