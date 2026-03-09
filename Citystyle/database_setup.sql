-- 1. Create Categories Table
CREATE TABLE IF NOT EXISTS categories (
    category_id SERIAL PRIMARY KEY,
    category_name VARCHAR(50) UNIQUE NOT NULL
);

-- Seed Required Categories
INSERT INTO categories (category_name) VALUES 
('Sneakers'), ('Loafers'), ('Heels'), ('Sandals'), ('Boots'), ('Kids')
ON CONFLICT (category_name) DO NOTHING;

-- 2. Create Users Table
CREATE TABLE IF NOT EXISTS users (
    user_id SERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(100) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    role VARCHAR(20) CHECK (role IN ('Cashier', 'Manager')) NOT NULL
);

-- Seed Default Users
INSERT INTO users (username, password, full_name, role) VALUES 
('admin', 'admin123', 'System Manager', 'Manager'),
('subanya', 'subanya2002', 'Subanya', 'Manager'),
('cashier1', 'cashier123', 'Supun', 'Cashier'),
('cashier2', 'cashier123', 'Kasun', 'Cashier'),
('cashier3', 'cashier123', 'Tharindu', 'Cashier'),
('cs', 'cscompany', 'CityStyle Staff', 'Cashier')
ON CONFLICT (username) DO UPDATE SET 
    full_name = EXCLUDED.full_name,
    password = EXCLUDED.password;

-- 3. Create Customers Table
CREATE TABLE IF NOT EXISTS customers (
    customer_id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    phone VARCHAR(20) UNIQUE NOT NULL,
    address TEXT,
    loyalty_points INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 4. Create Products Table
CREATE TABLE IF NOT EXISTS products (
    product_id SERIAL PRIMARY KEY,
    brand VARCHAR(100) NOT NULL,
    model VARCHAR(100) NOT NULL,
    category_id INT REFERENCES categories(category_id),
    price DECIMAL(10, 2) NOT NULL,
    discount DECIMAL(5, 2) DEFAULT 0.00
);

-- 5. Create Stock Items Table
CREATE TABLE IF NOT EXISTS stock_items (
    stock_id SERIAL PRIMARY KEY,
    product_id INT REFERENCES products(product_id) ON DELETE CASCADE,
    size VARCHAR(10) NOT NULL,
    color VARCHAR(30) NOT NULL,
    quantity INT NOT NULL DEFAULT 0,
    reorder_threshold INT DEFAULT 5
);

-- 6. Create Sales Table
CREATE TABLE IF NOT EXISTS sales (
    sale_id SERIAL PRIMARY KEY,
    user_id INT REFERENCES users(user_id),
    customer_id INT REFERENCES customers(customer_id),
    sale_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    total_amount DECIMAL(10, 2) NOT NULL,
    payment_method VARCHAR(20)
);

-- 7. Create Sale Items Table
CREATE TABLE IF NOT EXISTS sale_items (
    item_id SERIAL PRIMARY KEY,
    sale_id INT REFERENCES sales(sale_id),
    stock_id INT REFERENCES stock_items(stock_id),
    quantity INT NOT NULL,
    price_at_sale DECIMAL(10, 2) NOT NULL
);

-- 8. Create Returns Table
CREATE TABLE IF NOT EXISTS returns (
    return_id SERIAL PRIMARY KEY,
    sale_id INT REFERENCES sales(sale_id),
    stock_id INT REFERENCES stock_items(stock_id),
    quantity INT NOT NULL,
    reason TEXT,
    return_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    approved_by INT REFERENCES users(user_id)
);
-- 9. Create Suppliers Table
CREATE TABLE IF NOT EXISTS suppliers (
    supplier_id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    contact_person VARCHAR(100),
    phone VARCHAR(20),
    email VARCHAR(100),
    address TEXT
);

-- Seed Default Suppliers
INSERT INTO suppliers (name, contact_person, phone, email, address) VALUES 
('CityStyle Global', 'Mr. Perera', '0712345678', 'global@citystyle.com', 'Colombo 03'),
('Footwear Pro', 'Ms. Silva', '0777654321', 'pro@footwear.lk', 'Kandy')
ON CONFLICT DO NOTHING;
