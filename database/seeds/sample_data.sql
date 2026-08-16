-- Optional local-development data. Run only after Flyway migrations and never against production.
INSERT INTO users (email, password_hash, display_name, default_currency, timezone) VALUES
('demo@example.com', '$PBKDF2$DEMO_HASH_REPLACE_BEFORE_LOGIN', 'Demo User', 'INR', 'Asia/Kolkata');

INSERT INTO categories (user_id, name, category_type, icon, color_hex, is_system_defined)
SELECT id, 'Side Project', 'INCOME', 'code', '#16A34A', FALSE FROM users WHERE email = 'demo@example.com'
UNION ALL
SELECT id, 'Coffee', 'EXPENSE', 'coffee', '#92400E', FALSE FROM users WHERE email = 'demo@example.com';

INSERT INTO financial_transactions (user_id, category_id, transaction_type, amount, currency_code, transaction_date, merchant_name, note, source, status)
SELECT u.id, c.id, 'INCOME', 5000.0000, 'INR', '2026-08-01', 'Portfolio Client', 'Sample income', 'MANUAL', 'POSTED'
FROM users u JOIN categories c ON c.user_id = u.id AND c.name = 'Side Project' WHERE u.email = 'demo@example.com'
UNION ALL
SELECT u.id, c.id, 'EXPENSE', 180.0000, 'INR', '2026-08-02', 'Coffee Shop', 'Sample expense', 'MANUAL', 'POSTED'
FROM users u JOIN categories c ON c.user_id = u.id AND c.name = 'Coffee' WHERE u.email = 'demo@example.com';
