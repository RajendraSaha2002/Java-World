// src/main/java/com/blockchain/db/DBConnection.java
package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    private static final String URL = "jdbc:postgresql://localhost:5432/blockchain_db";
    private static final String USER = "postgres";
    private static final String PASS = "sharma30@"; // <-- SET YOUR POSTGRES PASSWORD

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}