# Documentação dos endpoints — FinTrack API

## 1. Informações gerais

O FinTrack API disponibiliza 15 endpoints REST de negócio, distribuídos entre dois microserviços.

| Microserviço | URL base | Endpoints |
|---|---|---:|
| ms-transacoes | http://localhost:8081 | 6 |
| ms-metas | http://localhost:8082 | 9 |
| Total | | 15 |

Os exemplos apresentados nesta documentação podem ser utilizados tanto no modo de desenvolvimento do Quarkus quanto na execução containerizada.

As requisições e respostas utilizam o formato JSON, quando aplicável.
0
## 2. Autenticação

Todos os endpoints de negócio exigem um token JWT válido.

Após configurar e iniciar a aplicação conforme as instruções do README.md, gere um token na raiz do projeto:

```bash
TOKEN=$(docker compose --profile tools run --rm --no-deps -T token usuario-01)
```

Configure uma variável auxiliar para o cabeçalho de autorização:

```bash
AUTH="Authorization: Bearer $TOKEN"
```

As requisições autenticadas devem incluir esse cabeçalho.

Os tokens possuem validade de uma hora.

Para utilizar o Swagger UI, execute:

```bash
echo "$TOKEN"
```

Copie o token e informe-o na opção Authorize do Swagger UI, sem acrescentar manualmente o prefixo Bearer.

## 3. Microserviço de Transações

Porta: 8081.

Responsável pelo gerenciamento das categorias, receitas, despesas e consultas financeiras.

### 3.1. Cadastrar categoria

Método: POST

Endpoint: `/api/categorias`

Exemplo de corpo da requisição:

```json
{
  "nome": "Alimentação",
  "tipo": "DESPESA"
}
```

Exemplo de execução:

```bash
curl -i -X POST http://localhost:8081/api/categorias \
  -H "$AUTH" \
  -H "Content-Type: application/json" \
  -d '{"nome":"Alimentação","tipo":"DESPESA"}'
```

Regras de validação:

- O nome é obrigatório.
- O nome deve possuir no máximo 100 caracteres.
- O tipo é obrigatório.
- Os tipos disponíveis são RECEITA e DESPESA.

Resposta esperada em caso de sucesso: HTTP 201 Created.

### 3.2. Listar categorias

Método: GET

Endpoint: `/api/categorias`

```bash
curl -i http://localhost:8081/api/categorias \
  -H "$AUTH"
```

Retorna as categorias pertencentes ao usuário autenticado.

Resposta esperada: HTTP 200 OK.

Caso o usuário não possua categorias cadastradas, retorna uma lista vazia.

### 3.3. Registrar transação

Método: POST

Endpoint: `/api/transacoes`

Exemplo de corpo da requisição:

```json
{
  "descricao": "Compras no supermercado",
  "valor": 450.00,
  "tipo": "DESPESA",
  "categoriaId": 1
}
```

Exemplo de execução:

```bash
curl -i -X POST http://localhost:8081/api/transacoes \
  -H "$AUTH" \
  -H "Content-Type: application/json" \
  -d '{"descricao":"Compras no supermercado","valor":450.00,"tipo":"DESPESA","categoriaId":1}'
```

Regras de validação:

- A descrição é obrigatória.
- A descrição deve possuir no máximo 255 caracteres.
- O valor mínimo é 0,01.
- O valor deve possuir até 13 dígitos inteiros e duas casas decimais.
- O tipo da transação é obrigatório.
- O identificador da categoria deve ser positivo.
- A categoria deve existir e pertencer ao usuário autenticado.
- O tipo da transação deve corresponder ao tipo da categoria.

A data e a hora são atribuídas automaticamente pelo sistema.

Após a confirmação da transação no banco de dados, um evento é publicado no RabbitMQ.

Resposta esperada em caso de sucesso: HTTP 201 Created.

### 3.4. Consultar extrato

Método: GET

Endpoint: `/api/transacoes`

```bash
curl -i http://localhost:8081/api/transacoes \
  -H "$AUTH"
```

Retorna as transações pertencentes ao usuário autenticado, ordenadas da mais recente para a mais antiga.

Resposta esperada: HTTP 200 OK.

