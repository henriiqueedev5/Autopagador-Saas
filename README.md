# Autopagador SaaS (Mercado Pago PIX)

Plataforma completa de autopagamento com PIX via Mercado Pago, pronta para produção, separando backend e frontend, com segurança, logs estruturados, controle de acesso e automação de liberação de produto.

## 📦 Estrutura do projeto

```
backend/   # Spring Boot + SQLite + JWT + Mercado Pago SDK
frontend/  # React + Vite + Tailwind
postman/   # Coleção de exemplos
```

## ✅ Pré-requisitos

- Java 17
- Maven
- Node.js 18+
- SQLite
- Conta Mercado Pago (Access Token de produção ou sandbox)

## ⚙️ Backend (Spring Boot)

### 1) Variáveis de ambiente

```bash
cp backend/.env.example backend/.env
set -a && source backend/.env && set +a
```

Variáveis principais:
- `MERCADO_PAGO_ACCESS_TOKEN` (obrigatório)
- `MERCADO_PAGO_WEBHOOK_SECRET` (obrigatório)
- `MERCADO_PAGO_NOTIFICATION_URL` (URL pública do webhook)
- `JWT_SECRET`
- `DATABASE_URL` (SQLite)

### 2) Rodar

```bash
cd backend
mvn spring-boot:run
```

### 3) Configurar Webhook no Mercado Pago

1. Acesse **Configurações → Webhooks** no painel Mercado Pago.
2. Informe a URL pública: `https://seu-dominio.com/api/webhook/mercadopago`.
3. Selecione o evento **payment**.
4. Copie o segredo gerado e preencha em `MERCADO_PAGO_WEBHOOK_SECRET`.

## 💻 Frontend (React + Vite)

```bash
cp frontend/.env.example frontend/.env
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
- Webhook com assinatura HMAC SHA-256 (`x-signature`)

## 💳 Débito automático com saldo interno

Você pode carregar saldo interno do usuário e quitar automaticamente uma lista de cobranças pendentes.  
Fluxo:

1. Admin adiciona saldo via `/api/admin/wallets/{userId}/credit`.
2. Usuário envia lista de pagamentos pendentes para `/api/payments/auto-debit`.
3. O sistema aprova o máximo possível de cobranças até acabar o saldo.

## 🧾 Fluxo de pagamento Mercado Pago

1. Cliente cria cobrança PIX.
2. Backend cria pagamento via SDK Mercado Pago.
3. Retorna QR Code (Base64 + copia/cola) e link de pagamento.
4. Mercado Pago envia webhook ao confirmar.
5. Backend valida assinatura, consulta pagamento e atualiza status.
6. Acesso ao produto é liberado automaticamente em `APPROVED`.

## 📬 Postman

Importe a coleção em `postman/Autopagador.postman_collection.json`.

## 🧪 Dados de exemplo

O primeiro usuário registrado vira ADMIN automaticamente. Use esse acesso para criar produtos em `/api/admin/products`.

## 📄 Migrations

As migrações estão em `backend/src/main/resources/db/migration`.

## 🔎 Observações

- Logs estruturados em JSON via Logback.
- O frontend faz polling simples para atualização de status.
