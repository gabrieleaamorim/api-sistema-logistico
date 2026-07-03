# Tutorial Kafka com Spring Boot

Projeto com dois microserviços Spring Boot integrados via Kafka:

- `tutorial-rest-kafka`: recebe pedidos via REST e publica a mensagem no Kafka.
- `tutorial-microservico-kafka`: consome a mensagem, grava o pedido no MongoDB e publica uma resposta em outro tópico.

O repositório também inclui um `docker-compose.yaml` para subir a infraestrutura local de Kafka, Zookeeper e Kafka UI.

## Arquitetura

Fluxo principal:

1. O cliente envia um `POST` para o serviço REST.
2. O serviço REST publica a mensagem no tópico `SaveOrder`.
3. O microserviço consumidor lê a mensagem do Kafka.
4. O pedido é salvo na coleção `pedidos` do MongoDB.
5. Uma resposta é publicada no tópico `SaveOrderResponse`.

## Tecnologias

- Java 17
- Spring Boot 4.0.6
- Spring Web / WebMVC
- Spring Kafka
- Spring Data MongoDB
- Bean Validation
- Lombok
- Docker Compose

## Estrutura do repositório

- `tutorial-rest-kafka/`: API REST produtora de eventos Kafka.
- `tutorial-microservico-kafka/`: consumidor Kafka com persistência em MongoDB.
- `docker-compose.yaml`: Kafka, Zookeeper e Kafka UI.

## Pré-requisitos

- Java 17
- Maven 3.9+ ou o Maven Wrapper incluído no projeto
- Docker e Docker Compose
- Acesso ao MongoDB configurado no microserviço consumidor

## Subindo a infraestrutura

Na raiz do repositório, execute:

```bash
docker compose -f docker-compose.yaml up -d
```

Serviços expostos por padrão:

- Kafka: `localhost:9092`
- Zookeeper: `localhost:2181`
- Kafka UI: `http://localhost:8081`

## Executando os serviços

### 1. Microserviço consumidor

Entre na pasta do microserviço consumidor e execute:

```bash
cd tutorial-microservico-kafka
./mvnw spring-boot:run
```

No Windows, use:

```bash
cd tutorial-microservico-kafka
mvnw.cmd spring-boot:run
```

O serviço roda na porta `8080` por padrão, se não houver outra configuração externa.

### 2. Serviço REST produtor

Em outro terminal:

```bash
cd tutorial-rest-kafka
./mvnw spring-boot:run
```

No Windows, use:

```bash
cd tutorial-rest-kafka
mvnw.cmd spring-boot:run
```

Esse serviço está configurado para rodar na porta `8082`.

## Configuração Kafka

### Produtor

O serviço `tutorial-rest-kafka` publica em:

- tópico `SaveOrder`

Configuração principal:

- broker: `127.0.0.1:9092`

### Consumidor

O serviço `tutorial-microservico-kafka` consome de:

- tópico `SaveOrder`

E publica a resposta em:

- tópico `SaveOrderResponse`

## Configuração MongoDB

O microserviço consumidor persiste os pedidos no MongoDB na coleção `pedidos`.

A conexão atual está configurada no arquivo de propriedades do projeto consumidor. Se quiser usar outro banco, ajuste:

- `spring.mongodb.uri`
- `spring.mongodb.database`

## Exemplo de requisição

Endpoint do serviço REST:

```http
POST /api/save-order
```

Exemplo de payload:

```json
{
  "code": "PEDIDO-001",
  "nameItem": "Teclado Mecânico",
  "value": 399.90
}
```

Exemplo com `curl`:

```bash
curl -X POST http://localhost:8082/api/save-order \
  -H "Content-Type: application/json" \
  -d "{\"code\":\"PEDIDO-001\",\"nameItem\":\"Teclado Mecânico\",\"value\":399.90}"
```

Resposta esperada:

```text
Success
```

## Validações

O payload é validado com Bean Validation:

- `code` não pode ser vazio
- `nameItem` não pode ser vazio
- `value` deve ser maior que zero

## Observações

- O `docker-compose.yaml` não sobe MongoDB. O microserviço consumidor depende de uma instância MongoDB já disponível.
- Se você for publicar este projeto no GitHub, revise o arquivo de configuração do MongoDB antes de subir o repositório.

## Licença

Projeto de estudo e demonstração.