### 3.5. Consultar resumo financeiro

Método: GET

Endpoint: `/api/transacoes/resumo`

```bash
curl -i http://localhost:8081/api/transacoes/resumo \
  -H "$AUTH"
```

Retorna o total acumulado de receitas, despesas e saldo.

Exemplo de resposta após o carregamento dos dados de demonstração em uma instalação nova:

```json
{
  "totalReceitas": 3000.00,
  "totalDespesas": 1150.00,
  "saldo": 1850.00
}
```

O saldo é calculado pela diferença entre o total de receitas e o total de despesas.

Resposta esperada: HTTP 200 OK.

### 3.6. Consultar despesas mensais por categoria

Método: GET

Endpoint: `/api/transacoes/categoria/{id}/total`

```bash
curl -i http://localhost:8081/api/transacoes/categoria/1/total \
  -H "$AUTH"
```

Retorna a soma das despesas registradas no mês corrente para a categoria informada e o usuário autenticado.

Exemplo de resposta para a categoria Alimentação, considerando os dados de demonstração e o identificador correspondente:

```json
630.00
```

Resposta esperada: HTTP 200 OK.

Esse endpoint também é utilizado pelo REST Client do ms-metas para consultar os gastos mensais de uma categoria.

## 4. Microserviço de Metas

Porta: 8082.

Responsável pelo gerenciamento de metas, aportes, orçamentos e alertas financeiros.

### 4.1. Cadastrar meta

Método: POST

Endpoint: `/api/metas`

Exemplo de corpo da requisição:

```json
{
  "nome": "Comprar um notebook",
  "valorObjetivo": 5000.00,
  "prazo": "2027-06-30"
}
```

Exemplo de execução:

```bash
curl -i -X POST http://localhost:8082/api/metas \
  -H "$AUTH" \
  -H "Content-Type: application/json" \
  -d '{"nome":"Comprar um notebook","valorObjetivo":5000.00,"prazo":"2027-06-30"}'
```

Regras de validação:

- O nome é obrigatório.
- O nome deve possuir no máximo 100 caracteres.
- O valor objetivo mínimo é 0,01.
- O valor objetivo deve possuir até 13 dígitos inteiros e duas casas decimais.
- O prazo é opcional.
- Quando informado, o prazo deve corresponder à data atual ou a uma data futura.

A data apresentada no exemplo deve ser atualizada caso esteja no passado no momento da execução.

A meta é cadastrada inicialmente com valor acumulado igual a zero e status EM_ANDAMENTO.

Resposta esperada em caso de sucesso: HTTP 201 Created.

### 4.2. Listar metas

Método: GET

Endpoint: `/api/metas`

```bash
curl -i http://localhost:8082/api/metas \
  -H "$AUTH"
```

Retorna todas as metas pertencentes ao usuário autenticado.

Resposta esperada: HTTP 200 OK.

### 4.3. Consultar meta individual

Método: GET

Endpoint: `/api/metas/{id}`

```bash
curl -i http://localhost:8082/api/metas/1 \
  -H "$AUTH"
```

Retorna os dados da meta informada, desde que pertença ao usuário autenticado.

Exemplo de resposta para a meta de demonstração:

```json
{
  "id": 1,
  "nome": "Comprar um notebook",
  "valorObjetivo": 5000.00,
  "valorAtual": 1500.00,
  "prazo": "2027-06-30",
  "status": "EM_ANDAMENTO",
  "usuarioId": "usuario-01"
}
```

Resposta esperada: HTTP 200 OK.

Caso a meta não exista ou não pertença ao usuário autenticado, retorna HTTP 404 Not Found.

### 4.4. Consultar progresso da meta

Método: GET

Endpoint: `/api/metas/{id}/progresso`

```bash
curl -i http://localhost:8082/api/metas/1/progresso \
  -H "$AUTH"
```

Exemplo de resposta:

```json
{
  "metaId": 1,
  "nome": "Comprar um notebook",
  "valorObjetivo": 5000.00,
  "valorAtual": 1500.00,
  "valorRestante": 3500.00,
  "percentual": 30.00,
  "status": "EM_ANDAMENTO"
}
```

