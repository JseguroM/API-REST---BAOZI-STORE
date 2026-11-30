# Validação da API Baozi Store

**Data** 30/11/2026 · **Instituição** UNINTER · **Curso** CST Análise e Desenvolvimento de Sistemas

**Aluno** João Matheus Seguro · **RU** 5178744

## Ambiente e compilação

| Item | Resultado observado |
| --- | --- |
| Java e Maven | Microsoft OpenJDK 21.0.13.1 e Apache Maven 3.9.11, configurados para esta execução em `%LOCALAPPDATA%\BaoziStore-tools`. |
| Compilação | `mvn -B -ntp clean verify` retornou `BUILD SUCCESS`, compilou 10 arquivos Java e gerou `target/baozi-store-1.0.0.jar`. O projeto não contém testes Maven. Os testes de integração deste relatório foram executados por HTTP. |
| API | Spring Boot 3.5.0 iniciou com sucesso. A instância para as capturas está em `http://localhost:8080`. A auditoria HTTP usou a porta `18080` e um H2 em arquivo dedicado. |
| Banco | O H2 2.3.232 abriu a conexão via HikariCP e criou `data/baozi.mv.db` na instância para as capturas. A auditoria confirmou as chaves estrangeiras, a persistência após reiniciar e as exclusões por consulta SQL ao arquivo de teste. |
| Coleção | Newman 6.2.1 executou 12 requisições e 24 verificações com zero falhas. Os POSTs forneceram os IDs reutilizados nas consultas e exclusões. |
| Capturas | 0 de 12. O Postman Desktop 12.38.6 foi instalado. A sessão não ofereceu acesso à interface gráfica pelo recurso Computer Use. |

## Resultados HTTP

As rotas `/clientes`, `/produtos` e `/pedidos` foram confirmadas nos respectivos controllers. As rotas individuais acrescentam `/{id}`. A tabela usa os IDs efetivamente retornados no ensaio HTTP com o banco dedicado. Uma nova execução pode retornar outros IDs.

| Nº | Requisição efetiva | HTTP | Resposta observada | Captura a salvar em `docs/prints/` |
| --- | --- | --- | --- | --- |
| 01 | `POST /clientes` | `201` | Objeto com `id` 1, `nome` João Matheus Seguro5178744 e `clienteDesde` 2026-11-30. | `01-post-cliente.png` |
| 02 | `POST /produtos` | `201` | Objeto com `id` 1, `nome` Baozi tradicional, `preco` 8,50 e `estoque` true. | `02-post-produto.png` |
| 03 | `POST /pedidos` | `201` | Objeto com `id` 1, `quantidade` 3, `cliente` e `produto` aninhados com seus dados e IDs. | `03-post-pedido.png` |
| 04 | `GET /clientes` | `200` | Array com o cliente cadastrado. | `04-get-clientes.png` |
| 05 | `GET /produtos` | `200` | Array com o produto cadastrado. | `05-get-produtos.png` |
| 06 | `GET /pedidos` | `200` | Array com o pedido e seus objetos relacionados. | `06-get-pedidos.png` |
| 07 | `GET /clientes/1` | `200` | Objeto do cliente cadastrado. | `07-get-cliente-id.png` |
| 08 | `GET /produtos/1` | `200` | Objeto do produto cadastrado. | `08-get-produto-id.png` |
| 09 | `GET /pedidos/1` | `200` | Objeto do pedido, com cliente, produto e quantidade. | `09-get-pedido-id.png` |
| 10 | `DELETE /pedidos/1` | `204` | Corpo vazio. Pedido removido. | `10-delete-pedido.png` |
| 11 | `DELETE /produtos/1` | `204` | Corpo vazio. Produto removido após o pedido. | `11-delete-produto.png` |
| 12 | `DELETE /clientes/1` | `204` | Corpo vazio. Cliente removido após o pedido. | `12-delete-cliente.png` |

### Persistência e casos de erro

- A consulta SQL ao H2 com a API desligada mostrou `CLIENTE_ID = 1`, `PRODUTO_ID = 1` e `QUANTIDADE = 3` na tabela `PEDIDOS`. Após reiniciar com o mesmo arquivo, os três GETs por ID devolveram os mesmos dados.
- GET e DELETE usando o ID inexistente `99999` retornaram `404` nos três recursos. Os erros vieram em JSON com status e caminho da requisição.
- Com o pedido ativo, excluir o cliente ou o produto retornou `409`. Os três registros continuaram consultáveis.
- Criar cliente com nome em branco, produto com preço zero ou pedido com quantidade zero retornou `400`.
- Criar pedido com cliente ou produto inexistente retornou `404`. Criar pedido com um produto com `estoque: false` retornou `409`.
- Após as exclusões, os três GETs por ID retornaram `404` e as três listagens retornaram `[]`. Ao encerrar normalmente a JVM, a leitura SQL do mesmo arquivo confirmou zero linhas nas três tabelas.

