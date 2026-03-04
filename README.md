# Projeto Petstore - Testes de API (Java)

Automação de testes para a API **Swagger Petstore** (https://petstore.swagger.io/v2), cobrindo fluxos de Pet, Store e User.

## Tecnologias

- Java 11+
- Maven
- JUnit 5
- RestAssured
- AssertJ

## Estrutura

- `src/test/java/br/com/petstore/qe/tests`: cenários de teste por endpoint/fluxo
- `src/test/java/br/com/petstore/qe/client`: client HTTP (RestAssured) para centralizar GET/POST
- `src/test/java/br/com/petstore/qe/config`: configuração base (Base URL, logging em falha)

## Swagger / OpenAPI

O arquivo `openapi.yaml` contém a especificação OpenAPI 3 da API Petstore (conversão de https://petstore.swagger.io/v2/swagger.json).

- Você pode visualizar/importar no Swagger Editor (online) colando o conteúdo do `openapi.yaml` em: `https://editor.swagger.io`
- Para visualizar localmente via Swagger UI, use: `swagger-ui/` (veja `swagger-ui/README.md`)

## Como executar

### Pré-requisitos

- JDK 11+
- Maven 3.9+
- Acesso à internet (API pública)

### Rodando local

```bash
mvn test
```

Se você **não tiver Maven instalado**, use o Maven Wrapper:

```bash
.\mvnw.cmd test
```

## Testes em Gherkin (Cucumber)

Os cenários ficam em `src/test/resources/features` e rodam via `CucumberTest`.

Relatórios gerados ao executar os testes:

- `target/cucumber-report.html`
- `target/cucumber-report.json`
- `target/clean-dark-report.html` (relatório HTML clean/dark)

## Postman (Collection + Environment)

Arquivos para rodar os mesmos endpoints pelo Postman:

- `postman/ProjetoPetstore.postman_collection.json`
- `postman/ProjetoPetstore.postman_environment.json`

Fluxo sugerido no Collection Runner:

1) **User > Login - GET /user/login** (opcional: salva token no Environment)
2) **Pet > Find Pets by Status** ou **Get Pet by ID**
3) **Store > Get Inventory** ou **Place Order**
4) Demais requests conforme necessidade

### Alterando a Base URL

Por padrão os testes usam `https://petstore.swagger.io/v2`. Para apontar para outro ambiente, defina:

- Variável de ambiente `BASE_URL`, ou
- System property `-DbaseUrl=...`

Exemplos:

```bash
set BASE_URL=https://petstore.swagger.io/v2
mvn test
```

```bash
mvn -DbaseUrl=https://petstore.swagger.io/v2 test
```

## Relatório de execução (bônus)

Após `mvn test`, o Maven gera relatórios brutos em:

- `target/surefire-reports/`

Para gerar um relatório HTML (Surefire Report):

```bash
mvn test surefire-report:report-only
```

Saída:

- `target/reports/surefire.html`

## Plano de testes e estratégia

### Estratégia

- **Smoke**: validação de disponibilidade (ex.: `GET /store/inventory` ou `GET /pet/findByStatus`).
- **Contrato mínimo**: status code + campos essenciais (Pet: id, name, photoUrls; Order: id, petId, status; User: username).
- **Fluxos**:
  - **Pet**: listar por status, buscar por ID, criar (POST /pet), atualizar, deletar.
  - **Store**: inventário, criar pedido, buscar/deletar pedido.
  - **User**: login (GET /user/login), logout, buscar por username, criar user.

### Cenários cobertos

- `GET /user/login?username=&password=`
  - 200 + corpo string (token/sessão)
- `GET /pet/findByStatus?status=available`
  - 200 + array de Pet
- `GET /pet/{petId}`
  - 200 para id existente; 404 para id inexistente
- `POST /pet`
  - 200 + pet criado com id
- `GET /store/inventory`
  - 200 + objeto (mapa status -> quantidade)
- `POST /store/order`
  - 200 + order com id
- `GET /store/order/{orderId}` e `DELETE /store/order/{orderId}`
- `GET /user/{username}`, `POST /user`

## Bugs encontrados

Não foram identificados bugs funcionais durante a implementação dos cenários acima (com base nos retornos esperados pela documentação/prints).

## Melhorias sugeridas

- Validar **schemas JSON** (ex.: JSON Schema) para reforçar contrato.
- Adicionar **retry/backoff** apenas para erros transitórios (5xx / timeouts) em CI.
- Separar suítes por perfis (smoke vs regressão) via tags do JUnit.
- Publicar artefatos do relatório HTML no pipeline (GitHub Actions/Artifacts).

