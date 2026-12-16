# Java Quarkus + Oracle API

Esqueleto real de API REST em **Quarkus** sobre **Oracle Database**, no padrão que uso em modernização de legado: a regra de negócio sai da tela/procedure e vira serviço, sem reescrever o banco.

Parte do portfólio de André de Oliveira França — Especialista Oracle | Desenvolvedor Back-end Sênior. Série **Oracle na Prática** no [LinkedIn](https://www.linkedin.com/in/andre-o-franca).

## Arquitetura

```
Cliente (front / Postman / outro sistema)
        │  HTTP + JSON
        ▼
Resource (Controller)   ← recebe, valida formato, devolve status HTTP
        ▼
Service                 ← regra de negócio, transação
        ▼
Repository              ← acesso a dados (Panache / JDBC)
        ▼
Oracle Database         ← PL/SQL existente continua onde faz sentido
```

- **Resource recebe, Service decide, Repository persiste.**
- DTOs na borda: entidade de banco nunca vaza para o JSON.
- Erros de negócio viram `422` com mensagem clara; erro inesperado vira `500` sem detalhe interno.

## Estrutura

```
src/main/java/br/com/andreofranca/
├── resource/PedidoResource.java      # endpoints REST
├── service/PedidoService.java        # regra de negócio
├── repository/PedidoRepository.java  # acesso a dados
├── dto/PedidoDTO.java                # contrato da API
└── exception/RegraNegocioException.java
src/main/resources/application.properties
```

## Como rodar

Pré-requisitos: JDK 17+, Maven, Oracle acessível (XE/Always Free serve).

```bash
# Variáveis de ambiente (nunca commite credencial)
export DB_URL="jdbc:oracle:thin:@localhost:1521/XEPDB1"
export DB_USER="app"
export DB_PASSWORD="..."

./mvnw quarkus:dev
```

Endpoints de exemplo:

```http
GET  /pedidos/{id}
POST /pedidos            { "clienteId": 1, "valor": 1500.00 }
POST /pedidos/{id}/baixar
```

## Decisões que importam em legado

- **Idempotência** no POST de baixa: retry não duplica efeito (ver `oracle-plsql-toolkit`, script 05).
- **Transação no Service**, não no Resource nem no Repository.
- PL/SQL crítico e testado **não é reescrito por esporte**: a API chama a procedure quando ela já é a regra oficial, e migra por partes.

## Arquitetura

```mermaid
flowchart LR
    C[Cliente HTTP] --> R[Resource<br/>contrato REST]
    R --> S[Service<br/>regra e transação]
    S --> P[Repository<br/>SQL parametrizado]
    P --> O[(Oracle Database)]
    S -.->|regra oficial existente| PK[Package PL/SQL]
    PK --> O
```

## O que este projeto demonstra

- API REST em Quarkus com camadas claras (Resource, Service, Repository)
- Transação no lugar certo e SQL parametrizado contra Oracle
- Modernização respeitando a regra PL/SQL que já funciona
