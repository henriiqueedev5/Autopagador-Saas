# Autopagador SaaS

Plataforma completa de autopagamento com PIX e cartão, pronta para produção, separando backend e frontend, com segurança, logs estruturados, controle de acesso e automação de liberação de produto.

## 📦 Estrutura do projeto

```
backend/   # Spring Boot + PostgreSQL + JWT + Flyway
frontend/  # React + Vite + Tailwind
postman/   # Coleção de exemplos
```

## ✅ Pré-requisitos

- Java 17
- Maven
- Node.js 18+
- PostgreSQL 14+

## ⚙️ Backend (Spring Boot)

### 1) Configuração

Crie um banco e usuário no PostgreSQL:

```sql
CREATE DATABASE autopagador;
CREATE USER autopagador WITH PASSWORD 'autopagador';
GRANT ALL PRIVILEGES ON DATABASE autopagador TO autopagador;
```

Copie o arquivo de ambiente:

```bash
cp backend/.env.example backend/.env
```

Exportar variáveis no shell antes de rodar:

```bash
set -a && source backend/.env && set +a
```

### 2) Rodar

```bash
cd backend
mvn spring-boot:run
```

### 3) Principais endpoints

- `POST /api/auth/register` → cadastro
- `POST /api/auth/login` → login
- `POST /api/auth/refresh?refreshToken=...`
- `GET /api/products/public`
- `POST /api/payments`
- `POST /api/webhooks/payments`

## 💻 Frontend (React + Vite)

### 1) Configuração

```bash
cp frontend/.env.example frontend/.env
```

### 2) Rodar

```bash
cd frontend
npm install
npm run dev
```

Acesse: `http://localhost:5173`

## 🔐 Segurança

- JWT com refresh token
- BCrypt para senhas
- CSRF desabilitado para API
- CORS configurado por variável
- Headers de segurança
- Rate limit básico por IP
- Webhook com assinatura HMAC SHA-256

## 🧾 Webhook de pagamento

Assinatura esperada:

```
X-Webhook-Signature: hmac_sha256(externalId:STATUS)
```

Use o segredo definido em `WEBHOOK_SECRET`.

## 📬 Postman

Importe a coleção em `postman/Autopagador.postman_collection.json`.

## 🧪 Dados de exemplo

O primeiro usuário registrado vira ADMIN automaticamente. Use esse acesso para criar produtos em `/api/admin/products`.

## 📄 Migrations

As migrações estão em `backend/src/main/resources/db/migration`.

## 🔎 Observações

- Logs estruturados em JSON via Logback.
- O QR Code PIX é gerado no backend e entregue em Base64.
