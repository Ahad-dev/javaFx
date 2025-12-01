package com.example;

import java.sql.*;

public class DatabaseManager {
    
    // Database connection parameters
    private static final String DB_URL = "jdbc:postgresql://localhost:5432/assessment";
    private static final String DB_USER = "postgres";
    private static final String DB_PASSWORD = "123";
    
    private static Connection connection = null;
    
    // Get database connection
    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                Class.forName("org.postgresql.Driver");
                connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
                System.out.println("Database connected successfully!");
            } catch (ClassNotFoundException e) {
                System.err.println("PostgreSQL Driver not found!");
                e.printStackTrace();
                throw new SQLException("Driver not found");
            }
        }
        return connection;
    }
    
    // Close database connection
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Database connection closed.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    // REGISTER NEW USER
    public static boolean registerUser(String firstName, String lastName, String email, String password,
                                      String areaCode, String phoneNumber, String companyName,
                                      String streetAddress, String streetAddress2, String city,
                                      String state, String postalCode, String country) {
        Connection conn = null;
        try {
            conn = getConnection();
            conn.setAutoCommit(false);
            
            // 1. Insert user
            String userSql = "INSERT INTO users (first_name, last_name, email, password) VALUES (?, ?, ?, ?) RETURNING user_id";
            PreparedStatement userStmt = conn.prepareStatement(userSql);
            userStmt.setString(1, firstName);
            userStmt.setString(2, lastName);
            userStmt.setString(3, email);
            userStmt.setString(4, password);
            
            ResultSet rs = userStmt.executeQuery();
            int userId = 0;
            if (rs.next()) {
                userId = rs.getInt("user_id");
            }
            rs.close();
            userStmt.close();
            
            // 2. Insert work phone
            if (areaCode != null && !areaCode.isEmpty() && phoneNumber != null && !phoneNumber.isEmpty()) {
                String phoneSql = "INSERT INTO work_phones (user_id, area_code, phone_number) VALUES (?, ?, ?)";
                PreparedStatement phoneStmt = conn.prepareStatement(phoneSql);
                phoneStmt.setInt(1, userId);
                phoneStmt.setString(2, areaCode);
                phoneStmt.setString(3, phoneNumber);
                phoneStmt.executeUpdate();
                phoneStmt.close();
            }
            
            // 3. Insert company
            int companyId = 0;
            if (companyName != null && !companyName.isEmpty()) {
                String companySql = "INSERT INTO companies (user_id, company_name) VALUES (?, ?) RETURNING company_id";
                PreparedStatement companyStmt = conn.prepareStatement(companySql);
                companyStmt.setInt(1, userId);
                companyStmt.setString(2, companyName);
                
                ResultSet companyRs = companyStmt.executeQuery();
                if (companyRs.next()) {
                    companyId = companyRs.getInt("company_id");
                }
                companyRs.close();
                companyStmt.close();
                
                // 4. Insert company address
                if (companyId > 0) {
                    String addressSql = "INSERT INTO company_addresses (company_id, street_address, street_address_line2, city, state_province, postal_zip_code, country) VALUES (?, ?, ?, ?, ?, ?, ?)";
                    PreparedStatement addressStmt = conn.prepareStatement(addressSql);
                    addressStmt.setInt(1, companyId);
                    addressStmt.setString(2, streetAddress);
                    addressStmt.setString(3, streetAddress2);
                    addressStmt.setString(4, city);
                    addressStmt.setString(5, state);
                    addressStmt.setString(6, postalCode);
                    addressStmt.setString(7, country);
                    addressStmt.executeUpdate();
                    addressStmt.close();
                }
            }
            
            conn.commit(); 
            System.out.println("User registered successfully with ID: " + userId);
            return true;
            
        } catch (SQLException e) {
            System.err.println("Error during registration: " + e.getMessage());
            e.printStackTrace();
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }
    
    // LOGIN USER
    public static User loginUser(String email, String password) {
        try {
            Connection conn = getConnection();
            String sql = "SELECT user_id, first_name, last_name, email, password FROM users WHERE email = ? AND is_active = TRUE";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, email);
            
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                String dbPassword = rs.getString("password");
                if (password.equals(dbPassword)) {
                    // Update last login
                    updateLastLogin(rs.getInt("user_id"));
                    
                    User user = new User(
                        rs.getInt("user_id"),
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        rs.getString("email")
                    );
                    
                    rs.close();
                    stmt.close();
                    
                    System.out.println("Login successful for user: " + email);
                    return user;
                }
            }
            
            rs.close();
            stmt.close();
            System.out.println("Login failed for user: " + email);
            return null;
            
        } catch (SQLException e) {
            System.err.println("Error during login: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    
    // UPDATE LAST LOGIN TIME
    private static void updateLastLogin(int userId) {
        try {
            Connection conn = getConnection();
            String sql = "UPDATE users SET last_login = CURRENT_TIMESTAMP WHERE user_id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);
            stmt.executeUpdate();
            stmt.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    // GET USER PROFILE WITH ALL INFORMATION
    public static User getUserProfile(int userId) {
        try {
            Connection conn = getConnection();
            String sql = "SELECT u.user_id, u.first_name, u.last_name, u.email, " +
                        "wp.area_code, wp.phone_number, " +
                        "c.company_name, " +
                        "ca.street_address, ca.street_address_line2, ca.city, ca.state_province, ca.postal_zip_code, ca.country " +
                        "FROM users u " +
                        "LEFT JOIN work_phones wp ON u.user_id = wp.user_id " +
                        "LEFT JOIN companies c ON u.user_id = c.user_id " +
                        "LEFT JOIN company_addresses ca ON c.company_id = ca.company_id " +
                        "WHERE u.user_id = ?";
            
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);
            
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                User user = new User();
                user.setUserId(rs.getInt("user_id"));
                user.setFirstName(rs.getString("first_name"));
                user.setLastName(rs.getString("last_name"));
                user.setEmail(rs.getString("email"));
                user.setAreaCode(rs.getString("area_code"));
                user.setPhoneNumber(rs.getString("phone_number"));
                user.setCompanyName(rs.getString("company_name"));
                user.setStreetAddress(rs.getString("street_address"));
                user.setStreetAddress2(rs.getString("street_address_line2"));
                user.setCity(rs.getString("city"));
                user.setState(rs.getString("state_province"));
                user.setPostalCode(rs.getString("postal_zip_code"));
                user.setCountry(rs.getString("country"));
                
                rs.close();
                stmt.close();
                return user;
            }
            
            rs.close();
            stmt.close();
            return null;
            
        } catch (SQLException e) {
            System.err.println("Error fetching user profile: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    
    // CHECK IF EMAIL ALREADY EXISTS
    public static boolean emailExists(String email) {
        try {
            Connection conn = getConnection();
            String sql = "SELECT COUNT(*) as count FROM users WHERE email = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, email);
            
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                int count = rs.getInt("count");
                rs.close();
                stmt.close();
                return count > 0;
            }
            
            rs.close();
            stmt.close();
            return false;
            
        } catch (SQLException e) {
            System.err.println("Error checking email: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}
