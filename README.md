# FinTrack API

API REST para gerenciamento de finanças pessoais, desenvolvida em Java com Quarkus e arquitetura de microserviços.

## 1. Sobre o projeto

O FinTrack API é um projeto acadêmico desenvolvido com o objetivo de aplicar conceitos de sistemas distribuídos, arquitetura de microserviços, persistência de dados, comunicação síncrona e assíncrona, segurança e tolerância a falhas.

A aplicação permite organizar receitas e despesas, acompanhar orçamentos mensais e gerenciar metas financeiras.

O projeto permite a execução individual dos microserviços pelo modo de desenvolvimento do Quarkus e, como alternativa, disponibiliza a containerização completa da aplicação utilizando Docker Compose.

## 2. Funcionalidades

- Cadastro e consulta de categorias financeiras.
- Registro de receitas e despesas.
- Consulta do extrato de transações em ordem cronológica decrescente.
- Resumo financeiro com receitas, despesas e saldo acumulado.
- Consulta de despesas mensais por categoria.
- Cadastro e acompanhamento de metas financeiras.
- Registro e consulta do histórico de aportes.
- Cálculo do percentual de conclusão das metas.
- Cadastro e acompanhamento de orçamentos mensais.
- Alertas automáticos de utilização dos orçamentos.
- Autenticação por JWT e isolamento dos dados por usuário.

## 3. Arquitetura

O sistema é composto por dois microserviços independentes, cada um com seu próprio banco de dados PostgreSQL.

| Microserviço | Porta | Responsabilidade |
|---|---|---|
| ms-transacoes | 8081 | Categorias, receitas, despesas e resumo financeiro |
| ms-metas | 8082 | Metas, aportes, orçamentos e alertas financeiros |

A comunicação síncrona ocorre por meio do MicroProfile REST Client, enquanto a comunicação assíncrona utiliza eventos publicados no RabbitMQ.

O ms-metas consulta o ms-transacoes para validar categorias e obter os gastos mensais necessários ao acompanhamento dos orçamentos.

As operações remotas utilizam mecanismos de tolerância a falhas, incluindo Timeout, Fallback e Circuit Breaker.

Cada microserviço possui sua própria camada de persistência, sem compartilhamento direto de bancos de dados.

## 4. Tecnologias utilizadas

- Java 21
- Quarkus 4.0.1
- Maven
- Jakarta REST
- Hibernate ORM com Panache
- Bean Validation
- PostgreSQL 16
- MicroProfile REST Client
- RabbitMQ 4
- SmallRye Reactive Messaging
- SmallRye JWT
- SmallRye Fault Tolerance
- SmallRye Health
- OpenAPI e Swagger UI
- Docker e Docker Compose
- Bash e Shell Script

## 5. Estrutura do projeto

- `ms-transacoes/` — Microserviço de transações financeiras.
- `ms-metas/` — Microserviço de metas e orçamentos.
- `scripts/` — Scripts de geração de chaves RSA e carregamento de dados de demonstração.
- `docs/` — Documentação complementar.
- `docker-compose.yml` — Configuração da infraestrutura e dos microserviços.
- `.env.example` — Exemplo de configuração do ambiente.
- `.gitignore` — Exclusão de arquivos locais, sensíveis e de compilação.
- `.gitattributes` — Padronização dos finais de linha dos arquivos.
- `README.md` — Documentação principal do projeto.

## 6. Modalidades de execução

O FinTrack API foi desenvolvido utilizando Java e Quarkus, permitindo a execução individual dos microserviços por meio do modo de desenvolvimento do framework (`quarkus dev`).

Durante o desenvolvimento, os microserviços foram executados localmente, enquanto os bancos de dados PostgreSQL e o RabbitMQ foram disponibilizados por meio do Docker Compose.

Posteriormente, como alternativa, foi implementada a containerização completa da aplicação, permitindo executar os microserviços e toda a infraestrutura necessária utilizando Docker Compose.

Essa alternativa tem como objetivo facilitar a instalação, a portabilidade, a reprodução do ambiente e a avaliação do projeto em diferentes computadores, sem a necessidade de instalar individualmente todas as tecnologias utilizadas.

O projeto disponibiliza duas modalidades de execução:

