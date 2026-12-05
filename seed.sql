-- iWish (Team C) 
-- Run after database.sql

-- INSERT INTO users (full_name, username, email) VALUES
--     ('Sara Ahmed',   'sara',   'sara@iwish.com'),
--     ('Omar Hassan',  'omar',   'omar@iwish.com'),
--     ('Mona Ali',     'mona',   'mona@iwish.com'),
--     ('Youssef Adel', 'youssef', 'youssef@iwish.com'),
--     ('Nour Khaled',  'nour',   'nour@iwish.com');
-- 
-- INSERT INTO products (name, description, price) VALUES
--     ('Wireless Headphones', 'Bluetooth over-ear headphones',   1500.00),
--     ('Smart Watch',         'Fitness tracking and heart rate', 3200.00),
--     ('Coffee Maker',        'Drip coffee maker, 1.2 L',         950.50),
--     ('Backpack',            'Laptop backpack, 15 inch',         600.00),
--     ('E-book Reader',       '6 inch screen, 8 GB storage',     4100.00);

INSERT INTO wishlist (user_id, product_id) VALUES
    (6, 1),
    (6, 3),
    (7, 2),
    (8, 4),
    (9, 5),
    (10, 1),
    (11, 2);