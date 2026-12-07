# Arquitetura do FinTrack API

## 1. Visão geral

O FinTrack API utiliza uma arquitetura de microserviços, na qual as responsabilidades do sistema são distribuídas entre duas aplicações independentes desenvolvidas em Java com Quarkus.

Cada microserviço possui seu próprio banco de dados PostgreSQL, suas próprias regras de negócio e seus próprios endpoints REST.

A integração entre os microserviços ocorre por comunicação síncrona, utilizando REST Client, e comunicação assíncrona, utilizando RabbitMQ.

## 2. Diagrama da arquitetura

```mermaid
flowchart TD
    U["Usuário / Swagger UI"]

    subgraph T["Microserviço de Transações — 8081"]
        TR["REST Resources"]
        TS["Services"]
        TP["Repositories"]
        TR --> TS
        TS --> TP
    end

    subgraph M["Microserviço de Metas — 8082"]
        MR["REST Resources"]
        MS["Services"]
        MP["Repositories"]
        MR --> MS
        MS --> MP
    end

    DB1[("PostgreSQL — transacoes_db")]
    DB2[("PostgreSQL — metas_db")]
    MQ["RabbitMQ — Exchange transacoes"]
    Q["Fila metas-transacoes"]

    U -->|"HTTP / JWT"| TR
    U -->|"HTTP / JWT"| MR
    TP --> DB1
    MP --> DB2
    MS -->|"REST Client / JWT"| TR
    TS -->|"Evento após commit"| MQ
    MQ --> Q
    Q -->|"Consumo assíncrono"| MS
```

## 3. Microserviço de Transações

Nome: `ms-transacoes`

Porta HTTP: `8081`

Banco de dados: `transacoes_db`

### Responsabilidades

- Cadastro e consulta de categorias.
- Registro de receitas e despesas.
- Consulta do extrato financeiro.
- Cálculo do resumo financeiro acumulado.
- Cálculo das despesas mensais por categoria.
- Publicação de eventos de transações no RabbitMQ.

### Entidades

- Categoria.
- Transacao.

### Enumeração

- TipoTransacao: RECEITA e DESPESA.

O microserviço possui seis endpoints de negócio.

## 4. Microserviço de Metas

Nome: `ms-metas`

Porta HTTP: `8082`

Banco de dados: `metas_db`

### Responsabilidades

- Cadastro e consulta de metas financeiras.
- Registro e consulta de aportes.
- Cálculo do progresso das metas.
- Cadastro e acompanhamento de orçamentos mensais.
- Comunicação com o microserviço de transações.
- Consumo de eventos do RabbitMQ.
- Geração de alertas de orçamento.

### Entidades

- Meta.
- Aporte.
- Orcamento.

### Enumeração

- StatusMeta: EM_ANDAMENTO e CONCLUIDA.

O microserviço possui nove endpoints de negócio.

## 5. Organização em camadas

Os microserviços utilizam uma organização em camadas para separar as responsabilidades do código.

| Camada | Responsabilidade |
|---|---|
| Resource | Recebimento de requisições HTTP e disponibilização dos endpoints REST |
| Service | Implementação das regras de negócio |
| Repository | Consultas e operações de persistência |
| Entity | Representação das entidades persistidas |
| DTO | Transporte e validação dos dados |
| Messaging | Publicação e consumo de eventos |
| Client | Comunicação REST entre microserviços |
| Security | Geração local de tokens JWT |

A camada Client está presente no ms-metas, enquanto o gerador de tokens está localizado no ms-transacoes.

### Fluxo de uma requisição

```mermaid
flowchart LR
    A["Requisição HTTP"] --> B["Resource"]
    B --> C["Service"]
    C --> D["Repository"]
    D --> E[("PostgreSQL")]
```

A separação em camadas facilita a organização, a manutenção e a compreensão do código-fonte.

## 6. Modelo de dados

### Banco de transações

```mermaid
erDiagram
    CATEGORIA ||--o{ TRANSACAO : classifica

    CATEGORIA {
        Long id PK
        String nome
        String tipo
        String usuarioId
    }

    TRANSACAO {
        Long id PK
        String descricao
        BigDecimal valor
        LocalDateTime dataHora
        String tipo
        Long categoriaId FK
        String usuarioId
    }
```

### Banco de metas

