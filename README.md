# Baozi Store – API REST

Trabalho de Desenvolvimento Web Back-End: API REST de uma pequena loja de pão chinês (baozi),
com cadastro de **clientes**, **produtos** e **pedidos**.

**Tecnologias:** Java 17+, Spring Boot 3, Spring Data JPA, H2 (padrão) ou MySQL, Postman.

## Estrutura (MVC)

```
src/main/java/com/baozistore
├── BaoziStoreApplication.java
├── model/        Cliente, Produto, Pedido (entidades JPA)
├── repository/   ClienteRepository, ProdutoRepository, PedidoRepository
├── controller/   ClienteController, ProdutoController, PedidoController
└── dto/          PedidoRequest (JSON de entrada do pedido)
```

## Como rodar

**IntelliJ / Eclipse / VS Code:** abra a pasta como projeto Maven e rode `BaoziStoreApplication`.

**Terminal:**
```
mvn spring-boot:run
```

A API sobe em `http://localhost:8080`.

### Banco de dados
- **H2 (padrão):** não precisa instalar nada. Os dados ficam no arquivo `./data/baozidb`.
  Console: `http://localhost:8080/h2-console` (JDBC URL `jdbc:h2:file:./data/baozidb`, usuário `sa`, senha vazia).
- **MySQL:** ajuste usuário/senha em `src/main/resources/application-mysql.properties` e rode
  `mvn spring-boot:run -Dspring-boot.run.profiles=mysql`. O banco `baozi_store` é criado automaticamente.

## Endpoints

| Método | Rota | Descrição |
|---|---|---|
| POST | `/clientes` | Cria cliente |
| GET | `/clientes` | Lista clientes |
| GET | `/clientes/{id}` | Consulta cliente por ID |
| PUT | `/clientes/{id}` | Atualiza cliente (opcional) |
| DELETE | `/clientes/{id}` | Apaga cliente |
| POST | `/produtos` | Cria produto |
| GET | `/produtos` | Lista produtos |
| GET | `/produtos/{id}` | Consulta produto por ID |
| PUT | `/produtos/{id}` | Atualiza produto (opcional) |
| DELETE | `/produtos/{id}` | Apaga produto |
| POST | `/pedidos` | Registra pedido |
| GET | `/pedidos` | Lista pedidos |
| GET | `/pedidos/{id}` | Consulta pedido por ID |
| PUT | `/pedidos/{id}` | Atualiza pedido (opcional) |
| DELETE | `/pedidos/{id}` | Apaga pedido |

### Exemplos de JSON

Cliente:
```json
{ "nome": "Alan4384682", "clienteDesde": "2026-11-30" }
```

Produto:
```json
{ "nome": "Baozi de Carne de Porco", "preco": 8.50, "estoque": true }
```

Pedido (envia só os IDs; a resposta devolve o cliente e o produto completos):
```json
{ "clienteId": 1, "produtoId": 1, "quantidade": 6 }
```

Respostas: `201 Created` no POST, `200 OK` no GET/PUT, `204 No Content` no DELETE,
`404 Not Found` quando o ID não existe, `400` para pedido com cliente/produto inexistente e
`409 Conflict` ao tentar apagar cliente/produto que já tem pedido.

## Testes no Postman

Importe `postman/BaoziStore.postman_collection.json` e troque a variável da coleção
`clienteNome` pelo seu **Nome + RU**.

Ordem sugerida para os prints:
1. POST Cliente → POST Produto → POST Pedido
2. GET listar (clientes, produtos, pedidos)
3. GET por ID (clientes/1, produtos/1, pedidos/1)
4. Para o DELETE, crie um segundo pedido (POST Pedido de novo) e apague com `DELETE /pedidos/2`,
   depois mostre o `GET /pedidos` sem ele. Assim o pedido principal continua aparecendo.
