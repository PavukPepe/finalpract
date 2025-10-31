-- Insert roles
INSERT INTO roles (name, description) VALUES
('ROLE_ADMIN', 'Administrator with full access'),
('ROLE_MANAGER', 'Manager with product and order management access'),
('ROLE_CUSTOMER', 'Customer with shopping access');

-- Insert users (password is 'password' encoded with BCrypt)
-- BCrypt hash for 'password': $2a$10$N9qo8uLOickgx2ZMRZoMeucwVF9rUO92xL.IXEpjVWEIxBbYw3gGy
INSERT INTO users (username, email, password, full_name, phone, enabled) VALUES
('admin', 'admin@dishshop.com', '$2a$10$oTAjw7GGVmte.thsX4FZIevuYlljyo2kIbRA5l/LivsQu6fe4p6vy', 'Admin User', '+1234567890', true),
('manager', 'manager@dishshop.com', '$2a$10$oTAjw7GGVmte.thsX4FZIevuYlljyo2kIbRA5l/LivsQu6fe4p6vy', 'Manager User', '+1234567891', true),
('customer1', 'customer1@example.com', '$2a$10$oTAjw7GGVmte.thsX4FZIevuYlljyo2kIbRA5l/LivsQu6fe4p6vy', 'John Doe', '+1234567892', true),
('customer2', 'customer2@example.com', '$2a$10$oTAjw7GGVmte.thsX4FZIevuYlljyo2kIbRA5l/LivsQu6fe4p6vy', 'Jane Smith', '+1234567893', true),
('customer3', 'customer3@example.com', '$2a$10$oTAjw7GGVmte.thsX4FZIevuYlljyo2kIbRA5l/LivsQu6fe4p6vy', 'Bob Johnson', '+1234567894', true);

-- Assign roles to users
INSERT INTO user_roles (user_id, role_id) VALUES
(1, 1), -- admin has ROLE_ADMIN
(2, 2), -- manager has ROLE_MANAGER
(3, 3), -- customer1 has ROLE_CUSTOMER
(4, 3), -- customer2 has ROLE_CUSTOMER
(5, 3); -- customer3 has ROLE_CUSTOMER

-- Insert categories
INSERT INTO categories (name, description) VALUES
('Plates', 'Various types of plates for dining'),
('Cups & Mugs', 'Cups, mugs, and drinking vessels'),
('Bowls', 'Bowls for soups, salads, and cereals'),
('Cookware', 'Pots, pans, and cooking utensils'),
('Cutlery', 'Forks, knives, spoons, and other utensils'),
('Glassware', 'Drinking glasses and stemware'),
('Serving Dishes', 'Platters, trays, and serving bowls'),
('Storage', 'Food storage containers and jars');

-- Insert materials
INSERT INTO materials (name, description) VALUES
('Ceramic', 'Durable ceramic material'),
('Porcelain', 'High-quality porcelain'),
('Glass', 'Transparent glass material'),
('Stainless Steel', 'Rust-resistant stainless steel'),
('Wood', 'Natural wood material'),
('Plastic', 'Food-grade plastic'),
('Cast Iron', 'Heavy-duty cast iron'),
('Aluminum', 'Lightweight aluminum');

-- Insert manufacturers
INSERT INTO manufacturers (name, country, description) VALUES
('Royal Doulton', 'United Kingdom', 'Premium British tableware manufacturer'),
('Corelle', 'USA', 'American dinnerware brand'),
('Villeroy & Boch', 'Germany', 'Luxury European ceramics'),
('Pyrex', 'USA', 'Glass cookware and bakeware'),
('Le Creuset', 'France', 'High-end cookware manufacturer'),
('IKEA', 'Sweden', 'Affordable home furnishings'),
('Luminarc', 'France', 'Quality glassware manufacturer'),
('Tefal', 'France', 'Cookware and kitchenware brand');

-- Insert products
INSERT INTO products (name, description, price, stock_quantity, image_url, category_id, material_id, manufacturer_id) VALUES
-- Plates
('Classic White Dinner Plate', 'Elegant white dinner plate, 10.5 inch diameter', 12.99, 50, '/images/plate1.jpg', 1, 2, 1),
('Modern Black Plate Set', 'Set of 6 modern black plates', 45.99, 30, '/images/plate2.jpg', 1, 1, 3),
('Rustic Stoneware Plate', 'Handcrafted rustic plate', 18.50, 25, '/images/plate3.jpg', 1, 1, 2),