```mermaid
erDiagram
    META ||--o{ APORTE : recebe

    META {
        Long id PK
        String nome
        BigDecimal valorObjetivo
        BigDecimal valorAtual
        LocalDate prazo
        String status
        String usuarioId
    }

    APORTE {
        Long id PK
        BigDecimal valor
        LocalDateTime dataHora
        Long metaId FK
    }

    ORCAMENTO {
        Long id PK
        Long categoriaId
        BigDecimal limiteMensal
        String usuarioId
    }
```

Os diagramas representam conceitualmente as entidades e seus relacionamentos.

O identificador de categoria armazenado em Orcamento representa uma referência lógica a uma categoria pertencente ao microserviço de transações.

Não existe uma chave estrangeira entre os dois bancos de dados.

A validação dessa referência ocorre por meio da comunicação REST entre os microserviços.

## 7. Comunicação síncrona

A comunicação síncrona utiliza o MicroProfile REST Client.

O ms-metas consulta o ms-transacoes para validar categorias e obter o total mensal de despesas.

### Fluxo de consulta de orçamento

```mermaid
sequenceDiagram
    participant U as Usuário
    participant M as ms-metas
    participant DM as Banco de metas
    participant T as ms-transacoes
    participant DT as Banco de transações

    U->>M: GET /api/orcamentos/{id}/situacao
    M->>DM: Consultar orçamento do usuário
    DM-->>M: Dados do orçamento
    M->>T: Consultar total mensal da categoria
    T->>DT: Consultar despesas do usuário
    DT-->>T: Dados das despesas
    T-->>M: Total mensal
    M->>M: Calcular percentual e situação
    M-->>U: HTTP 200 e situação do orçamento
```

O token JWT recebido pelo ms-metas é propagado para o ms-transacoes, preservando a identidade do usuário durante a comunicação.

## 8. Comunicação assíncrona

A comunicação assíncrona utiliza o RabbitMQ e o SmallRye Reactive Messaging.

### Configuração

| Componente | Identificação |
|---|---|
| Canal de publicação | transacoes-out |
| Canal de consumo | transacoes-in |
| Exchange | transacoes |
| Tipo de exchange | fanout |
| Fila | metas-transacoes |
| Produtor | ms-transacoes |
| Consumidor | ms-metas |

### Fluxo de publicação e consumo

```mermaid
sequenceDiagram
    participant U as Usuário
    participant T as ms-transacoes
    participant DT as Banco de transações
    participant R as RabbitMQ
    participant M as ms-metas
    participant DM as Banco de metas

    U->>T: POST /api/transacoes
    T->>DT: Persistir transação
    T->>DT: Calcular total mensal da categoria
    DT-->>T: Confirmação da transação

    par Resposta HTTP
        T-->>U: HTTP 201 Created
    and Publicação após commit
        T->>R: Publicar evento
        R->>M: Entregar evento
        M->>DM: Consultar orçamento correspondente
        DM-->>M: Dados do orçamento
        M->>M: Verificar utilização e registrar alerta
    end
```

A publicação do evento é realizada após a confirmação da transação no banco de dados, utilizando um observador CDI associado à fase AFTER_SUCCESS.

O processamento do evento ocorre de forma assíncrona, sem exigir que o usuário aguarde a geração do alerta financeiro.

### Informações presentes no evento

- Identificador da transação.
- Identificador da categoria.
- Identificador do usuário.
- Tipo da transação.
- Valor.
- Data e hora.
- Total mensal de despesas da categoria.

O total mensal é incluído no evento para permitir que o consumidor verifique o orçamento sem realizar uma chamada REST autenticada durante o processamento assíncrono.

## 9. Alertas financeiros

O ms-metas verifica os eventos referentes às despesas e consulta a existência de um orçamento associado ao usuário e à categoria.

O percentual de utilização é calculado pela relação entre o total mensal de despesas e o limite do orçamento.

| Percentual calculado | Situação |
|---|---|
| Inferior a 80% | NORMAL |
| De 80% até 100% | ATENCAO |
| Superior a 100% | ULTRAPASSADO |

Os percentuais são calculados com duas casas decimais.

Os alertas são registrados nos logs do microserviço de metas.

## 10. Segurança

A autenticação utiliza JSON Web Token (JWT), com assinatura RSA de 2048 bits e algoritmo RS256.

```mermaid
flowchart TD
    K["Chave privada RSA"] --> G["Gerador local de tokens"]
    G --> J["Token JWT"]
    J --> U["Usuário / Swagger UI"]
    U --> T["ms-transacoes"]
    U --> M["ms-metas"]
    P["Chave pública RSA"] --> T
    P --> M
```

### Características

