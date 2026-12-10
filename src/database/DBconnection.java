package database;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import javax.swing.JOptionPane;

/**
 * Database connection utility class for MySQL.
 * Reads settings from config.properties file.
 * 
 * @author Red
 */
public class DBconnection {

    private static String URL = "jdbc:mysql://localhost:3306/laundry_shop";
    private static String USER = "root";
    private static String PASSWORD = "";

    static {
        loadConfig();
    }

    private static void loadConfig() {
        try {
            Properties props = new Properties();
            
            // Try loading from project root (for running from IDE or bat file)
            File configFile = new File("config.properties");
            if (!configFile.exists()) {
                // Try parent directory
                configFile = new File("../config.properties");
            }
            
            if (configFile.exists()) {
                InputStream input = new FileInputStream(configFile);
                props.load(input);
                input.close();

                URL = props.getProperty("db.url", URL);
                USER = props.getProperty("db.user", USER);
                PASSWORD = props.getProperty("db.password", PASSWORD);
            }
        } catch (Exception e) {
            // Use default values if config file can't be read
            System.out.println("Warning: Could not load config.properties, using defaults.");
        }
    }

    public static Connection getConnection() {
        Connection conn = null;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            conn = DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException e) {
            JOptionPane.showMessageDialog(null, "MySQL Driver not found!\n" + e.getMessage());
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Database connection failed!\n" + e.getMessage());
        }
        return conn;
    }
}
