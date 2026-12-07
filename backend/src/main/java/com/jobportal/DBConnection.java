
package com.jobportal;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL =
            "jdbc:mysql://localhost:3306/jobportal";

    private static final String USER = "root";

    // Keep your existing MySQL password here.

private static final String PASSWORD =
        System.getenv("JOBPORTAL_DB_PASSWORD");
    public static Connection getConnection() throws SQLException {

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException(
                "MySQL JDBC Driver not found!", e
            );
        }

        Connection con =
                DriverManager.getConnection(URL, USER, PASSWORD);

        System.out.println("Database Connected Successfully!");

        return con;
    }
}