- Tokens com validade de uma hora.
- Identificação do usuário pelo subject do JWT.
- Controle de acesso por papel de usuário.
- Validação da assinatura nos dois microserviços.
- Isolamento dos registros financeiros por usuário.
- Propagação do cabeçalho de autorização nas chamadas REST.
- Armazenamento das chaves RSA fora das imagens Docker.

A chave privada é utilizada pelo gerador local de tokens e não precisa estar disponível nos microserviços durante o funcionamento normal.

A geração local de tokens foi adotada para fins acadêmicos, não substituindo um sistema completo de gerenciamento de identidades.

## 11. Tolerância a falhas

As chamadas remotas do ms-metas utilizam o SmallRye Fault Tolerance.

| Mecanismo | Configuração |
|---|---|
| Timeout | 2000 milissegundos |
| Circuit Breaker | Janela de 4 requisições |
| Proporção de falhas | 50% |
| Intervalo de recuperação | 5000 milissegundos |
| Fallback | HTTP 503 Service Unavailable |

Caso o ms-transacoes esteja indisponível, as operações do ms-metas que dependem da comunicação remota podem retornar HTTP 503.

As operações locais de gerenciamento de metas continuam disponíveis.

Essa característica demonstra a independência dos microserviços e a possibilidade de degradação parcial do sistema diante de falhas externas.

## 12. Persistência e consistência

Cada microserviço é responsável exclusivamente por seu próprio banco de dados.

As operações de escrita utilizam transações gerenciadas pelo Quarkus.

No registro de aportes, a atualização do valor acumulado da meta e a persistência do aporte ocorrem dentro da mesma transação.

O registro de aportes utiliza bloqueio pessimista de escrita para proteger a atualização concorrente de uma mesma meta.

O cadastro de orçamentos possui uma restrição de unicidade para a combinação de usuário e categoria.

Não são utilizadas transações distribuídas entre os microserviços.

## 13. Modalidades de implantação

### Modo de desenvolvimento

```mermaid
flowchart TD
    subgraph HOST["Computador local"]
        T["ms-transacoes — Quarkus Dev"]
        M["ms-metas — Quarkus Dev"]

        subgraph DOCKER["Docker"]
            D1[("PostgreSQL Transações")]
            D2[("PostgreSQL Metas")]
            R["RabbitMQ"]
        end

        T --> D1
        M --> D2
        M --> T
        T --> R
        R --> M
    end
```

Os microserviços são executados diretamente pelo Quarkus Dev, enquanto a infraestrutura é disponibilizada pelo Docker Compose.

### Modo containerizado

```mermaid
flowchart TD
    U["Usuário"]

    subgraph DOCKER["Docker Compose"]
        T["Container ms-transacoes"]
        M["Container ms-metas"]
        D1[("Container PostgreSQL Transações")]
        D2[("Container PostgreSQL Metas")]
        R["Container RabbitMQ"]

        T --> D1
        M --> D2
        M --> T
        T --> R
        R --> M
    end

    U --> T
    U --> M
```

A implantação containerizada é composta por cinco containers principais.

Os serviços auxiliares de geração de chaves RSA e tokens JWT são executados sob demanda.

Os bancos de dados e o RabbitMQ utilizam volumes persistentes.

## 14. Decisões arquiteturais e limitações

As decisões arquiteturais foram orientadas pelos objetivos acadêmicos do projeto.

- Separação das responsabilidades em dois microserviços.
- Persistência independente para cada domínio.
- Utilização de REST Client para consultas entre serviços.
- Utilização de RabbitMQ para processamento assíncrono.
- Autenticação compartilhada por JWT.
- Utilização de logs para demonstrar alertas financeiros.
- Containerização como alternativa de implantação.

O projeto não implementa mecanismos avançados de garantia de entrega de eventos, como Transactional Outbox, nem deduplicação de mensagens.

A inclusão do total mensal no evento simplifica o processamento assíncrono, mas pode apresentar limitações de consistência em cenários de concorrência ou entrega fora de ordem.

A aplicação não foi projetada para ambientes de produção e não foi submetida a testes de carga ou a uma auditoria completa de segurança.

## 15. Considerações finais

A arquitetura do FinTrack API demonstra a aplicação prática dos conceitos de microserviços, comunicação distribuída, persistência independente, segurança, mensageria e tolerância a falhas.

A separação entre os domínios de transações e metas permite que cada microserviço mantenha suas próprias responsabilidades, regras de negócio e estruturas de persistência.

A disponibilização do modo de desenvolvimento e da implantação containerizada facilita tanto a análise acadêmica do código-fonte quanto a reprodução do ambiente de execução.