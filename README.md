# Baozi Store - API REST

Trabalho de **Desenvolvimento Web Back-End** (Uninter). API REST simples para controlar clientes, produtos e pedidos de uma loja de pãozinho chinês.

**Tecnologias:** Java 17+, Spring Boot 3.3, Spring Data JPA, Bean Validation, H2 (padrão) ou MySQL, Postman.

## O que instalar

| Item | Obrigatório? | Observação |
|---|---|---|
| JDK 17 ou superior (21 recomendado) | Sim | Verifique com `java -version` e `javac -version` |
| Postman | Sim | Para os testes e prints |
| Maven | Não | O projeto traz o Maven Wrapper (`mvnw`), que baixa o Maven sozinho (precisa de internet na primeira vez) |
| MySQL 8 | Não | Só se quiser usar o perfil `mysql`. Por padrão usa H2, sem instalar nada |
| Git | Para publicar | Para enviar o código ao GitHub |

IDEs como IntelliJ IDEA ou VS Code (com Extension Pack for Java) também abrem o projeto direto: basta importar a pasta como projeto Maven e executar a classe `BaoziStoreApplication`.

## Como executar

```bash
# Linux / macOS
./mvnw spring-boot:run

# Windows (PowerShell ou CMD)
mvnw.cmd spring-boot:run
```

A API sobe em `http://localhost:8080`. Os dados do H2 ficam salvos na pasta `data/`. Console do banco: `http://localhost:8080/h2-console` (JDBC URL `jdbc:h2:file:./data/baozidb`, usuário `sa`, senha vazia).

### Usando MySQL (opcional)

1. Tenha o MySQL rodando em `localhost:3306` (o banco `baozi_store` é criado automaticamente).
2. Ajuste usuário/senha em `src/main/resources/application-mysql.properties` (a senha pode vir da variável de ambiente `MYSQL_PASSWORD`).
3. Execute: `./mvnw spring-boot:run -Dspring-boot.run.profiles=mysql`

## Estrutura do projeto

```
src/main/java/com/baozi/store
├── BaoziStoreApplication.java
├── model/        Cliente, Produto, Pedido (entidades JPA)
├── repository/   ClienteRepository, ProdutoRepository, PedidoRepository
├── controller/   ClienteController, ProdutoController, PedidoController
├── dto/          PedidoRequest (corpo JSON do pedido)
└── exception/    tratamento padronizado de erros
docs/             diagramas UML (.puml e .png)
postman/          coleção do Postman para importar
```

## Endpoints

Para cada recurso (`/clientes`, `/produtos`, `/pedidos`):

| Método | Rota | Descrição | Status de sucesso |
|---|---|---|---|
| POST | `/recurso` | Criar | 201 |
| GET | `/recurso` | Listar todos | 200 |
| GET | `/recurso/{id}` | Consultar por ID | 200 |
| PUT | `/recurso/{id}` | Atualizar (opcional) | 200 |
| DELETE | `/recurso/{id}` | Apagar (devolve o registro removido) | 200 |

### Exemplos de corpo JSON

```json
// POST /clientes
{ "nome": "Kaio1234567", "clienteDesde": "2026-11-27" }

// POST /produtos
{ "nome": "Baozi de Carne", "preco": 8.50, "estoque": true }

// POST /pedidos
{ "clienteId": 1, "produtoId": 1, "quantidade": 10 }
```

### Regras e erros

- Cliente: `nome` obrigatório; `clienteDesde` assume a data atual se omitido.
- Produto: `nome` obrigatório, `preco` maior que zero, `estoque` (true/false) obrigatório.
- Pedido: `clienteId`, `produtoId` e `quantidade` (mínimo 1) obrigatórios; cliente e produto precisam existir; o produto precisa estar com `estoque = true`.
- Erros retornam JSON: 400 (validação), 404 (não encontrado), 409 (apagar cliente/produto que ainda tem pedidos), 422 (produto sem estoque).

## Testes no Postman

1. Importe `postman/BaoziStore.postman_collection.json`.
2. Em **Variables** da coleção, troque `clienteNome` pelo seu nome seguido do RU (ex.: `Kaio1234567`) e, se quiser, `produtoNome`.
3. Execute as pastas na ordem 1 a 4 (os IDs começam em 1 com o banco vazio). Para reiniciar do zero, pare a API e apague a pasta `data/`.

## Diagramas

- `docs/diagrama-casos-de-uso.png` - Caso de Uso UML
- `docs/diagrama-entidade-relacionamento.png` - DER
- `docs/diagrama-arquitetura-mvc.png` - Camadas do projeto

Os arquivos `.puml` são o código-fonte dos diagramas (PlantUML).

## Publicar no GitHub

```bash
git init
git add .
git commit -m "API REST Baozi Store"
git branch -M main
git remote add origin https://github.com/SEU-USUARIO/baozi-store.git
git push -u origin main
```
