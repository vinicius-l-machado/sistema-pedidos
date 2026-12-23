# Sistema de Pedidos

O usuário envia um pedido pela tela desktop. O backend recebe, coloca em uma fila do RabbitMQ e responde na hora. Um consumidor processa o pedido depois, e a tela consulta o status até aparecer SUCESSO ou FALHA.

![Tela do sistema](docs/tela-desktop.png)

## Tecnologias

Java 8, Spring Boot 2.7, RabbitMQ, Swing, Maven, JUnit 5 e Mockito.

## Como rodar

Precisa de Java 8, Maven e um RabbitMQ. Comandos em PowerShell, na raiz do projeto.

1. Configure a conexão com o RabbitMQ:

```powershell
$env:RABBIT_HOST='seu-host'
$env:RABBIT_USER='seu-usuario'
$env:RABBIT_VHOST='seu-vhost'
$env:RABBIT_PASSWORD='sua-senha'
```

2. Inicie o backend:

```powershell
mvn -f backend/pom.xml spring-boot:run
```

3. Em outro terminal, abra a tela:

```powershell
mvn -f desktop/pom.xml compile exec:java
```

Para rodar o teste unitário:

```powershell
mvn -f backend/pom.xml test
```

## Endpoints

- `POST /api/pedidos`: recebe o pedido. Retorna 202, ou 400 se for inválido.
- `GET /api/pedidos/status/{id}`: retorna o status. Retorna 404 se não existir.

## Decisões

- As credenciais ficam em variáveis de ambiente, para não irem ao Git.
- O status fica em memória, como o teste permite. Ele se perde ao reiniciar o backend.
- A tela usa SwingWorker para não travar enquanto espera o backend.
- As credenciais do RabbitMQ enviadas com o teste retornaram ACCESS_REFUSED, então validei em uma instância própria.

## Filas e DLQ

Cerca de 20% dos pedidos falham de propósito. Quando isso acontece, o consumidor rejeita a mensagem e o RabbitMQ a envia para a fila `pedidos.entrada.vinicius-lopes.dlq`.

Resultado de um teste com 12 pedidos (11 com sucesso e 1 com falha):

![Filas no painel do RabbitMQ](docs/filas-rabbitmq.png)