- **Modo de desenvolvimento:** execução individual dos microserviços pelo Quarkus Dev, permitindo alterações no código-fonte e recarga automática.
- **Modo containerizado:** execução completa da aplicação e de sua infraestrutura pelo Docker Compose.

Ambas as modalidades utilizam o mesmo código-fonte e disponibilizam as mesmas funcionalidades de negócio, desde que suas dependências e configurações estejam corretamente preparadas.

## 7. Pré-requisitos

### 7.1. Modo de desenvolvimento — Quarkus Dev

- Java Development Kit (JDK) 21.
- Quarkus CLI ou Maven Wrapper.
- Docker Engine ou Docker Desktop.
- Docker Compose V2.
- Conexão com a internet para o download inicial das dependências.

O Maven Wrapper está incluído nas pastas dos dois microserviços, permitindo a execução sem a necessidade de instalar o Maven separadamente.

O Quarkus CLI também é opcional quando utilizado o Maven Wrapper.

O Docker é utilizado nesta modalidade para disponibilizar os bancos de dados PostgreSQL e o RabbitMQ.

### 7.2. Modo containerizado — Docker Compose

- Docker Engine ou Docker Desktop.
- Docker Compose V2.
- Conexão com a internet para a construção inicial das imagens.

Nesta modalidade, não é necessário instalar Java, Maven, Quarkus CLI, PostgreSQL ou RabbitMQ diretamente no computador.

### 7.3. Ferramentas auxiliares

Para utilizar os scripts de demonstração:

- Bash.
- curl.
- jq.
- date.

Essas ferramentas são utilizadas para automatizar a geração de requisições e o carregamento dos dados de demonstração, não sendo necessárias para o funcionamento dos endpoints da API.

No Windows, recomenda-se utilizar Docker Desktop com containers Linux e Git Bash para executar os comandos apresentados nesta documentação.

Caso o jq não esteja instalado, pode ser instalado no Linux com:

```bash
sudo apt install jq
```

No Windows, utilizando o Windows Package Manager:

```powershell
winget install --id jqlang.jq -e
```

Após a instalação, pode ser necessário reabrir o terminal.

## 8. Configuração inicial do ambiente

As duas modalidades de execução necessitam de um par de chaves RSA para a autenticação JWT.

Por questões de segurança, essas chaves não são disponibilizadas no repositório.

Execute os comandos a partir da raiz do projeto.

### 8.1. Configurar as variáveis de ambiente

Em uma instalação nova, copie o arquivo de configuração de exemplo:

```bash
cp .env.example .env
```

O arquivo `.env` contém, por padrão:

```properties
FINTRACK_KEYS_DIR=./.fintrack/keys
```

Essa configuração define o diretório utilizado pelo Docker Compose para armazenar e acessar as chaves RSA.

Caso já exista um arquivo `.env` configurado, não é necessário substituí-lo.

Os comandos apresentados nesta documentação consideram o diretório padrão `.fintrack/keys`. Caso seja utilizado outro diretório, ajuste os caminhos de acordo com a configuração existente.

Os dois microserviços e o gerador de tokens devem utilizar o mesmo par de chaves RSA. A chave pública utilizada na validação dos tokens deve corresponder à chave privada utilizada na assinatura.

### 8.2. Gerar as chaves RSA

No Linux:

```bash
mkdir -p .fintrack/keys
chmod 700 .fintrack/keys

HOST_UID=$(id -u) HOST_GID=$(id -g) \
docker compose --profile tools run --rm --no-deps keygen
```

No Windows, utilizando Git Bash:

```bash
mkdir -p .fintrack/keys

docker compose --profile tools run --rm --no-deps keygen
```

Serão gerados os seguintes arquivos no diretório configurado:

- `privateKey.pem` — Chave privada utilizada para assinar os tokens JWT.
- `publicKey.pem` — Chave pública utilizada pelos microserviços para validar os tokens JWT.

O script preserva as chaves existentes quando encontra um par completo.

As chaves privadas não são incorporadas às imagens dos microserviços.

## 9. Execução pelo Quarkus Dev

Esta modalidade permite executar os microserviços individualmente e realizar alterações no código-fonte durante a execução.

Antes de iniciar, realize a configuração inicial apresentada na seção 8.

### 9.1. Iniciar a infraestrutura

