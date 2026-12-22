package br.com.vinicius.pedidos;

public class ExcecaoDeProcessamento extends Exception {

    public ExcecaoDeProcessamento(String mensagem) {
        super(mensagem);
    }
}