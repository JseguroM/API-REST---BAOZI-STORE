# Baozi Store
API REST acadêmica em Java 21, Spring Boot, Spring Data JPA e H2 persistente. Implementa os 12 endpoints obrigatórios, sem PUT (opcional no enunciado).

## Executar
Instale JDK 21 e Maven 3.9+, abra esta pasta no terminal e execute `mvn spring-boot:run`. A API estará em http://localhost:8080. Banco H2 criado automaticamente em `data/`.

## Testar e documentar
Importe `postman/BaoziStore.postman_collection.json` no Postman. A coleção contém os dados do estudo de caso e guarda automaticamente os IDs retornados pela API. Envie as requisições de `01` a `12` e capture cada resposta antes de passar à próxima. As três exclusões vêm depois das consultas, na ordem pedido, produto e cliente. Salve os arquivos em `docs/prints/`.

Consulte os resultados e o roteiro de capturas em [docs/VALIDACAO.md](docs/VALIDACAO.md). O diagrama de casos de uso e o relatório-base também estão em `docs/`.

## Endpoints
Para `/clientes`, `/produtos` e `/pedidos`: POST (201), GET (200), GET /{id} (200), DELETE /{id} (204). ID inexistente: 404. Dados inválidos: 400. Exclusão de registros vinculados ou produto indisponível: 409.

Pedido recebe clienteId, produtoId e quantidade; a resposta representa cliente e produto como objetos relacionados via JPA. Estoque é booleano (disponibilidade), não quantidade física.