Na raiz do projeto, execute:

```bash
docker compose up -d postgres-transacoes postgres-metas rabbitmq
```

Verifique os containers:

```bash
docker compose ps
```

Aguarde até que os bancos de dados e o RabbitMQ estejam disponíveis.

Caso os microserviços estejam sendo executados pelo Docker, interrompa-os antes de iniciar o Quarkus Dev, evitando conflitos nas portas 8081 e 8082:

```bash
docker compose stop ms-transacoes ms-metas
```

### 9.2. Executar o microserviço de transações

Abra um terminal na raiz do projeto.

Configure o caminho da chave pública:

```bash
export JWT_PUBLIC_KEY_LOCATION="file:$(pwd)/.fintrack/keys/publicKey.pem"
```

No Windows, utilizando Git Bash, use:

```bash
export JWT_PUBLIC_KEY_LOCATION="file:/$(pwd -W)/.fintrack/keys/publicKey.pem"
```

Os comandos acima consideram o diretório padrão de chaves. Caso tenha configurado outro diretório no arquivo `.env`, utilize o caminho correspondente.

Acesse a pasta do microserviço:

```bash
cd ms-transacoes
```

Execute:

```bash
quarkus dev
```

Caso o Quarkus CLI não esteja instalado, utilize o Maven Wrapper:

```bash
bash mvnw quarkus:dev
```

O microserviço será disponibilizado na porta 8081.

Mantenha esse terminal em execução.

### 9.3. Executar o microserviço de metas

Abra outro terminal na raiz do projeto.

Configure novamente o caminho da chave pública.

No Linux:

```bash
export JWT_PUBLIC_KEY_LOCATION="file:$(pwd)/.fintrack/keys/publicKey.pem"
```

No Windows, utilizando Git Bash:

```bash
export JWT_PUBLIC_KEY_LOCATION="file:/$(pwd -W)/.fintrack/keys/publicKey.pem"
```

Acesse a pasta do microserviço:

```bash
cd ms-metas
```

Execute:

```bash
quarkus dev
```

Ou utilize o Maven Wrapper:

```bash
bash mvnw quarkus:dev
```

O microserviço será disponibilizado na porta 8082.

Mantenha esse terminal em execução.

### 9.4. Verificar a disponibilidade

Em um terceiro terminal, execute:

```bash
curl http://localhost:8081/q/health
curl http://localhost:8082/q/health
```

Os dois microserviços deverão retornar o status `UP` após a inicialização completa.

### 9.5. Preparar o gerador de tokens

Para utilizar o gerador de tokens disponibilizado pelo projeto, construa a imagem do microserviço de transações.

Na raiz do projeto:

```bash
docker compose build ms-transacoes
```

Esse comando apenas constrói a imagem necessária ao gerador de tokens, sem iniciar outro microserviço ou ocupar a porta 8081.

Após a construção, siga as instruções de autenticação apresentadas na seção 12.

### 9.6. Execução sem Docker

Também é possível configurar manualmente os bancos PostgreSQL e o RabbitMQ em instalações locais, utilizando o Quarkus Dev sem Docker.

Nesse caso, será necessário disponibilizar:

- Um banco de dados PostgreSQL denominado `transacoes_db`.
- Um banco de dados PostgreSQL denominado `metas_db`.
- Um servidor RabbitMQ.
- Um par de chaves RSA.
- As configurações de conexão correspondentes.

As configurações dos microserviços estão disponíveis nos respectivos arquivos `src/main/resources/application.properties`.

Os serviços externos deverão estar disponíveis antes da inicialização, pois o provisionamento automático de dependências pelo Quarkus Dev Services está desabilitado.

A instalação completamente manual, sem Docker, não foi integralmente validada durante o desenvolvimento.

Os procedimentos documentados para geração das chaves RSA, geração dos tokens JWT e carregamento dos dados de demonstração utilizam serviços auxiliares do Docker Compose.

Para uma execução completamente independente do Docker, esses procedimentos também deverão ser adaptados ao ambiente local.

## 10. Execução alternativa pelo Docker Compose

A containerização completa permite executar a aplicação sem instalar Java, Maven, PostgreSQL ou RabbitMQ separadamente.

Antes de iniciar, realize a configuração inicial apresentada na seção 8.

