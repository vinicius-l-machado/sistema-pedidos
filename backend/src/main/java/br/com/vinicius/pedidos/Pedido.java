package br.com.vinicius.pedidos;

import java.time.LocalDateTime;
import java.util.UUID;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

public class Pedido {

    @NotNull(message = "id é obrigatório")
    private UUID id;

    @NotBlank(message = "produto não pode ser vazio")
    private String produto;

    @Min(value = 1, message = "quantidade deve ser maior que zero")
    private int quantidade;

    @NotNull(message = "Data Criação é obrigatória")
    private LocalDateTime dataCriacao;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getProduto() {
        return produto;
    }

    public void setProduto(String produto) {
        this.produto = produto;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }

    public LocalDateTime getDataCriacao() {
        return dataCriacao;
    }

    public void setDataCriacao(LocalDateTime dataCriacao) {
        this.dataCriacao = dataCriacao;
    }

}
