
package com.jobportal;

import java.sql.Connection;
import java.sql.SQLException;

public class TestConnection {

    public static void main(String[] args) throws SQLException {

        Connection con = DBConnection.getConnection();

        if (con != null) {

            System.out.println("Java connected to MySQL!");

        } else {

            System.out.println("Connection not established.");

        }
    }
}