Caso os microserviços estejam em execução pelo Quarkus Dev, interrompa-os utilizando `Ctrl + C` nos respectivos terminais.

### 10.1. Construir e iniciar os containers

Na raiz do projeto:

```bash
docker compose up -d --build
```

### 10.2. Verificar os containers

```bash
docker compose ps
```

A infraestrutura principal é composta por cinco containers:

- ms-transacoes.
- ms-metas.
- PostgreSQL de transações.
- PostgreSQL de metas.
- RabbitMQ.

Os serviços auxiliares de geração de chaves e tokens são executados sob demanda e não precisam permanecer ativos.

### 10.3. Verificar a disponibilidade

```bash
curl http://localhost:8081/q/health
curl http://localhost:8082/q/health
```

Os dois microserviços deverão retornar o status `UP` após a inicialização completa.

### 10.4. Consultar os logs

```bash
docker compose logs ms-transacoes ms-metas
```

Para acompanhar os logs continuamente:

```bash
docker compose logs -f ms-transacoes ms-metas
```

Utilize `Ctrl + C` para sair do acompanhamento dos logs, sem interromper os containers.

## 11. Endereços da aplicação

Os endereços são os mesmos nas duas modalidades de execução.

| Recurso | Endereço |
|---|---|
| Swagger UI — Transações | `http://localhost:8081/q/swagger-ui/` |
| Swagger UI — Metas | `http://localhost:8082/q/swagger-ui/` |
| OpenAPI — Transações | `http://localhost:8081/q/openapi` |
| OpenAPI — Metas | `http://localhost:8082/q/openapi` |
| Health — Transações | `http://localhost:8081/q/health` |
| Health — Metas | `http://localhost:8082/q/health` |
| RabbitMQ Management | `http://localhost:15672` |

### Credenciais de demonstração do RabbitMQ

- Usuário: `fintrack`
- Senha: `fintrack123`

As credenciais configuradas no projeto destinam-se exclusivamente ao ambiente acadêmico de demonstração.

## 12. Autenticação JWT

Os endpoints de negócio são protegidos por tokens JWT assinados com RSA 2048, utilizando o algoritmo RS256.

O emissor configurado é `https://fintrack.local`.

### 12.1. Gerar um token

Na raiz do projeto, execute:

```bash
TOKEN=$(docker compose --profile tools run --rm --no-deps -T token usuario-01)
```

O comando funciona nas duas modalidades de execução, desde que a imagem do microserviço de transações tenha sido construída e as chaves estejam corretamente configuradas.

No modo de desenvolvimento, certifique-se de que a variável JWT_PUBLIC_KEY_LOCATION, configurada nos dois microserviços, aponta para a chave pública correspondente à chave privada utilizada pelo serviço gerador de tokens.

O diretório utilizado pelo gerador de tokens é definido pela variável FINTRACK_KEYS_DIR.

### 12.2. Realizar uma requisição autenticada

```bash
curl http://localhost:8081/api/categorias \
  -H "Authorization: Bearer $TOKEN"
```

### 12.3. Utilizar o Swagger UI

Obtenha o token no terminal:

```bash
echo "$TOKEN"
```

Acesse o Swagger UI do microserviço desejado, selecione a opção Authorize e informe o token gerado, sem acrescentar manualmente o prefixo Bearer.

O mesmo token pode ser utilizado nos dois microserviços.

Os tokens possuem validade de uma hora.

Após a expiração, gere um novo token.

### 12.4. Isolamento dos dados

O identificador do usuário é obtido a partir do subject do JWT, permitindo o isolamento dos registros financeiros.

Para gerar um token de outro usuário:

```bash
TOKEN2=$(docker compose --profile tools run --rm --no-deps -T token usuario-02)
```

Cada usuário possui acesso apenas aos seus próprios registros financeiros.

A geração de tokens é realizada localmente para fins acadêmicos. O projeto não possui um serviço público de autenticação com cadastro de usuários e senhas.

Os tokens gerados não devem ser compartilhados ou publicados no repositório.

## 13. Dados de demonstração

O projeto disponibiliza um script para facilitar o carregamento de registros financeiros de exemplo.

Com os dois microserviços em execução, utilize:

```bash
bash scripts/carregar-dados-demo.sh usuario-01
```

