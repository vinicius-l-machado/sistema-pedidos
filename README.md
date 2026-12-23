# sistema-pedidos
Sistema de pedido em java 8 com Spring Boot RabbitMQ

## Filas e DLQ

Cerca de 20% dos pedidos falham de propósito. Quando isso acontece, o consumidor rejeita a mensagem e o RabbitMQ a envia para a fila `pedidos.entrada.vinicius-lopes.dlq`.

Resultado de um teste com 12 pedidos (11 com sucesso e 1 com falha):

![Filas no painel do RabbitMQ](docs/filas-rabbitmq.png)