O log da execução HTTP e do Newman está em `%LOCALAPPDATA%\BaoziStore-tools\resultado-auditoria.log` nesta máquina.

## Problemas encontrados e correções

- Java e Maven estavam ausentes do PATH. Foram baixados e executados a partir de uma pasta local, com `JAVA_HOME` configurado para o build. O Maven resolveu as dependências declaradas no POM.
- A coleção trazia um marcador em `nomeRU`. Ele foi preenchido com `João Matheus Seguro5178744`. A coleção também passou a validar o conteúdo JSON, a presença dos registros nas listagens e o corpo vazio dos DELETEs. A sequência foi verificada no Newman.
- Um teste preliminar comparava a representação textual do preço. A verificação passou a comparar o valor decimal de R$ 8,50, que pode aparecer como `8.5` ou `8.50` em JSON.
- Um encerramento forçado imediato em um ensaio preliminar deixou exclusões recentes sem gravação em disco. O teste de persistência foi repetido com Ctrl+C e o desligamento do HikariCP foi confirmado nos logs. O resultado de persistência deste relatório cobre o encerramento normal.
- Os testes dos endpoints obrigatórios passaram com o código Java e a configuração do projeto existentes.

## Executar e capturar no Postman

Se a API já estiver disponível, confirme com `curl.exe -i http://localhost:8080/clientes`. Caso precise reiniciar, abra o PowerShell na raiz do projeto. Com JDK 21 e Maven 3.9 disponíveis no PATH, execute `mvn -B -ntp clean verify` e depois `mvn spring-boot:run`. Nesta máquina também é possível usar as ferramentas configuradas durante a validação.

```powershell
$tools = Join-Path $env:LOCALAPPDATA 'BaoziStore-tools'
$env:JAVA_HOME = (Get-ChildItem $tools -Directory -Filter 'jdk-21*' | Select-Object -First 1).FullName
& "$tools/apache-maven-3.9.11/bin/mvn.cmd" -B -ntp clean verify
& "$env:JAVA_HOME/bin/java.exe" -jar target/baozi-store-1.0.0.jar --server.address=localhost
```

1. Abra o Postman Desktop e use **Import** em um workspace para selecionar `postman/BaoziStore.postman_collection.json`.
2. Abra cada requisição de **01** a **12**, clique em **Send** e capture a janela após a resposta. Os IDs são guardados a partir dos POSTs. Faça as capturas de todas as consultas antes de enviar o DELETE 10.
3. Deixe visíveis o método, o campo de URL e o código HTTP. Nos POSTs, mostre também o **Body** enviado. Nas respostas `201` e `200`, mostre o **Body** em JSON. Nas respostas `204`, deixe visível o painel de resposta vazio.
4. Para mostrar a URL resolvida na imagem, use `http://localhost:8080` no campo de URL e substitua os marcadores de ID pelos valores retornados nos POSTs, sem salvar essas edições na coleção. Salve as imagens em `docs/prints/` com os nomes da tabela.

O cliente leve do Postman permite enviar requisições individuais sem login. Nesse modo, use as rotas da tabela e copie os corpos dos POSTs da coleção. Preencha `{{nomeRU}}` com `João Matheus Seguro5178744` e use os IDs retornados pelos POSTs dessa execução. [Documentação do Postman Desktop](https://learning.postman.com/docs/getting-started/basics/using-api-client)

## Arquivos e pendências acadêmicas

- Atualizados `README.md` e `postman/BaoziStore.postman_collection.json`. Criado `docs/VALIDACAO.md` e preparada a pasta `docs/prints/`.
- Faltam registrar e inserir as 12 capturas reais no relatório acadêmico.
- O [relatório-base](Relatorio-base.pdf) ainda tem marcadores para aluno, RU, nome do cliente e link. Na versão de entrega, preencher João Matheus Seguro, RU `5178744`, cliente `João Matheus Seguro5178744` e o endereço informado. [Repositório Baozi Store](https://github.com/JseguroM/API-REST---BAOZI-STORE)
