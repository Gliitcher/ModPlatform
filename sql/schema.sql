CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    login VARCHAR(64) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    role VARCHAR(16) NOT NULL CHECK (role IN ('CUSTOMER','DEVELOPER','ADMIN')),
    registration_date DATE NOT NULL DEFAULT CURRENT_DATE
);

CREATE TABLE customers (
    user_id BIGINT PRIMARY KEY REFERENCES users(id) ON DELETE CASCADE,
    rating NUMERIC(3,2) NOT NULL DEFAULT 0 CHECK (rating BETWEEN 0 AND 5),
    balance NUMERIC(12,2) NOT NULL DEFAULT 0 CHECK (balance >= 0)
);

CREATE TABLE developers (
    user_id BIGINT PRIMARY KEY REFERENCES users(id) ON DELETE CASCADE,
    rating NUMERIC(3,2) NOT NULL DEFAULT 0 CHECK (rating BETWEEN 0 AND 5),
    specialization VARCHAR(128),
    portfolio TEXT,
    rate NUMERIC(12,2) NOT NULL DEFAULT 0 CHECK (rate >= 0)
);

CREATE TABLE admins (
    user_id BIGINT PRIMARY KEY REFERENCES users(id) ON DELETE CASCADE,
    access_level INT NOT NULL DEFAULT 0 CHECK (access_level BETWEEN 0 AND 10)
);

CREATE TABLE skills (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(64) NOT NULL UNIQUE
);

CREATE TABLE developer_skills (
    developer_id BIGINT NOT NULL REFERENCES developers(user_id) ON DELETE CASCADE,
    skill_id BIGINT NOT NULL REFERENCES skills(id) ON DELETE CASCADE,
    level INT NOT NULL DEFAULT 1 CHECK (level BETWEEN 1 AND 5),
    PRIMARY KEY (developer_id, skill_id)
);

CREATE TABLE orders (
    id BIGSERIAL PRIMARY KEY,
    customer_id BIGINT NOT NULL REFERENCES customers(user_id),
    developer_id BIGINT REFERENCES developers(user_id),
    game VARCHAR(128) NOT NULL,
    description TEXT,
    budget NUMERIC(12,2) NOT NULL CHECK (budget > 0),
    deadline DATE,
    status VARCHAR(16) NOT NULL DEFAULT 'CREATED'
        CHECK (status IN ('CREATED','PUBLISHED','IN_PROGRESS','DELIVERED','ACCEPTED','COMPLETED','CANCELLED')),
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE responses (
    id BIGSERIAL PRIMARY KEY,
    order_id BIGINT NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
    developer_id BIGINT NOT NULL REFERENCES developers(user_id),
    message TEXT,
    proposed_price NUMERIC(12,2) CHECK (proposed_price > 0),
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE deals (
    id BIGSERIAL PRIMARY KEY,
    order_id BIGINT NOT NULL UNIQUE REFERENCES orders(id) ON DELETE CASCADE,
    amount NUMERIC(12,2) NOT NULL CHECK (amount > 0),
    escrow_status VARCHAR(16) NOT NULL DEFAULT 'HELD'
        CHECK (escrow_status IN ('HELD','RELEASED','REFUNDED')),
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    completed_at TIMESTAMP
);

CREATE TABLE reviews (
    id BIGSERIAL PRIMARY KEY,
    deal_id BIGINT NOT NULL UNIQUE REFERENCES deals(id) ON DELETE CASCADE,
    author_id BIGINT NOT NULL REFERENCES users(id),
    rating INT NOT NULL CHECK (rating BETWEEN 1 AND 5),
    text TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE mods (
    id BIGSERIAL PRIMARY KEY,
    order_id BIGINT NOT NULL UNIQUE REFERENCES orders(id) ON DELETE CASCADE,
    file_link TEXT NOT NULL,
    version VARCHAR(32) NOT NULL,
    uploaded_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE notifications (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    text TEXT NOT NULL,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);