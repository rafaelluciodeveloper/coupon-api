# Coupon API

API REST para gerenciamento de cupons de desconto desenvolvida como desafio técnico.

## 📋 Índice

- [Sobre o Projeto](#sobre-o-projeto)
- [Tecnologias Utilizadas](#tecnologias-utilizadas)
- [Regras de Negócio](#regras-de-negócio)
- [Como Executar](#como-executar)
- [Como Testar](#como-testar)
- [Documentação da API](#documentação-da-api)
- [Decisões Técnicas](#decisões-técnicas)
- [Melhorias Futuras](#melhorias-futuras)

## 🎯 Sobre o Projeto

Esta API implementa um sistema de gerenciamento de cupons de desconto com funcionalidades de criação e exclusão (soft delete). O projeto foi desenvolvido seguindo princípios de Domain-Driven Design (DDD) com regras de negócio encapsuladas em objetos de domínio.

## 🚀 Tecnologias Utilizadas

- **Java 21**
- **Spring Boot 4.0.1**
- **Spring Data JPA**
- **Spring Web MVC**
- **H2 Database** (banco em memória)
- **Flyway** (migrations)
- **SpringDoc OpenAPI** (Swagger)
- **JUnit 5** e **Mockito** (testes)
- **Maven** (gerenciamento de dependências)
- **Docker** e **Docker Compose**

## 📝 Regras de Negócio

### Criação de Cupom (POST /coupon)

- Campos obrigatórios: `code`, `description`, `discountValue`, `expirationDate`
- O código do cupom deve ter exatamente 6 caracteres alfanuméricos
- Caracteres especiais são removidos automaticamente antes de salvar
- Valor de desconto mínimo: 0.5 (sem máximo predeterminado)
- Data de expiração não pode ser no passado
- Cupons podem ser criados já publicados (`published: true`)

### Exclusão de Cupom (DELETE /coupon/{id})

- Soft delete: o cupom não é removido do banco, apenas marcado como `DELETED`
- Não é possível deletar um cupom já deletado (retorna erro 409)
- Retorna 404 se o cupom não existir

## 🏃 Como Executar

### Pré-requisitos

- Java 21+
- Maven 3.9+
- Docker e Docker Compose (opcional)

### Executar Localmente

```bash
# Clonar o repositório
git clone git@github.com:rafaelluciodeveloper/coupon-api.git
cd coupon

# Compilar e executar testes
./mvnw clean verify

# Executar a aplicação
./mvnw spring-boot:run
```

A API estará disponível em: `http://localhost:8080`

### Executar com Docker

```bash
# Construir e executar
docker-compose up --build

# Parar os containers
docker-compose down
```

## 🧪 Como Testar

### Executar Todos os Testes

```bash
./mvnw test
```

### Estrutura de Testes

O projeto possui 3 níveis de testes seguindo as melhores práticas:

1. **Testes de Domínio** (`CouponTest.java`)
   - Validação das regras de negócio
   - Sanitização do código
   - Validações de valores mínimos
   - Validação de datas
   - Soft delete

2. **Testes de Service** (`CouponServiceTest.java`)
   - Criação de cupons
   - Exclusão de cupons
   - Tratamento de exceções
   - Testes com mocks

3. **Testes de Integração** (`CouponControllerIntegrationTest.java`)
   - Testes end-to-end passando pela API completa
   - Validação do contrato da API
   - Persistência no banco de dados
   - Status codes HTTP corretos

### Cobertura de Testes

O projeto possui cobertura de testes superior a 80%, incluindo:
- Todos os cenários de sucesso
- Todos os cenários de erro
- Validações de regras de negócio
- Testes de integração com banco de dados real

## 📚 Documentação da API

### Swagger UI

Após iniciar a aplicação, acesse:
- **Swagger UI**: `http://localhost:8080/doc`
- **OpenAPI JSON**: `http://localhost:8080/doc/api`

### Console H2

Para visualizar o banco de dados H2 em tempo real:
- URL: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:appdb`
- Username: `sa`
- Password: (deixar em branco)

### Endpoints

#### POST /coupon
Cria um novo cupom.

**Request Body:**
```json
{
  "code": "ABC-123",
  "description": "Cupom de desconto especial",
  "discountValue": 10.50,
  "expirationDate": "2025-12-31T23:59:59Z",
  "published": false
}
```

**Response (201 Created):**
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "code": "ABC123",
  "description": "Cupom de desconto especial",
  "discountValue": 10.50,
  "expirationDate": "2025-12-31T23:59:59Z",
  "status": "ACTIVE",
  "published": false,
  "redeemed": false
}
```

#### GET /coupon/{id}
Busca um cupom por ID.

**Response (200 OK):**
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "code": "ABC123",
  "description": "Cupom de desconto especial",
  "discountValue": 10.50,
  "expirationDate": "2025-12-31T23:59:59Z",
  "status": "ACTIVE",
  "published": false,
  "redeemed": false
}
```

**Responses:**
- `200 OK` - Cupom encontrado
- `404 Not Found` - Cupom não encontrado

#### DELETE /coupon/{id}
Deleta um cupom (soft delete).

**Response:**
- `204 No Content` - Sucesso
- `404 Not Found` - Cupom não encontrado
- `409 Conflict` - Cupom já foi deletado

## 🏗️ Decisões Técnicas

### Arquitetura

**Domain-Driven Design (DDD)**
- Regras de negócio encapsuladas no objeto de domínio `Coupon`
- Factory method `Coupon.create()` garante criação válida
- Validações dentro do próprio domínio
- Imutabilidade parcial: apenas operações permitidas modificam o estado

**Camadas**
```
controller → service → repository
                ↓
              domain
```

### Validações

**No Domínio:**
- Sanitização do código (remoção de caracteres especiais)
- Validação de tamanho do código
- Validação de valor mínimo de desconto
- Validação de data de expiração
- Validação de soft delete

**No Controller:**
- Validação de campos obrigatórios via `@Valid`
- Bean Validation com mensagens customizadas

### Tratamento de Erros

**GlobalExceptionHandler** com responses adequados:
- `400 Bad Request` - Dados inválidos
- `404 Not Found` - Recurso não encontrado
- `409 Conflict` - Operação não permitida (ex: deletar cupom já deletado)
- `500 Internal Server Error` - Erros inesperados

### Banco de Dados

- **H2 in-memory**: rápido para desenvolvimento e testes
- **Flyway**: controle de versão do schema
- **Soft Delete**: preserva histórico de cupons deletados
- **UUID**: identificador único distribuído

### Swagger

- Documentação automática via SpringDoc OpenAPI
- Endpoints documentados com anotações
- Interface interativa para testar a API

## 🔮 Melhorias Futuras

Com mais tempo, implementaria:

### Funcionalidades
- Endpoint GET para listar cupons (com filtros e paginação)
- Endpoint PUT/PATCH para atualizar cupons
- Endpoint para resgatar cupom (marcar como `redeemed`)
- Sistema de expiração automática de cupons

### Qualidade
- SonarQube para análise estática de código

## 📞 Contato

Rafael Lucio - [GitHub](https://github.com/rafaellucio)

**Projeto desenvolvido como desafio técnico para vaga de desenvolvedor Pleno.**
