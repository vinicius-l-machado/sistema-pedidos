package br.com.vinicius.desktop;

import java.time.LocalDateTime;
import java.util.UUID;

public class Pedido {

    private final UUID id;
    private final String produto;
    private final int quantidade;
    private final LocalDateTime dataCriacao;

    public Pedido(String produto, int quantidade) {
        this.id = UUID.randomUUID();
        this.produto = produto;
        this.quantidade = quantidade;
        this.dataCriacao = LocalDateTime.now();
    }

    public UUID getId() { return id; }
    public String getProduto() { return produto; }
    public int getQuantidade() { return quantidade; }
    public LocalDateTime getDataCriacao() { return dataCriacao; }
}