-- Cups & Mugs
('Ceramic Coffee Mug', 'Classic ceramic mug, 12oz capacity', 8.99, 100, '/images/mug1.jpg', 2, 1, 6),
('Double Wall Glass Cup', 'Insulated double wall glass', 15.99, 40, '/images/cup1.jpg', 2, 3, 7),
('Porcelain Tea Cup Set', 'Delicate tea cup with saucer', 22.50, 35, '/images/teacup1.jpg', 2, 2, 1),

-- Bowls
('Soup Bowl', 'Deep ceramic soup bowl', 10.99, 60, '/images/bowl1.jpg', 3, 1, 2),
('Glass Salad Bowl', 'Large glass serving bowl', 19.99, 20, '/images/bowl2.jpg', 3, 3, 4),
('Mixing Bowl Set', 'Stainless steel mixing bowls, set of 3', 34.99, 15, '/images/bowl3.jpg', 3, 4, 8),

-- Cookware
('Cast Iron Skillet', 'Pre-seasoned 12-inch skillet', 49.99, 25, '/images/skillet1.jpg', 4, 7, 5),
('Non-Stick Frying Pan', 'Aluminum non-stick pan', 29.99, 40, '/images/pan1.jpg', 4, 8, 8),
('Stainless Steel Pot', '5-quart stainless steel pot with lid', 54.99, 20, '/images/pot1.jpg', 4, 4, 5),

-- Cutlery
('Stainless Steel Cutlery Set', '24-piece cutlery set', 39.99, 30, '/images/cutlery1.jpg', 5, 4, 6),
('Wooden Serving Spoons', 'Set of 3 wooden spoons', 12.99, 50, '/images/spoons1.jpg', 5, 5, 6),

-- Glassware
('Wine Glass Set', 'Set of 6 elegant wine glasses', 28.99, 25, '/images/wine1.jpg', 6, 3, 7),
('Water Tumbler Set', 'Set of 8 drinking glasses', 16.99, 45, '/images/tumbler1.jpg', 6, 3, 4),

-- Serving Dishes
('Porcelain Serving Platter', 'Large oval serving platter', 32.99, 18, '/images/platter1.jpg', 7, 2, 3),
('Wooden Serving Board', 'Bamboo serving and cutting board', 24.99, 30, '/images/board1.jpg', 7, 5, 6),

-- Storage
('Glass Storage Container Set', 'Set of 5 glass containers with lids', 29.99, 35, '/images/storage1.jpg', 8, 3, 4),
('Plastic Food Container', 'BPA-free plastic containers, set of 10', 19.99, 55, '/images/storage2.jpg', 8, 6, 6);

-- Insert orders
INSERT INTO orders (order_date, total_amount, status, user_id) VALUES
(CURRENT_TIMESTAMP - INTERVAL '10 days', 45.98, 'DELIVERED', 3),
(CURRENT_TIMESTAMP - INTERVAL '7 days', 87.97, 'SHIPPED', 4),
(CURRENT_TIMESTAMP - INTERVAL '3 days', 125.96, 'PROCESSING', 5),
(CURRENT_TIMESTAMP - INTERVAL '1 day', 62.98, 'PENDING', 3);

-- Insert order items
INSERT INTO order_items (quantity, price, order_id, product_id) VALUES
-- Order 1
(2, 12.99, 1, 1),
(1, 19.99, 1, 8),

-- Order 2
(1, 45.99, 2, 2),
(2, 8.99, 2, 4),
(1, 22.50, 2, 6),

-- Order 3
(1, 49.99, 3, 10),
(1, 54.99, 3, 12),
(1, 19.99, 3, 19),

-- Order 4
(1, 29.99, 4, 11),
(1, 32.99, 4, 17);

-- Insert reviews
INSERT INTO reviews (rating, comment, review_date, product_id, user_id) VALUES
(5, 'Excellent quality plate, highly recommended!', CURRENT_TIMESTAMP - INTERVAL '5 days', 1, 3),
(4, 'Good value for money, nice design.', CURRENT_TIMESTAMP - INTERVAL '4 days', 2, 4),
(5, 'Love this mug! Perfect size for my morning coffee.', CURRENT_TIMESTAMP - INTERVAL '3 days', 4, 5),
(4, 'Beautiful tea cup, very delicate.', CURRENT_TIMESTAMP - INTERVAL '2 days', 6, 4),
(5, 'Best cast iron skillet I have ever owned!', CURRENT_TIMESTAMP - INTERVAL '1 day', 10, 3),
(3, 'Decent bowls but a bit small for my needs.', CURRENT_TIMESTAMP - INTERVAL '6 hours', 8, 5);
