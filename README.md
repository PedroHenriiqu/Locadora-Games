# 🎮 Locadora de Games — API Segura

API REST desenvolvida em Java com Spring Boot para gerenciamento de uma locadora de vídeo games.  
Este projeto é a evolução do Produto 1, com foco na **correção de vulnerabilidades** baseadas no OWASP Top 10 e validação por testes automatizados.

---

## 🚀 Como Rodar o Projeto

### Pré-requisitos
- Java 17+
- Maven (ou usar o wrapper `mvnw` incluído no projeto)

### 1. Clone o repositório
```bash
git clone <url-do-repositorio>
cd Locadora-Games
```

### 2. Inicie a aplicação
```bash
.\mvnw spring-boot:run
```

A aplicação sobe em: `http://localhost:8080`

---

## 🗄️ Banco de Dados H2

O projeto usa o banco H2 em arquivo (os dados persistem entre execuções).

| Configuração | Valor |
|---|---|
| Console | http://localhost:8080/h2-console |
| JDBC URL | `jdbc:h2:file:./data/locadora` |
| Usuário | `admin` |
| Senha | `admin` |

> Para resetar o banco, delete os arquivos `data/locadora.mv.db` e `data/locadora.trace.db` e reinicie a aplicação.

---

## 👤 Usuário Padrão (criado automaticamente)

Na **primeira execução** com o banco vazio, a aplicação cria automaticamente um usuário administrador:

| Campo | Valor |
|---|---|
| Email | `admin@locadora.com` |
| Senha | `admin123` |
| Role | `ADMIN` |

> Essa mensagem aparece no console quando o admin é criado:
> ```
> === Admin criado: admin@locadora.com / admin123 ===
> ```

---

## 🔐 Como Autenticar

### 1. Faça login
```http
POST http://localhost:8080/login
Content-Type: application/json

{
  "email": "admin@locadora.com",
  "senha": "admin123"
}
```

### 2. Copie o token da resposta
```json
{
  "id": 1,
  "email": "admin@locadora.com",
  "token": "a3f9c2d1-7b4e-4f2a-9c8d-1e5f3a2b6c9d"
}
```

### 3. Use o token nas requisições
```http
GET http://localhost:8080/jogos
Authorization: a3f9c2d1-7b4e-4f2a-9c8d-1e5f3a2b6c9d
```

---

## 🛡️ Perfis de Acesso

| Role | GET | POST / PUT / DELETE |
|---|---|---|
| `ADMIN` | ✅ | ✅ |
| `USER` | ✅ | ❌ (403 Forbidden) |
| Sem token | ❌ (401 Unauthorized) | ❌ (401 Unauthorized) |

---

## 📋 Endpoints Disponíveis

### Públicos (sem token)
| Método | Rota | Descrição |
|---|---|---|
| POST | `/login` | Autenticar e obter token |

### Autenticados (requer token)
| Método | Rota | Descrição |
|---|---|---|
| GET | `/jogos` | Listar todos os jogos |
| GET | `/jogos/{id}` | Buscar jogo por ID |
| POST | `/jogos` | Criar jogo (ADMIN) |
| PUT | `/jogos/{id}` | Atualizar jogo (ADMIN) |
| DELETE | `/jogos/{id}` | Deletar jogo (ADMIN) |
| GET | `/clientes` | Listar clientes |
| POST | `/clientes` | Criar cliente (ADMIN) |
| GET | `/locacoes` | Listar locações |
| POST | `/locacoes` | Criar locação (ADMIN) |
| PUT | `/locacoes/{id}/devolucao` | Registrar devolução (ADMIN) |
| POST | `/usuarios` | Criar usuário (ADMIN) |

---

## 📖 Documentação Swagger

Com a aplicação rodando, acesse:

```
http://localhost:8080/swagger-ui/index.html
```

---

## 🧪 Rodando os Testes Automatizados

### Rodar todos os testes
```bash
.\mvnw test
```

### Rodar teste de uma vulnerabilidade específica
```bash
.\mvnw test -Dtest=SqlInjectionTest
.\mvnw test -Dtest=SenhaSeguraTest
.\mvnw test -Dtest=AutenticacaoTest
.\mvnw test -Dtest=ControleAcessoTest
.\mvnw test -Dtest=XssTest
.\mvnw test -Dtest=CommandInjectionTest
```

### Resultado esperado
```
Tests run: 20, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

---

## 🔍 Vulnerabilidades Corrigidas

| # | Vulnerabilidade | OWASP Top 10 |
|---|---|---|
| 1 | SQL Injection | A03 - Injection |
| 2 | Senha em Texto Plano | A02 - Cryptographic Failures |
| 3 | Acesso sem Autenticação | A01 - Broken Access Control |
| 4 | Controle de Acesso Inadequado | A01 - Broken Access Control |
| 5 | Stack Trace Exposto | A05 - Security Misconfiguration |
| 6 | Command Injection | A03 - Injection |
| 7 | XSS | A03 - Injection |

---

## 🛠️ Tecnologias Utilizadas

- Java 17
- Spring Boot 4.0.5
- Spring Data JPA
- Spring Security Crypto (BCrypt)
- H2 Database
- JUnit 5
- Springdoc OpenAPI (Swagger)
