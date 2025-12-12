package uz.home.database;

import org.mindrot.jbcrypt.BCrypt;
import uz.home.model.*;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class DatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:dorixona.db";
    private static DatabaseManager instance;

    private DatabaseManager() {
        initializeDatabase();
    }

    public static DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }
    
    public Connection getPublicConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    private void initializeDatabase() {
        try (Connection conn = getConnection()) {
            createTables(conn);
            createDefaultAdmin();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void createTables(Connection conn) throws SQLException {
        // Users table
        String createUsersTable = """
            CREATE TABLE IF NOT EXISTS users (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                username TEXT UNIQUE NOT NULL,
                password TEXT NOT NULL,
                role TEXT NOT NULL,
                full_name TEXT NOT NULL,
                email TEXT,
                phone TEXT
            )
        """;

        // Medicines table
        String createMedicinesTable = """
            CREATE TABLE IF NOT EXISTS medicines (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                category TEXT NOT NULL,
                manufacturer TEXT NOT NULL,
                price REAL NOT NULL,
                quantity INTEGER NOT NULL,
                expiry_date TEXT NOT NULL,
                description TEXT,
                barcode TEXT UNIQUE,
                requires_prescription BOOLEAN NOT NULL
            )
        """;

        // Customers table
        String createCustomersTable = """
            CREATE TABLE IF NOT EXISTS customers (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                ismi TEXT NOT NULL,
                familiyasi TEXT NOT NULL,
                telefon TEXT,
                manzil TEXT,
                jinsi TEXT
            )
        """;

        // Sales table
        String createSalesTable = """
            CREATE TABLE IF NOT EXISTS sales (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                customer_id INTEGER,
                medicine_id INTEGER NOT NULL,
                miqdori INTEGER NOT NULL,
                narxi REAL NOT NULL,
                umumiy_narx REAL NOT NULL,
                sotuv_vaqti TEXT NOT NULL,
                user_id INTEGER NOT NULL,
                FOREIGN KEY (customer_id) REFERENCES customers(id),
                FOREIGN KEY (medicine_id) REFERENCES medicines(id),
                FOREIGN KEY (user_id) REFERENCES users(id)
            )
        """;

        conn.createStatement().execute(createUsersTable);
        conn.createStatement().execute(createMedicinesTable);
        conn.createStatement().execute(createCustomersTable);
        conn.createStatement().execute(createSalesTable);
    }

    private void createDefaultAdmin() {
        try (Connection conn = getConnection()) {
            String checkAdmin = "SELECT COUNT(*) FROM users WHERE username = 'admin'";
            PreparedStatement stmt = conn.prepareStatement(checkAdmin);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next() && rs.getInt(1) == 0) {
                String hashedPassword = BCrypt.hashpw("admin", BCrypt.gensalt());
                String insertAdmin = "INSERT INTO users (username, password, role, full_name, email, phone) VALUES (?, ?, ?, ?, ?, ?)";
                PreparedStatement insertStmt = conn.prepareStatement(insertAdmin);
                insertStmt.setString(1, "admin");
                insertStmt.setString(2, hashedPassword);
                insertStmt.setString(3, "ADMIN");
                insertStmt.setString(4, "Administrator");
                insertStmt.setString(5, "admin@dorixona.uz");
                insertStmt.setString(6, "+998901234567");
                insertStmt.executeUpdate();
                
                // Test ma'lumotlarini qo'shish
                createSampleData();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void createSampleData() {
        try (Connection conn = getConnection()) {
            // Test dorilar qo'shish
            String checkMedicines = "SELECT COUNT(*) FROM medicines";
            PreparedStatement stmt = conn.prepareStatement(checkMedicines);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next() && rs.getInt(1) == 0) {
                String[] medicines = {
                    "INSERT INTO medicines (name, category, manufacturer, price, quantity, expiry_date, description, barcode, requires_prescription) VALUES ('Paracetamol', 'Og''riq qoldiruvchi', 'Pharmstandard', 5000, 100, '2025-12-31', 'Bosh og''rig''i va isitma uchun', '1234567890', 0)",
                    "INSERT INTO medicines (name, category, manufacturer, price, quantity, expiry_date, description, barcode, requires_prescription) VALUES ('Aspirin', 'Og''riq qoldiruvchi', 'Bayer', 8000, 80, '2025-11-30', 'Yurak kasalliklari profilaktikasi', '1234567891', 0)",
                    "INSERT INTO medicines (name, category, manufacturer, price, quantity, expiry_date, description, barcode, requires_prescription) VALUES ('Amoxicillin', 'Antibiotik', 'Sandoz', 15000, 50, '2025-10-15', 'Bakterial infeksiyalar uchun', '1234567892', 1)",
                    "INSERT INTO medicines (name, category, manufacturer, price, quantity, expiry_date, description, barcode, requires_prescription) VALUES ('Vitamin C', 'Vitamin', 'Solgar', 12000, 120, '2026-06-30', 'Immunitet uchun', '1234567893', 0)",
                    "INSERT INTO medicines (name, category, manufacturer, price, quantity, expiry_date, description, barcode, requires_prescription) VALUES ('Ibuprofen', 'Og''riq qoldiruvchi', 'Nurofen', 18000, 60, '2025-09-20', 'Yallig''lanishga qarshi', '1234567894', 0)"
                };
                
                for (String sql : medicines) {
                    conn.createStatement().execute(sql);
                }
                
                // Test mijozlar qo'shish
                String[] customers = {
                    "INSERT INTO customers (ismi, familiyasi, telefon, manzil, jinsi) VALUES ('Akmal', 'Karimov', '+998901234567', 'Toshkent sh., Yunusobod t.', 'Erkak')",
                    "INSERT INTO customers (ismi, familiyasi, telefon, manzil, jinsi) VALUES ('Malika', 'Abdullayeva', '+998901234568', 'Toshkent sh., Mirzo Ulug''bek t.', 'Ayol')",
                    "INSERT INTO customers (ismi, familiyasi, telefon, manzil, jinsi) VALUES ('Bobur', 'Rahimov', '+998901234569', 'Toshkent sh., Chilonzor t.', 'Erkak')",
                    "INSERT INTO customers (ismi, familiyasi, telefon, manzil, jinsi) VALUES ('Nodira', 'Toshmatova', '+998901234570', 'Toshkent sh., Shayxontohur t.', 'Ayol')"
                };
                
                for (String sql : customers) {
                    conn.createStatement().execute(sql);
                }
                
                // Test sotuvlar qo'shish (oxirgi 30 kun uchun)
                String[] sales = {
                    "INSERT INTO sales (customer_id, medicine_id, miqdori, narxi, umumiy_narx, sotuv_vaqti, user_id) VALUES (1, 1, 2, 5000, 10000, datetime('now', '-5 days'), 1)",
                    "INSERT INTO sales (customer_id, medicine_id, miqdori, narxi, umumiy_narx, sotuv_vaqti, user_id) VALUES (2, 2, 1, 8000, 8000, datetime('now', '-4 days'), 1)",
                    "INSERT INTO sales (customer_id, medicine_id, miqdori, narxi, umumiy_narx, sotuv_vaqti, user_id) VALUES (3, 3, 1, 15000, 15000, datetime('now', '-3 days'), 1)",
                    "INSERT INTO sales (customer_id, medicine_id, miqdori, narxi, umumiy_narx, sotuv_vaqti, user_id) VALUES (4, 4, 3, 12000, 36000, datetime('now', '-2 days'), 1)",
                    "INSERT INTO sales (customer_id, medicine_id, miqdori, narxi, umumiy_narx, sotuv_vaqti, user_id) VALUES (1, 5, 2, 18000, 36000, datetime('now', '-1 days'), 1)",
                    "INSERT INTO sales (customer_id, medicine_id, miqdori, narxi, umumiy_narx, sotuv_vaqti, user_id) VALUES (2, 1, 3, 5000, 15000, datetime('now'), 1)",
                    "INSERT INTO sales (customer_id, medicine_id, miqdori, narxi, umumiy_narx, sotuv_vaqti, user_id) VALUES (3, 2, 2, 8000, 16000, datetime('now', '-10 days'), 1)",
                    "INSERT INTO sales (customer_id, medicine_id, miqdori, narxi, umumiy_narx, sotuv_vaqti, user_id) VALUES (4, 4, 1, 12000, 12000, datetime('now', '-15 days'), 1)",
                    "INSERT INTO sales (customer_id, medicine_id, miqdori, narxi, umumiy_narx, sotuv_vaqti, user_id) VALUES (1, 1, 4, 5000, 20000, datetime('now', '-20 days'), 1)",
                    "INSERT INTO sales (customer_id, medicine_id, miqdori, narxi, umumiy_narx, sotuv_vaqti, user_id) VALUES (2, 3, 1, 15000, 15000, datetime('now', '-25 days'), 1)"
                };
                
                for (String sql : sales) {
                    conn.createStatement().execute(sql);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // User methods
    public User authenticateUser(String username, String password) {
        try (Connection conn = getConnection()) {
            String sql = "SELECT * FROM users WHERE username = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                String hashedPassword = rs.getString("password");
                if (BCrypt.checkpw(password, hashedPassword)) {
                    User user = new User();
                    user.setId(rs.getInt("id"));
                    user.setUsername(rs.getString("username"));
                    user.setRole(rs.getString("role"));
                    user.setFullName(rs.getString("full_name"));
                    user.setEmail(rs.getString("email"));
                    user.setPhone(rs.getString("phone"));
                    return user;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean addUser(User user) {
        try (Connection conn = getConnection()) {
            String sql = "INSERT INTO users (username, password, role, full_name, email, phone) VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, user.getUsername());
            stmt.setString(2, BCrypt.hashpw(user.getPassword(), BCrypt.gensalt()));
            stmt.setString(3, user.getRole());
            stmt.setString(4, user.getFullName());
            stmt.setString(5, user.getEmail());
            stmt.setString(6, user.getPhone());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        try (Connection conn = getConnection()) {
            String sql = "SELECT * FROM users";
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                User user = new User();
                user.setId(rs.getInt("id"));
                user.setUsername(rs.getString("username"));
                user.setRole(rs.getString("role"));
                user.setFullName(rs.getString("full_name"));
                user.setEmail(rs.getString("email"));
                user.setPhone(rs.getString("phone"));
                users.add(user);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return users;
    }

    // Medicine methods
    public boolean addMedicine(Medicine medicine) {
        try (Connection conn = getConnection()) {
            String sql = "INSERT INTO medicines (name, category, manufacturer, price, quantity, expiry_date, description, barcode, requires_prescription) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, medicine.getName());
            stmt.setString(2, medicine.getCategory());
            stmt.setString(3, medicine.getManufacturer());
            stmt.setDouble(4, medicine.getPrice());
            stmt.setInt(5, medicine.getQuantity());
            stmt.setString(6, medicine.getExpiryDate().toString());
            stmt.setString(7, medicine.getDescription());
            stmt.setString(8, medicine.getBarcode());
            stmt.setBoolean(9, medicine.isRequiresPrescription());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Medicine> getAllMedicines() {
        List<Medicine> medicines = new ArrayList<>();
        try (Connection conn = getConnection()) {
            String sql = "SELECT * FROM medicines";
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Medicine medicine = new Medicine();
                medicine.setId(rs.getInt("id"));
                medicine.setName(rs.getString("name"));
                medicine.setCategory(rs.getString("category"));
                medicine.setManufacturer(rs.getString("manufacturer"));
                medicine.setPrice(rs.getDouble("price"));
                medicine.setQuantity(rs.getInt("quantity"));
                medicine.setExpiryDate(LocalDate.parse(rs.getString("expiry_date")));
                medicine.setDescription(rs.getString("description"));
                medicine.setBarcode(rs.getString("barcode"));
                medicine.setRequiresPrescription(rs.getBoolean("requires_prescription"));
                medicines.add(medicine);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return medicines;
    }

    public boolean updateMedicine(Medicine medicine) {
        try (Connection conn = getConnection()) {
            String sql = "UPDATE medicines SET name=?, category=?, manufacturer=?, price=?, quantity=?, expiry_date=?, description=?, barcode=?, requires_prescription=? WHERE id=?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, medicine.getName());
            stmt.setString(2, medicine.getCategory());
            stmt.setString(3, medicine.getManufacturer());
            stmt.setDouble(4, medicine.getPrice());
            stmt.setInt(5, medicine.getQuantity());
            stmt.setString(6, medicine.getExpiryDate().toString());
            stmt.setString(7, medicine.getDescription());
            stmt.setString(8, medicine.getBarcode());
            stmt.setBoolean(9, medicine.isRequiresPrescription());
            stmt.setInt(10, medicine.getId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteMedicine(int id) {
        try (Connection conn = getConnection()) {
            String sql = "DELETE FROM medicines WHERE id=?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Customer methods
    public boolean addCustomer(Customer customer) {
        try (Connection conn = getConnection()) {
            String sql = "INSERT INTO customers (ismi, familiyasi, telefon, manzil, jinsi) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, customer.getIsmi());
            stmt.setString(2, customer.getFamiliyasi());
            stmt.setString(3, customer.getTelefon());
            stmt.setString(4, customer.getManzil());
            stmt.setString(5, customer.getJinsi());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Customer> getAllCustomers() {
        List<Customer> customers = new ArrayList<>();
        try (Connection conn = getConnection()) {
            String sql = "SELECT * FROM customers";
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Customer customer = new Customer();
                customer.setId(rs.getInt("id"));
                customer.setIsmi(rs.getString("ismi"));
                customer.setFamiliyasi(rs.getString("familiyasi"));
                customer.setTelefon(rs.getString("telefon"));
                customer.setManzil(rs.getString("manzil"));
                customer.setJinsi(rs.getString("jinsi"));
                customers.add(customer);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return customers;
    }

    // Sale methods
    public boolean addSale(Sale sale) {
        try (Connection conn = getConnection()) {
            // First update medicine quantity
            String updateMedicine = "UPDATE medicines SET quantity = quantity - ? WHERE id = ?";
            PreparedStatement updateStmt = conn.prepareStatement(updateMedicine);
            updateStmt.setInt(1, sale.getMiqdori());
            updateStmt.setInt(2, sale.getMedicineId());
            updateStmt.executeUpdate();

            // Then add sale record
            String sql = "INSERT INTO sales (customer_id, medicine_id, miqdori, narxi, umumiy_narx, sotuv_vaqti, user_id) VALUES (?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setObject(1, sale.getCustomerId() == 0 ? null : sale.getCustomerId());
            stmt.setInt(2, sale.getMedicineId());
            stmt.setInt(3, sale.getMiqdori());
            stmt.setDouble(4, sale.getNarxi());
            stmt.setDouble(5, sale.getUmumiyNarx());
            stmt.setString(6, sale.getSotuvVaqti().toString());
            stmt.setInt(7, sale.getUserId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Sale> getAllSales() {
        List<Sale> sales = new ArrayList<>();
        try (Connection conn = getConnection()) {
            String sql = """
                SELECT s.*, 
                       COALESCE(c.ismi || ' ' || c.familiyasi, 'Noma''lum mijoz') as customer_name,
                       m.name as medicine_name,
                       u.full_name as user_name
                FROM sales s
                LEFT JOIN customers c ON s.customer_id = c.id
                JOIN medicines m ON s.medicine_id = m.id
                JOIN users u ON s.user_id = u.id
                ORDER BY s.sotuv_vaqti DESC
            """;
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Sale sale = new Sale();
                sale.setId(rs.getInt("id"));
                sale.setCustomerId(rs.getInt("customer_id"));
                sale.setMedicineId(rs.getInt("medicine_id"));
                sale.setMiqdori(rs.getInt("miqdori"));
                sale.setNarxi(rs.getDouble("narxi"));
                sale.setUmumiyNarx(rs.getDouble("umumiy_narx"));
                sale.setSotuvVaqti(LocalDateTime.parse(rs.getString("sotuv_vaqti")));
                sale.setUserId(rs.getInt("user_id"));
                sale.setCustomerIsmi(rs.getString("customer_name"));
                sale.setMedicineNomi(rs.getString("medicine_name"));
                sale.setUserIsmi(rs.getString("user_name"));
                sales.add(sale);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return sales;
    }

    public List<Medicine> searchMedicines(String searchText) {
        List<Medicine> medicines = new ArrayList<>();
        try (Connection conn = getConnection()) {
            String sql = "SELECT * FROM medicines WHERE name LIKE ? OR category LIKE ? OR manufacturer LIKE ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            String searchPattern = "%" + searchText + "%";
            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);
            stmt.setString(3, searchPattern);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Medicine medicine = new Medicine();
                medicine.setId(rs.getInt("id"));
                medicine.setName(rs.getString("name"));
                medicine.setCategory(rs.getString("category"));
                medicine.setManufacturer(rs.getString("manufacturer"));
                medicine.setPrice(rs.getDouble("price"));
                medicine.setQuantity(rs.getInt("quantity"));
                medicine.setExpiryDate(LocalDate.parse(rs.getString("expiry_date")));
                medicine.setDescription(rs.getString("description"));
                medicine.setBarcode(rs.getString("barcode"));
                medicine.setRequiresPrescription(rs.getBoolean("requires_prescription"));
                medicines.add(medicine);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return medicines;
    }
}