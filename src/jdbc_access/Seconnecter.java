package jdbc_access;

import java.sql.*;

public class Seconnecter {

    private static final String URL = "jdbc:mysql://localhost:3306/testJDBC";
    private static final String USER = "root";  // default XAMPP user
    private static final String PASSWORD = "";  // default XAMPP password is empty

    // Method to get a connection
    public static Connection getConnection() throws Exception {
        Class.forName("com.mysql.cj.jdbc.Driver");
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // Test main method
    public static void main(String[] args) {
        try {
            Connection cxn = getConnection();
            System.out.println("Connected to XAMPP MySQL !!!!");
            cxn.close();
        } catch(Exception ex) {
            System.out.println("Erreur de connexion !! " + ex.getMessage());
        }
    }
}