package data;

import database.DatabaseManager;
import attributes.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class InventoryDAO {

    public List<Category> getAllCategories() {
        List<Category> list = new ArrayList<>();
        String sql = "SELECT * FROM categories";
        try (Connection conn = DatabaseManager.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Category(rs.getInt("category_id"), rs.getString("category_name")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public void addCategory(String name) {
        String sql = "INSERT INTO categories (category_name) VALUES (?) ON CONFLICT DO NOTHING";
        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<Product> getAllProducts() {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT p.*, c.category_name FROM products p JOIN categories c ON p.category_id = c.category_id";
        try (Connection conn = DatabaseManager.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Category cat = new Category(rs.getInt("category_id"), rs.getString("category_name"));
                Product p = new Product(rs.getInt("product_id"), rs.getString("brand"),
                        rs.getString("model"), cat, rs.getDouble("price"), rs.getDouble("discount"));
                p.getStockVariations().addAll(getStockForProduct(p.getId()));
                list.add(p);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<StockItem> getStockForProduct(int productId) {
        List<StockItem> list = new ArrayList<>();
        String sql = "SELECT * FROM stock_items WHERE product_id = ?";
        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, productId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new StockItem(rs.getInt("stock_id"), rs.getInt("product_id"),
                            rs.getString("size"), rs.getString("color"), rs.getInt("quantity"),
                            rs.getInt("reorder_threshold")));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public void addProduct(Product p, int initialSize, String initialColor, int initialQty) {
        String sqlProd = "INSERT INTO products (brand, model, category_id, price, discount) VALUES (?, ?, ?, ?, ?) RETURNING product_id";
        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sqlProd)) {
            pstmt.setString(1, p.getBrand());
            pstmt.setString(2, p.getModel());
            pstmt.setInt(3, p.getCategory().getId());
            pstmt.setDouble(4, p.getPrice());
            pstmt.setDouble(5, p.getDiscount());

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    int pid = rs.getInt(1);
                    addStockItem(pid, String.valueOf(initialSize), initialColor, initialQty, 5);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void addStockItem(int productId, String size, String color, int qty, int threshold) {
        String sql = "INSERT INTO stock_items (product_id, size, color, quantity, reorder_threshold) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, productId);
            pstmt.setString(2, size);
            pstmt.setString(3, color);
            pstmt.setInt(4, qty);
            pstmt.setInt(5, threshold);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<Product> searchProducts(String category, String brand, String size, String color, Double minPrice,
            Double maxPrice) {
        List<Product> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT DISTINCT p.*, c.category_name FROM products p JOIN categories c ON p.category_id = c.category_id LEFT JOIN stock_items s ON p.product_id = s.product_id WHERE 1=1");

        if (category != null && !category.isEmpty())
            sql.append(" AND c.category_name = ?");
        if (brand != null && !brand.isEmpty())
            sql.append(" AND p.brand ILIKE ?");
        if (size != null && !size.isEmpty())
            sql.append(" AND s.size = ?");
        if (color != null && !color.isEmpty())
            sql.append(" AND s.color ILIKE ?");
        if (minPrice != null)
            sql.append(" AND p.price >= ?");
        if (maxPrice != null)
            sql.append(" AND p.price <= ?");

        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            if (category != null && !category.isEmpty())
                pstmt.setString(idx++, category);
            if (brand != null && !brand.isEmpty())
                pstmt.setString(idx++, "%" + brand + "%");
            if (size != null && !size.isEmpty())
                pstmt.setString(idx++, size);
            if (color != null && !color.isEmpty())
                pstmt.setString(idx++, "%" + color + "%");
            if (minPrice != null)
                pstmt.setDouble(idx++, minPrice);
            if (maxPrice != null)
                pstmt.setDouble(idx++, maxPrice);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Category cat = new Category(rs.getInt("category_id"), rs.getString("category_name"));
                    Product p = new Product(rs.getInt("product_id"), rs.getString("brand"),
                            rs.getString("model"), cat, rs.getDouble("price"), rs.getDouble("discount"));
                    p.getStockVariations().addAll(getStockForProduct(p.getId()));
                    list.add(p);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean processSale(int userId, List<SaleItem> items, String paymentMethod, double total) {
        String saleSql = "INSERT INTO sales (user_id, total_amount, payment_method) VALUES (?, ?, ?) RETURNING sale_id";
        String itemSql = "INSERT INTO sale_items (sale_id, stock_id, quantity, price_at_sale) VALUES (?, ?, ?, ?)";
        String stockSql = "UPDATE stock_items SET quantity = quantity - ? WHERE stock_id = ?";

        Connection conn = null;
        try {
            conn = DatabaseManager.getConnection();
            conn.setAutoCommit(false);

            int saleId = 0;
            try (PreparedStatement pstmt = conn.prepareStatement(saleSql)) {
                pstmt.setInt(1, userId);
                pstmt.setDouble(2, total);
                pstmt.setString(3, paymentMethod);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next())
                        saleId = rs.getInt(1);
                }
            }

            try (PreparedStatement itemPstmt = conn.prepareStatement(itemSql);
                    PreparedStatement stockPstmt = conn.prepareStatement(stockSql)) {
                for (SaleItem item : items) {
                    // Record sale item
                    itemPstmt.setInt(1, saleId);
                    itemPstmt.setInt(2, item.getStockId());
                    itemPstmt.setInt(3, item.getQuantity());
                    itemPstmt.setDouble(4, item.getPrice());
                    itemPstmt.addBatch();

                    // Update stock
                    stockPstmt.setInt(1, item.getQuantity());
                    stockPstmt.setInt(2, item.getStockId());
                    stockPstmt.addBatch();
                }
                itemPstmt.executeBatch();
                stockPstmt.executeBatch();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            e.printStackTrace();
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public List<Object[]> getSaleHistory() {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT s.sale_id, s.sale_date, p.brand, p.model, si.size, si.color, sit.quantity, sit.price_at_sale, s.payment_method "
                +
                "FROM sales s " +
                "JOIN sale_items sit ON s.sale_id = sit.sale_id " +
                "JOIN stock_items si ON sit.stock_id = si.stock_id " +
                "JOIN products p ON si.product_id = p.product_id " +
                "ORDER BY s.sale_date DESC";
        try (Connection conn = DatabaseManager.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Object[] {
                        rs.getInt("sale_id"),
                        rs.getTimestamp("sale_date"),
                        rs.getString("brand") + " " + rs.getString("model"),
                        rs.getString("size"),
                        rs.getString("color"),
                        rs.getInt("quantity"),
                        rs.getDouble("price_at_sale"),
                        rs.getString("payment_method")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // MANAGER FUNCTIONS
    public void updateProductPrice(int productId, double newPrice) {
        String sql = "UPDATE products SET price = ? WHERE product_id = ?";
        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDouble(1, newPrice);
            pstmt.setInt(2, productId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void bulkUpdateDiscount(int categoryId, double discountPercent) {
        String sql = "UPDATE products SET discount = ? WHERE category_id = ?";
        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDouble(1, discountPercent);
            pstmt.setInt(2, categoryId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void adjustStock(int stockId, int newQty) {
        String sql = "UPDATE stock_items SET quantity = ? WHERE stock_id = ?";
        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, newQty);
            pstmt.setInt(2, stockId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateReorderThreshold(int stockId, int threshold) {
        String sql = "UPDATE stock_items SET reorder_threshold = ? WHERE stock_id = ?";
        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, threshold);
            pstmt.setInt(2, stockId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteProduct(int productId) {
        String sql = "DELETE FROM products WHERE product_id = ?";
        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, productId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void createDiscountRequestTable() {
        String sql = "CREATE TABLE IF NOT EXISTS discount_requests (" +
                "request_id SERIAL PRIMARY KEY, " +
                "stock_id INT REFERENCES stock_items(stock_id), " +
                "cashier_id INT REFERENCES users(user_id), " +
                "requested_discount DECIMAL, " +
                "message TEXT, " +
                "status VARCHAR(20) DEFAULT 'PENDING', " +
                "manager_id INT REFERENCES users(user_id), " +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)";
        try (Connection conn = DatabaseManager.getConnection();
                Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            // Ensure message column exists for existing tables
            try {
                stmt.execute("ALTER TABLE discount_requests ADD COLUMN IF NOT EXISTS message TEXT");
            } catch (SQLException ex) {
                // Ignore if column already exists or other issues
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void requestDiscount(int stockId, int cashierId, double discount, String message) {
        createDiscountRequestTable();
        String sql = "INSERT INTO discount_requests (stock_id, cashier_id, requested_discount, message) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, stockId);
            pstmt.setInt(2, cashierId);
            pstmt.setDouble(3, discount);
            pstmt.setString(4, message);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<Object[]> getPendingDiscountRequests() {
        createDiscountRequestTable();
        List<Object[]> requests = new ArrayList<>();
        String sql = "SELECT r.request_id, u.full_name, p.brand, p.model, si.size, si.color, r.requested_discount, r.message "
                +
                "FROM discount_requests r " +
                "JOIN users u ON r.cashier_id = u.user_id " +
                "JOIN stock_items si ON r.stock_id = si.stock_id " +
                "JOIN products p ON si.product_id = p.product_id " +
                "WHERE r.status = 'PENDING'";
        try (Connection conn = DatabaseManager.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                requests.add(new Object[] {
                        rs.getInt("request_id"),
                        rs.getString("full_name"),
                        rs.getString("brand") + " " + rs.getString("model"),
                        rs.getString("size") + "/" + rs.getString("color"),
                        rs.getDouble("requested_discount"),
                        rs.getString("message")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return requests;
    }

    public void approveDiscountRequest(int requestId, int managerId, String status) {
        String sql = "UPDATE discount_requests SET status = ?, manager_id = ? WHERE request_id = ?";
        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            pstmt.setInt(2, managerId);
            pstmt.setInt(3, requestId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public boolean processReturn(int saleId, int stockId, int qty, String reason, int managerId) {
        String sqlReturn = "INSERT INTO returns (sale_id, stock_id, quantity, reason, approved_by) VALUES (?, ?, ?, ?, ?)";
        String sqlStock = "UPDATE stock_items SET quantity = quantity + ? WHERE stock_id = ?";

        Connection conn = null;
        try {
            conn = DatabaseManager.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement pstmt = conn.prepareStatement(sqlReturn)) {
                pstmt.setInt(1, saleId);
                pstmt.setInt(2, stockId);
                pstmt.setInt(3, qty);
                pstmt.setString(4, reason);
                pstmt.setInt(5, managerId);
                pstmt.executeUpdate();
            }

            try (PreparedStatement pstmt = conn.prepareStatement(sqlStock)) {
                pstmt.setInt(1, qty);
                pstmt.setInt(2, stockId);
                pstmt.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            if (conn != null)
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                }
            e.printStackTrace();
            return false;
        } finally {
            if (conn != null)
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ex) {
                }
        }
    }

    public String checkDiscountApproval(int cashierId, int stockId) {
        String sql = "SELECT status, requested_discount FROM discount_requests WHERE cashier_id = ? AND stock_id = ? AND status != 'PROCESSED' ORDER BY created_at DESC LIMIT 1";
        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, cashierId);
            pstmt.setInt(2, stockId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    String status = rs.getString("status");
                    double disc = rs.getDouble("requested_discount");
                    if ("APPROVED".equalsIgnoreCase(status)) {
                        return "APPROVED:" + disc;
                    }
                    return status;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "NONE";
    }

    public void markRequestAsProcessed(int cashierId, int stockId) {
        String sql = "UPDATE discount_requests SET status = 'NOTIFIED' WHERE cashier_id = ? AND stock_id = ? AND (status = 'APPROVED' OR status = 'REJECTED')";
        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, cashierId);
            pstmt.setInt(2, stockId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void createReturnRequestsTable() {
        String sql = "CREATE TABLE IF NOT EXISTS return_requests (" +
                "request_id SERIAL PRIMARY KEY, " +
                "sale_id INT REFERENCES sales(sale_id), " +
                "stock_id INT REFERENCES stock_items(stock_id), " +
                "quantity INT, " +
                "reason TEXT, " +
                "cashier_id INT REFERENCES users(user_id), " +
                "status VARCHAR(20) DEFAULT 'PENDING', " +
                "manager_id INT REFERENCES users(user_id), " +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)";
        try (Connection conn = DatabaseManager.getConnection();
                Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void requestReturn(int saleId, int stockId, int qty, String reason, int cashierId) {
        createReturnRequestsTable();
        String sql = "INSERT INTO return_requests (sale_id, stock_id, quantity, reason, cashier_id) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, saleId);
            pstmt.setInt(2, stockId);
            pstmt.setInt(3, qty);
            pstmt.setString(4, reason);
            pstmt.setInt(5, cashierId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<Object[]> getPendingReturnRequests() {
        createReturnRequestsTable();
        List<Object[]> requests = new ArrayList<>();
        String sql = "SELECT r.request_id, u.full_name, r.sale_id, p.brand, p.model, si.size, si.color, r.quantity, r.reason "
                +
                "FROM return_requests r " +
                "JOIN users u ON r.cashier_id = u.user_id " +
                "JOIN stock_items si ON r.stock_id = si.stock_id " +
                "JOIN products p ON si.product_id = p.product_id " +
                "WHERE r.status = 'PENDING'";
        try (Connection conn = DatabaseManager.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                requests.add(new Object[] {
                        rs.getInt("request_id"),
                        rs.getString("full_name"),
                        rs.getInt("sale_id"),
                        rs.getString("brand") + " " + rs.getString("model"),
                        rs.getString("size") + "/" + rs.getString("color"),
                        rs.getInt("quantity"),
                        rs.getString("reason")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return requests;
    }

    public boolean approveReturnRequest(int requestId, int managerId, String status) {
        if ("REJECTED".equalsIgnoreCase(status)) {
            String sql = "UPDATE return_requests SET status = 'REJECTED', manager_id = ? WHERE request_id = ?";
            try (Connection conn = DatabaseManager.getConnection();
                    PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, managerId);
                pstmt.setInt(2, requestId);
                pstmt.executeUpdate();
                return true;
            } catch (SQLException e) {
                e.printStackTrace();
                return false;
            }
        }

        // For APPROVED, we actually process the return and mark the request
        String sqlGet = "SELECT * FROM return_requests WHERE request_id = ?";
        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sqlGet)) {
            pstmt.setInt(1, requestId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    int saleId = rs.getInt("sale_id");
                    int stockId = rs.getInt("stock_id");
                    int qty = rs.getInt("quantity");
                    String reason = rs.getString("reason");

                    if (processReturn(saleId, stockId, qty, reason, managerId)) {
                        String sqlUpdate = "UPDATE return_requests SET status = 'APPROVED', manager_id = ? WHERE request_id = ?";
                        try (PreparedStatement pstmtUp = conn.prepareStatement(sqlUpdate)) {
                            pstmtUp.setInt(1, managerId);
                            pstmtUp.setInt(2, requestId);
                            pstmtUp.executeUpdate();
                            return true;
                        }
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public void createSuppliersTable() {
        String sql = "CREATE TABLE IF NOT EXISTS suppliers (" +
                "supplier_id SERIAL PRIMARY KEY, " +
                "name VARCHAR(100) NOT NULL, " +
                "contact_person VARCHAR(100), " +
                "phone VARCHAR(20), " +
                "email VARCHAR(100), " +
                "address TEXT)";
        try (Connection conn = DatabaseManager.getConnection();
                Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<Supplier> getAllSuppliers() {
        createSuppliersTable();
        List<Supplier> list = new ArrayList<>();
        String sql = "SELECT * FROM suppliers ORDER BY name";
        try (Connection conn = DatabaseManager.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Supplier(
                        rs.getInt("supplier_id"),
                        rs.getString("name"),
                        rs.getString("contact_person"),
                        rs.getString("phone"),
                        rs.getString("email"),
                        rs.getString("address")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public void addSupplier(String name, String contact, String phone, String email, String address) {
        String sql = "INSERT INTO suppliers (name, contact_person, phone, email, address) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.setString(2, contact);
            pstmt.setString(3, phone);
            pstmt.setString(4, email);
            pstmt.setString(5, address);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteSupplier(int id) {
        String sql = "DELETE FROM suppliers WHERE supplier_id = ?";
        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