O script funciona por meio de requisições HTTP autenticadas e necessita da imagem Docker utilizada pelo gerador de tokens.

Em uma instalação nova, o script cria:

| Registro | Quantidade |
|---|---:|
| Categorias | 4 |
| Transações | 12 |
| Metas | 2 |
| Orçamentos | 3 |
| Aportes | 4 |
| Total | 25 |

O script verifica os registros existentes antes de realizar novos cadastros, permitindo sua execução sequencial repetida no cenário de demonstração sem duplicar os dados previamente carregados.

Esse comportamento foi validado tanto no modo de desenvolvimento quanto no modo containerizado.

O script não foi projetado ou validado para execuções concorrentes.

### 13.1. Categorias de demonstração

| Categoria | Tipo |
|---|---|
| Alimentação | DESPESA |
| Salário | RECEITA |
| Transporte | DESPESA |
| Lazer | DESPESA |

### 13.2. Resumo financeiro esperado em uma instalação nova

- Receitas: R$ 3.000,00.
- Despesas: R$ 1.150,00.
- Saldo: R$ 1.850,00.

### 13.3. Metas de demonstração

| Meta | Objetivo | Valor acumulado | Progresso |
|---|---:|---:|---:|
| Comprar um notebook | R$ 5.000,00 | R$ 1.500,00 | 30% |
| Reserva de emergência | R$ 10.000,00 | R$ 2.500,00 | 25% |

### 13.4. Orçamentos de demonstração

Considerando uma instalação nova e as despesas registradas no mês corrente:

| Categoria | Limite mensal | Total gasto | Utilização |
|---|---:|---:|---:|
| Alimentação | R$ 600,00 | R$ 630,00 | 105% |
| Transporte | R$ 300,00 | R$ 310,00 | 103,33% |
| Lazer | R$ 200,00 | R$ 210,00 | 105% |

Os valores podem variar caso sejam adicionados novos registros ou seja utilizado um banco de dados previamente preenchido.

## 14. Endpoints

### 14.1. ms-transacoes — Porta 8081

| Método | Endpoint | Descrição |
|---|---|---|
| POST | `/api/categorias` | Cadastrar categoria |
| GET | `/api/categorias` | Listar categorias |
| POST | `/api/transacoes` | Registrar transação |
| GET | `/api/transacoes` | Consultar extrato |
| GET | `/api/transacoes/resumo` | Consultar resumo financeiro |
| GET | `/api/transacoes/categoria/{id}/total` | Consultar despesas mensais por categoria |

### 14.2. ms-metas — Porta 8082

| Método | Endpoint | Descrição |
|---|---|---|
| POST | `/api/metas` | Cadastrar meta |
| GET | `/api/metas` | Listar metas |
| GET | `/api/metas/{id}` | Consultar meta |
| GET | `/api/metas/{id}/progresso` | Consultar progresso |
| POST | `/api/metas/{id}/aportes` | Registrar aporte |
| GET | `/api/metas/{id}/aportes` | Consultar histórico de aportes |
| POST | `/api/orcamentos` | Cadastrar orçamento |
| GET | `/api/orcamentos` | Listar orçamentos |
| GET | `/api/orcamentos/{id}/situacao` | Consultar situação do orçamento |

Total: 15 endpoints de negócio, sendo seis pertencentes ao ms-transacoes e nove ao ms-metas.

Todos os endpoints de negócio exigem autenticação JWT.

## 15. Comunicação síncrona

A comunicação síncrona entre os microserviços é realizada por meio do MicroProfile REST Client.

O ms-metas realiza requisições ao ms-transacoes para:

- Consultar as categorias pertencentes ao usuário autenticado.
- Validar a categoria durante o cadastro de um orçamento.
- Consultar o total de despesas mensais de uma categoria.
- Calcular a situação atual de um orçamento.

O cabeçalho de autorização é propagado durante as chamadas REST entre os microserviços, preservando a identificação do usuário autenticado.

Essa abordagem permite que cada microserviço mantenha sua própria base de dados e disponibilize as informações necessárias por meio de sua API.

## 16. Comunicação assíncrona

Após a confirmação de uma transação no banco de dados, o ms-transacoes publica um evento no RabbitMQ.

