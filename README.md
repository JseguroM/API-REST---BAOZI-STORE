# Baozi Store
API REST acadêmica em Java 21, Spring Boot, Spring Data JPA e H2 persistente. Implementa os 12 endpoints obrigatórios, sem PUT (opcional no enunciado).

## Executar
Instale JDK 21 e Maven 3.9+, abra esta pasta no terminal e execute `mvn spring-boot:run`. A API estará em http://localhost:8080. Banco H2 criado automaticamente em `data/`.

## Testar e documentar
Importe `postman/BaoziStore.postman_collection.json` no Postman. Na aba Variables, substitua `nomeRU` por seu nome seguido do RU. Execute as requisições na ordem apresentada, individualmente, capturando a tela com método, URL, corpo (quando houver), status e resposta. Os IDs são armazenados automaticamente. DELETE de pedido deve vir antes de produto e cliente. Não use prints simulados. Se executar novamente, novos registros serão criados. O diagrama e o PDF-base estão em `docs/`. Publique o código no GitHub e acrescente o link real e os prints ao documento antes da entrega.

## Endpoints
Para `/clientes`, `/produtos` e `/pedidos`: POST (201), GET (200), GET /{id} (200), DELETE /{id} (204). ID inexistente: 404. Dados inválidos: 400. Exclusão de registros vinculados ou produto indisponível: 409.

Pedido recebe clienteId, produtoId e quantidade; a resposta representa cliente e produto como objetos relacionados via JPA. Estoque é booleano (disponibilidade), não quantidade física.
