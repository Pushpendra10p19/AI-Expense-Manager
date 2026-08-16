CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    email VARCHAR(254) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    display_name VARCHAR(100) NOT NULL,
    default_currency CHAR(3) NOT NULL DEFAULT 'INR',
    timezone VARCHAR(64) NOT NULL DEFAULT 'UTC',
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT uq_users_email UNIQUE (email),
    CONSTRAINT chk_users_status CHECK (status IN ('ACTIVE', 'DISABLED'))
);

CREATE TABLE categories (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NULL,
    parent_category_id BIGINT NULL,
    name VARCHAR(100) NOT NULL,
    category_type VARCHAR(10) NOT NULL,
    icon VARCHAR(50) NULL,
    color_hex CHAR(7) NULL,
    is_system_defined BOOLEAN NOT NULL DEFAULT FALSE,
    is_archived BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    category_owner_key BIGINT GENERATED ALWAYS AS (COALESCE(user_id, 0)) STORED,
    CONSTRAINT fk_categories_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_categories_parent FOREIGN KEY (parent_category_id) REFERENCES categories(id),
    CONSTRAINT uq_categories_owner_name_type UNIQUE (category_owner_key, name, category_type),
    CONSTRAINT chk_categories_type CHECK (category_type IN ('INCOME', 'EXPENSE')),
    CONSTRAINT chk_categories_owner CHECK ((is_system_defined = TRUE AND user_id IS NULL) OR (is_system_defined = FALSE AND user_id IS NOT NULL))
);

CREATE TABLE financial_transactions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    category_id BIGINT NOT NULL,
    transaction_type VARCHAR(10) NOT NULL,
    amount DECIMAL(19,4) NOT NULL,
    currency_code CHAR(3) NOT NULL,
    transaction_date DATE NOT NULL,
    merchant_name VARCHAR(150) NULL,
    note VARCHAR(1000) NULL,
    source VARCHAR(20) NOT NULL DEFAULT 'MANUAL',
    status VARCHAR(20) NOT NULL DEFAULT 'POSTED',
    created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_transactions_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_transactions_category FOREIGN KEY (category_id) REFERENCES categories(id),
    CONSTRAINT chk_transactions_type CHECK (transaction_type IN ('INCOME', 'EXPENSE')),
    CONSTRAINT chk_transactions_amount CHECK (amount > 0),
    CONSTRAINT chk_transactions_source CHECK (source IN ('MANUAL', 'AI_TEXT', 'IMPORT')),
    CONSTRAINT chk_transactions_status CHECK (status IN ('POSTED', 'PENDING', 'VOID')),
    INDEX idx_transactions_user_date (user_id, transaction_date DESC),
    INDEX idx_transactions_user_category_date (user_id, category_id, transaction_date DESC)
);

CREATE TABLE budgets (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    category_id BIGINT NOT NULL,
    budget_month DATE NOT NULL,
    amount_limit DECIMAL(19,4) NOT NULL,
    currency_code CHAR(3) NOT NULL,
    created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_budgets_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_budgets_category FOREIGN KEY (category_id) REFERENCES categories(id),
    CONSTRAINT uq_budgets_user_category_month UNIQUE (user_id, category_id, budget_month),
    CONSTRAINT chk_budgets_limit CHECK (amount_limit > 0),
    CONSTRAINT chk_budgets_month_start CHECK (DAYOFMONTH(budget_month) = 1),
    INDEX idx_budgets_user_month (user_id, budget_month)
);

CREATE TABLE ai_interactions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    interaction_type VARCHAR(30) NOT NULL,
    input_redacted TEXT NOT NULL,
    output_json JSON NULL,
    model_name VARCHAR(100) NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_ai_interactions_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT chk_ai_interactions_type CHECK (interaction_type IN ('PARSE_EXPENSE', 'CATEGORIZE', 'INSIGHT')),
    CONSTRAINT chk_ai_interactions_status CHECK (status IN ('SUCCESS', 'FAILED')),
    INDEX idx_ai_interactions_user_created (user_id, created_at DESC)
);

CREATE TABLE report_snapshots (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    report_type VARCHAR(30) NOT NULL,
    period_start DATE NOT NULL,
    period_end DATE NOT NULL,
    payload_json JSON NOT NULL,
    generated_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_report_snapshots_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT chk_report_snapshots_type CHECK (report_type IN ('CASH_FLOW', 'CATEGORY_SPENDING', 'BUDGET_PROGRESS')),
    CONSTRAINT chk_report_snapshots_period CHECK (period_start <= period_end),
    INDEX idx_report_snapshots_user_type_period (user_id, report_type, period_start, period_end)
);

CREATE TABLE audit_logs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NULL,
    entity_type VARCHAR(50) NOT NULL,
    entity_id BIGINT NOT NULL,
    action VARCHAR(50) NOT NULL,
    old_value JSON NULL,
    new_value JSON NULL,
    created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_audit_logs_user FOREIGN KEY (user_id) REFERENCES users(id),
    INDEX idx_audit_logs_entity (entity_type, entity_id, created_at DESC)
);
