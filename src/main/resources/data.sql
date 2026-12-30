INSERT INTO categories (id, name)
SELECT 1, 'FOOTWEAR'
    WHERE NOT EXISTS (SELECT 1 FROM categories WHERE id = 1);

-- Categories (5 danh mục)
MERGE INTO categories (id, name) KEY (id) VALUES (1, 'FOOTWEAR');
MERGE INTO categories (id, name) KEY (id) VALUES (2, 'APPAREL');
MERGE INTO categories (id, name) KEY (id) VALUES (3, 'ACCESSORIES');
MERGE INTO categories (id, name) KEY (id) VALUES (4, 'ELECTRONICS');
MERGE INTO categories (id, name) KEY (id) VALUES (5, 'SPORTS');

-- Products (15 sản phẩm trải đều các danh mục, có cả giá 0 và giá cao)
MERGE INTO products (id, name, price, category_id, version) KEY (id) VALUES (1,  'Running Shoe Pro',        120.00, 1, 0);
MERGE INTO products (id, name, price, category_id, version) KEY (id) VALUES (2,  'Court Sneaker Low',        85.50, 1, 0);
MERGE INTO products (id, name, price, category_id, version) KEY (id) VALUES (3,  'Trail Boot GTX',          165.00, 1, 0);
MERGE INTO products (id, name, price, category_id, version) KEY (id) VALUES (4,  'Sample Sock Pack',          0.00, 3, 0);
MERGE INTO products (id, name, price, category_id, version) KEY (id) VALUES (5,  'Basic Cotton Tee',         19.99, 2, 0);
MERGE INTO products (id, name, price, category_id, version) KEY (id) VALUES (6,  'Windbreaker Jacket',       64.00, 2, 0);
MERGE INTO products (id, name, price, category_id, version) KEY (id) VALUES (7,  'Training Shorts',          29.50, 2, 0);
MERGE INTO products (id, name, price, category_id, version) KEY (id) VALUES (8,  'Gym Duffel Bag',           45.00, 3, 0);
MERGE INTO products (id, name, price, category_id, version) KEY (id) VALUES (9,  'Sports Cap',               15.00, 3, 0);
MERGE INTO products (id, name, price, category_id, version) KEY (id) VALUES (10, 'Smart Watch Lite',        199.00, 4, 0);
MERGE INTO products (id, name, price, category_id, version) KEY (id) VALUES (11, 'Wireless Earbuds',         79.00, 4, 0);
MERGE INTO products (id, name, price, category_id, version) KEY (id) VALUES (12, 'Power Bank 20000mAh',      39.00, 4, 0);
MERGE INTO products (id, name, price, category_id, version) KEY (id) VALUES (13, 'Yoga Mat 8mm',             24.50, 5, 0);
MERGE INTO products (id, name, price, category_id, version) KEY (id) VALUES (14, 'Resistance Bands Set',     18.00, 5, 0);
MERGE INTO products (id, name, price, category_id, version) KEY (id) VALUES (15, 'Insulated Bottle 1L',      22.00, 5, 0);

-- Synchronize identity generators after seeding
ALTER TABLE categories
    ALTER COLUMN id RESTART WITH 6;

ALTER TABLE products
    ALTER COLUMN id RESTART WITH 16;