O percentual é calculado pela divisão do valor acumulado pelo valor objetivo, multiplicada por 100.

O valor restante corresponde à diferença entre o valor objetivo e o valor acumulado.

Resposta esperada: HTTP 200 OK.

### 4.5. Registrar aporte

Método: POST

Endpoint: `/api/metas/{id}/aportes`

Exemplo de corpo da requisição:

```json
{
  "valor": 500.00
}
```

Exemplo de execução:

```bash
curl -i -X POST http://localhost:8082/api/metas/1/aportes \
  -H "$AUTH" \
  -H "Content-Type: application/json" \
  -d '{"valor":500.00}'
```

Regras de validação:

- O valor mínimo é 0,01.
- O valor deve possuir até 13 dígitos inteiros e duas casas decimais.
- A meta deve existir e pertencer ao usuário autenticado.
- A meta não pode estar concluída.
- O aporte não pode fazer o valor acumulado ultrapassar o valor objetivo.

O aporte é registrado no histórico e o valor acumulado da meta é atualizado na mesma transação de banco de dados.

Quando o valor acumulado atinge o objetivo, o status da meta passa para CONCLUIDA.

Resposta esperada em caso de sucesso: HTTP 201 Created.

### 4.6. Consultar histórico de aportes

Método: GET

Endpoint: `/api/metas/{id}/aportes`

```bash
curl -i http://localhost:8082/api/metas/1/aportes \
  -H "$AUTH"
```

Retorna os aportes registrados na meta, ordenados do mais recente para o mais antigo.

A meta deve pertencer ao usuário autenticado.

Resposta esperada: HTTP 200 OK.

### 4.7. Cadastrar orçamento

Método: POST

Endpoint: `/api/orcamentos`

Exemplo de corpo da requisição:

```json
{
  "categoriaId": 1,
  "limiteMensal": 600.00
}
```

Exemplo de execução:

```bash
curl -i -X POST http://localhost:8082/api/orcamentos \
  -H "$AUTH" \
  -H "Content-Type: application/json" \
  -d '{"categoriaId":1,"limiteMensal":600.00}'
```

Regras de validação:

- O identificador da categoria é obrigatório e deve ser positivo.
- O limite mensal mínimo é 0,01.
- O limite deve possuir até 13 dígitos inteiros e duas casas decimais.
- A categoria deve existir.
- A categoria deve pertencer ao usuário autenticado.
- A categoria deve ser do tipo DESPESA.
- Não pode existir outro orçamento para a mesma combinação de usuário e categoria.

A validação da categoria é realizada por meio de uma chamada REST ao ms-transacoes.

Resposta esperada em caso de sucesso: HTTP 201 Created.

Caso o microserviço de transações esteja indisponível, a operação pode retornar HTTP 503 Service Unavailable.

### 4.8. Listar orçamentos

Método: GET

Endpoint: `/api/orcamentos`

```bash
curl -i http://localhost:8082/api/orcamentos \
  -H "$AUTH"
```

Retorna os orçamentos pertencentes ao usuário autenticado.

Resposta esperada: HTTP 200 OK.

### 4.9. Consultar situação do orçamento

Método: GET

Endpoint: `/api/orcamentos/{id}/situacao`

```bash
curl -i http://localhost:8082/api/orcamentos/1/situacao \
  -H "$AUTH"
```

O ms-metas consulta o total mensal de despesas da categoria por meio do REST Client.

Exemplo de resposta considerando o orçamento de Alimentação dos dados de demonstração:

```json
{
  "orcamentoId": 1,
  "categoriaId": 1,
  "limiteMensal": 600.00,
  "totalGasto": 630.00,
  "valorRestante": -30.00,
  "percentualUtilizado": 105.00,
  "situacao": "ULTRAPASSADO"
}
```

O valor restante pode ser negativo quando o limite mensal é ultrapassado.

As situações possíveis são:

| Percentual calculado | Situação |
|---|---|
| Inferior a 80% | NORMAL |
| De 80% até 100% | ATENCAO |
| Superior a 100% | ULTRAPASSADO |

Resposta esperada: HTTP 200 OK.

Caso o orçamento não exista ou não pertença ao usuário autenticado, retorna HTTP 404 Not Found.

