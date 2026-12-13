-- PostgreSQL: database and table for Push Notifications
-- Run:  psql -U postgres -c "CREATE DATABASE ecommerce;"
--       psql -U postgres -d ecommerce -f postgres.sql

CREATE TABLE IF NOT EXISTS push_notifications (
    id         SERIAL PRIMARY KEY,
    user_id    INTEGER      NOT NULL,
    title      VARCHAR(100) NOT NULL,
    message    TEXT         NOT NULL,
    type       VARCHAR(30)  NOT NULL CHECK (type IN ('ORDER_UPDATE', 'PROMOTION', 'CART_REMINDER', 'PRICE_DROP')),
    status     VARCHAR(20)  NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'SENT', 'READ')),
    created_at TIMESTAMP    NOT NULL DEFAULT NOW()
);

INSERT INTO push_notifications (user_id, title, message, type, status) VALUES
 (101, 'Order shipped',       'Your order #1021 is on the way and will arrive tomorrow.', 'ORDER_UPDATE',  'SENT'),
 (102, 'Winter sale',         'Up to 40% off on jackets this weekend only.',             'PROMOTION',     'PENDING'),
 (103, 'You forgot something','3 items are still waiting in your cart.',                 'CART_REMINDER', 'READ'),
 (101, 'Price drop',          'Wireless headphones from your wishlist are now 20% off.', 'PRICE_DROP',    'PENDING');
