package br.com.vinicius.pedidos;

import java.time.LocalDateTime;
import java.util.UUID;

public class StatusPedido {

    private UUID idPedido;
    private Status status;
    private LocalDateTime dataProcessamento;
    private String mensagemErro;

    public StatusPedido(UUID idPedido, Status status, String mensagemErro) {
        this.idPedido = idPedido;
        this.status = status;
        this.dataProcessamento = LocalDateTime.now();
        this.mensagemErro = mensagemErro;
    }

    public UUID getIdPedido() { return idPedido; }
    public Status getStatus() { return status; }
    public LocalDateTime getDataProcessamento() { return dataProcessamento; }
    public String getMensagemErro() { return mensagemErro; }
}