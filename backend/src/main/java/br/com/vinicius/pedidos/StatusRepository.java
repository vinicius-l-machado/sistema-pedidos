package br.com.vinicius.pedidos;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Repository;

@Repository
public class StatusRepository {

    private final Map<UUID, Status> statusPorPedido = new ConcurrentHashMap<>();

    public void salvar(UUID id, Status status) {
        statusPorPedido.put(id, status);
    }

    public Status buscar(UUID id) {
        return statusPorPedido.get(id);
    }

    public void remover(UUID id) {
        statusPorPedido.remove(id);
    }
    
}
