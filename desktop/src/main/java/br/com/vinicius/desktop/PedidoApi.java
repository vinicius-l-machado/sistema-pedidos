package br.com.vinicius.desktop;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.UUID;

public class PedidoApi {

    private static final String URL_BASE = "http://localhost:8080/api/pedidos";

    private final ObjectMapper json = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    public void enviar(Pedido pedido) throws IOException {
        HttpURLConnection conexao = abrir(URL_BASE);
        conexao.setRequestMethod("POST");
        conexao.setRequestProperty("Content-Type", "application/json");
        conexao.setDoOutput(true);
        try (OutputStream corpo = conexao.getOutputStream()) {
            corpo.write(json.writeValueAsBytes(pedido));
        }
        if (conexao.getResponseCode() != 202) {
            throw new IOException(lerErro(conexao));
        }
    }

    public String consultarStatus(UUID id) throws IOException {
        HttpURLConnection conexao = abrir(URL_BASE + "/status/" + id);
        if (conexao.getResponseCode() != 200) {
            throw new IOException(lerErro(conexao));
        }
        try (InputStream corpo = conexao.getInputStream()) {
            return json.readTree(corpo).path("status").asText();
        }
    }

    private HttpURLConnection abrir(String endereco) throws IOException {
        HttpURLConnection conexao = (HttpURLConnection) new URL(endereco).openConnection();
        conexao.setConnectTimeout(3000);
        conexao.setReadTimeout(5000);
        return conexao;
    }

    private String lerErro(HttpURLConnection conexao) throws IOException {
        String padrao = "Servidor respondeu HTTP " + conexao.getResponseCode();
        try (InputStream corpo = conexao.getErrorStream()) {
            if (corpo == null) {
                return padrao;
            }
            JsonNode resposta = json.readTree(corpo);
            return resposta.path("erro").asText(padrao);
        }
    }
}