O ms-metas consome esse evento e verifica a utilização do orçamento associado à categoria da despesa, quando existe um orçamento correspondente.

A comunicação utiliza:

- Exchange: `transacoes`.
- Tipo de exchange: `fanout`.
- Fila: `metas-transacoes`.

O evento contém informações sobre a transação, o usuário, a categoria e o total mensal de despesas da categoria.

Os alertas seguem as seguintes regras:

- NORMAL: utilização inferior a 80%.
- ATENCAO: utilização igual ou superior a 80% e menor ou igual a 100%.
- ULTRAPASSADO: utilização superior a 100%.

A classificação utiliza o percentual calculado com duas casas decimais.

Os alertas são registrados nos logs do ms-metas.

No modo de desenvolvimento, os eventos e alertas podem ser acompanhados diretamente nos terminais dos microserviços.

No modo containerizado, utilize:

```bash
docker compose logs -f ms-transacoes ms-metas
```

## 17. Tolerância a falhas

As chamadas REST realizadas pelo ms-metas utilizam mecanismos de tolerância a falhas disponibilizados pelo SmallRye Fault Tolerance.

### Timeout

Limita o tempo de execução das operações remotas a dois segundos.

### Circuit Breaker

Interrompe temporariamente novas chamadas remotas quando é atingida a proporção de falhas configurada.

Parâmetros utilizados:

- Janela de quatro requisições.
- Proporção de falhas de 50%.
- Intervalo de cinco segundos antes da tentativa de recuperação.

### Fallback

Disponibiliza um comportamento alternativo em caso de falha na operação remota, retornando uma resposta HTTP 503 — Service Unavailable.

As operações locais de gerenciamento de metas permanecem disponíveis quando o ms-transacoes está indisponível.

## 18. Persistência dos dados

Cada microserviço possui seu próprio banco de dados PostgreSQL.

| Microserviço | Banco | Porta local |
|---|---|---:|
| ms-transacoes | transacoes_db | 5433 |
| ms-metas | metas_db | 5434 |

Credenciais dos bancos de demonstração:

- Usuário: `fintrack`.
- Senha: `fintrack123`.

O Docker Compose utiliza volumes persistentes para os bancos PostgreSQL e para o RabbitMQ:

- `transacoes_data`.
- `metas_data`.
- `rabbitmq_data`.

### 18.1. Interromper a execução pelo Quarkus Dev

Utilize `Ctrl + C` nos terminais dos dois microserviços.

Para interromper a infraestrutura:

```bash
docker compose stop postgres-transacoes postgres-metas rabbitmq
```

### 18.2. Interromper a execução containerizada

```bash
docker compose stop
```

### 18.3. Reiniciar os containers

```bash
docker compose start
```

Esse comando reinicia containers existentes. Caso tenham sido removidos, utilize os comandos de inicialização da modalidade de execução escolhida.

### 18.4. Remover os containers preservando os dados

```bash
docker compose down
```

Os volumes persistentes são preservados.

**Atenção:** o comando abaixo remove também os volumes e exclui os dados armazenados:

```bash
docker compose down -v
```

Utilize-o somente quando desejar reinicializar completamente o ambiente de dados.

## 19. Testes e validação

O projeto foi submetido a testes funcionais manuais no ambiente Kali Linux, incluindo:

- Verificação dos 15 endpoints de negócio.
- Validação dos dados de entrada.
- Autenticação com tokens válidos e inválidos.
- Isolamento dos dados entre usuários.
- Persistência após reinicialização dos containers.
- Comunicação síncrona por REST Client.
- Propagação da autorização entre microserviços.
- Publicação e consumo de eventos RabbitMQ.
- Geração de alertas de orçamento.
- Registro e consulta do histórico de aportes.
- Cálculo do progresso das metas.
- Timeout, Fallback e Circuit Breaker.
- Recuperação após indisponibilidade de um microserviço.
- Disponibilidade do Swagger UI e dos Health Checks.
- Execução repetida do script de demonstração.
- Construção e execução das imagens Docker.
- Verificação do armazenamento externo das chaves RSA.

O modo de desenvolvimento foi utilizado durante a implementação do projeto.

A bateria final de testes funcionais foi realizada utilizando a aplicação completamente containerizada.