Caso o serviço remoto esteja indisponível, pode retornar HTTP 503 Service Unavailable.

## 5. Resumo dos endpoints

| Microserviço | Método | Endpoint |
|---|---|---|
| Transações | POST | /api/categorias |
| Transações | GET | /api/categorias |
| Transações | POST | /api/transacoes |
| Transações | GET | /api/transacoes |
| Transações | GET | /api/transacoes/resumo |
| Transações | GET | /api/transacoes/categoria/{id}/total |
| Metas | POST | /api/metas |
| Metas | GET | /api/metas |
| Metas | GET | /api/metas/{id} |
| Metas | GET | /api/metas/{id}/progresso |
| Metas | POST | /api/metas/{id}/aportes |
| Metas | GET | /api/metas/{id}/aportes |
| Metas | POST | /api/orcamentos |
| Metas | GET | /api/orcamentos |
| Metas | GET | /api/orcamentos/{id}/situacao |

Total: 15 endpoints, sendo 10 operações GET e 5 operações POST.

## 6. Códigos de resposta HTTP

| Código | Significado |
|---|---|
| 200 | Requisição processada com sucesso |
| 201 | Registro criado com sucesso |
| 400 | Dados inválidos ou violação de regras de negócio, conforme a operação |
| 401 | Token ausente, inválido ou expirado |
| 403 | Usuário autenticado sem a permissão exigida |
| 404 | Recurso não encontrado ou não pertencente ao usuário |
| 503 | Operação remota indisponível |

Os códigos apresentados representam as principais respostas esperadas da API e de seus mecanismos de segurança.

A resposta específica depende da operação e da condição encontrada durante seu processamento.

## 7. Swagger UI e OpenAPI

A documentação interativa permite consultar e executar os endpoints diretamente pelo navegador.

| Recurso | Endereço |
|---|---|
| Swagger UI — Transações | http://localhost:8081/q/swagger-ui/ |
| Swagger UI — Metas | http://localhost:8082/q/swagger-ui/ |
| OpenAPI — Transações | http://localhost:8081/q/openapi |
| OpenAPI — Metas | http://localhost:8082/q/openapi |

O Swagger UI disponibiliza os endpoints, os parâmetros e os modelos de requisição e resposta gerados a partir do código da aplicação.

## 8. Health Checks

Os endpoints de monitoramento permitem verificar a disponibilidade dos microserviços.

Microserviço de transações:

```bash
curl http://localhost:8081/q/health
```

Microserviço de metas:

```bash
curl http://localhost:8082/q/health
```

Os serviços devem apresentar o status UP quando estiverem disponíveis e suas verificações de saúde forem bem-sucedidas.

Esses endpoints não fazem parte dos 15 endpoints de negócio.

## 9. Demonstração do isolamento de usuários

Gere dois tokens distintos:

```bash
TOKEN1=$(docker compose --profile tools run --rm --no-deps -T token usuario-01)

TOKEN2=$(docker compose --profile tools run --rm --no-deps -T token usuario-02)
```

Consulte as categorias do primeiro usuário:

```bash
curl http://localhost:8081/api/categorias \
  -H "Authorization: Bearer $TOKEN1"
```

Consulte as categorias do segundo usuário:

```bash
curl http://localhost:8081/api/categorias \
  -H "Authorization: Bearer $TOKEN2"
```

Caso os dados de demonstração tenham sido carregados exclusivamente para o primeiro usuário e o segundo não possua registros, a consulta do segundo usuário deverá retornar uma lista vazia.

O mesmo princípio de isolamento é aplicado às transações, metas, aportes e orçamentos.

## 10. Observações sobre os exemplos

Os identificadores numéricos apresentados nesta documentação são ilustrativos.

Os identificadores reais devem ser obtidos por meio das consultas aos endpoints de listagem.

As requisições POST apresentadas criam registros e podem alterar os resultados financeiros. Para consultar os resultados originais dos dados de demonstração, utilize inicialmente apenas as operações GET.

O script de demonstração pode ser executado conforme as instruções do README.md.

Os valores de despesas mensais dependem do mês em que as transações foram registradas.

A documentação interativa do Swagger UI complementa os exemplos apresentados neste documento.