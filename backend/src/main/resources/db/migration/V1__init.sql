CREATE TABLE users (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  name TEXT NOT NULL,
  email TEXT NOT NULL UNIQUE,
  password_hash TEXT NOT NULL,
  role TEXT NOT NULL,
  created_at TEXT NOT NULL
);

CREATE TABLE products (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  name TEXT NOT NULL,
  description TEXT NOT NULL,
  price NUMERIC NOT NULL,
  active INTEGER NOT NULL,
  created_at TEXT NOT NULL
);

CREATE TABLE payments (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  user_id INTEGER NOT NULL REFERENCES users(id),
  product_id INTEGER NOT NULL REFERENCES products(id),
  amount NUMERIC NOT NULL,
  status TEXT NOT NULL,
  mercado_pago_payment_id TEXT UNIQUE,
  qr_code TEXT,
  qr_code_base64 TEXT,
  payment_link TEXT,
  created_at TEXT NOT NULL,
  updated_at TEXT NOT NULL
);

CREATE TABLE orders (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  user_id INTEGER NOT NULL REFERENCES users(id),
  product_id INTEGER NOT NULL REFERENCES products(id),
  payment_id INTEGER NOT NULL REFERENCES payments(id),
  status TEXT NOT NULL,
  created_at TEXT NOT NULL
);

CREATE TABLE wallets (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  user_id INTEGER NOT NULL UNIQUE REFERENCES users(id),
  balance NUMERIC NOT NULL,
  updated_at TEXT NOT NULL
);

CREATE TABLE access_grants (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  user_id INTEGER NOT NULL REFERENCES users(id),
  product_id INTEGER NOT NULL REFERENCES products(id),
  payment_id INTEGER NOT NULL REFERENCES payments(id),
  granted_at TEXT NOT NULL,
  UNIQUE (user_id, product_id)
);

CREATE TABLE refresh_tokens (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  user_id INTEGER NOT NULL REFERENCES users(id),
  token TEXT NOT NULL UNIQUE,
  expires_at TEXT NOT NULL,
  revoked INTEGER NOT NULL
);

CREATE INDEX idx_payments_status ON payments(status);
CREATE INDEX idx_payments_mp_id ON payments(mercado_pago_payment_id);
CREATE INDEX idx_payments_user ON payments(user_id);
CREATE INDEX idx_orders_payment ON orders(payment_id);
CREATE INDEX idx_wallets_user ON wallets(user_id);
CREATE INDEX idx_access_grants_user ON access_grants(user_id);
CREATE INDEX idx_refresh_tokens_user ON refresh_tokens(user_id);