Posteriormente, foi realizada uma validação complementar utilizando os dois microserviços em execução pelo Quarkus Dev, com os bancos PostgreSQL e o RabbitMQ disponibilizados pelo Docker Compose.

Essa validação complementar confirmou:

- Inicialização dos dois microserviços com o perfil dev.
- Disponibilidade do Swagger UI e dos Health Checks.
- Autenticação JWT e isolamento dos dados entre usuários.
- Preservação dos registros existentes nos bancos de dados.
- Comunicação síncrona por REST Client.
- Publicação e consumo de 12 eventos de transações.
- Geração de quatro alertas de atenção e quatro alertas de orçamento ultrapassado.
- Ausência de mensagens pendentes na fila RabbitMQ após o processamento.
- Execução e repetição do script de demonstração sem duplicação dos registros.

As duas modalidades principais de execução foram validadas no ambiente Kali Linux.

## 20. Segurança e limitações

O FinTrack API possui finalidade acadêmica e não foi projetado para utilização em produção.

### Medidas de segurança implementadas

- Autenticação por JWT.
- Assinatura de tokens com RSA 2048 e RS256.
- Controle de acesso aos endpoints de negócio.
- Isolamento dos registros por usuário.
- Validação dos dados de entrada.
- Armazenamento externo das chaves RSA.
- Montagem da chave pública em modo somente leitura nos microserviços containerizados.
- Execução dos microserviços containerizados com usuário não privilegiado.
- Configuração das portas publicadas pelo Docker Compose para acesso local.

### Limitações conhecidas

- Geração local de tokens JWT, sem serviço público de login.
- Ausência de mecanismos de revogação de tokens.
- Credenciais fixas para o ambiente de demonstração.
- Alertas financeiros disponibilizados nos logs.
- Categorização manual das transações.
- Ausência de paginação e filtros avançados nas consultas.
- Ausência de uma suíte de testes automatizados.
- Ausência de mecanismos avançados de garantia de entrega e deduplicação de eventos.
- Possibilidade de desatualização dos totais presentes nos eventos em cenários de concorrência.
- Atualização automática do esquema dos bancos pelo Hibernate ORM.
- Ausência de testes específicos de carga, desempenho e concorrência.
- Ocorrência de avisos de bloqueio temporário de thread do Vert.x durante a validação JWT no ambiente de desenvolvimento, sem impedir a conclusão dos testes funcionais realizados.

As chaves RSA, os tokens JWT e as configurações locais sensíveis não devem ser publicados no repositório.

## 21. Referências técnicas

Documentações oficiais relacionadas às tecnologias utilizadas no projeto:

- Quarkus — https://quarkus.io/guides/
- Quarkus REST — https://quarkus.io/guides/rest
- Hibernate ORM com Panache — https://quarkus.io/guides/hibernate-orm-panache
- Quarkus REST Client — https://quarkus.io/guides/rest-client
- Quarkus RabbitMQ — https://quarkus.io/guides/rabbitmq-reference
- Quarkus JWT — https://quarkus.io/guides/security-jwt
- Quarkus Fault Tolerance — https://quarkus.io/guides/smallrye-fault-tolerance
- Quarkus Health — https://quarkus.io/guides/smallrye-health
- Quarkus OpenAPI e Swagger UI — https://quarkus.io/guides/openapi-swaggerui
- Java — https://docs.oracle.com/en/java/
- PostgreSQL — https://www.postgresql.org/docs/
- RabbitMQ — https://www.rabbitmq.com/docs
- Eclipse MicroProfile — https://microprofile.io/
- SmallRye — https://smallrye.io/
- Docker — https://docs.docker.com/
- OpenAPI — https://www.openapis.org/

## 22. Finalidade acadêmica

Projeto desenvolvido para aplicação prática dos conceitos de arquitetura de microserviços e sistemas distribuídos, integrando tecnologias de desenvolvimento de APIs REST, segurança, persistência, mensageria e tolerância a falhas.

A implementação busca demonstrar a independência dos microserviços, a comunicação entre aplicações distribuídas, o isolamento dos dados e a continuidade das operações locais diante de falhas em serviços externos.

A disponibilização de duas modalidades de execução permite tanto a análise e modificação do código-fonte pelo Quarkus Dev quanto a instalação e demonstração da aplicação completa utilizando Docker Compose.