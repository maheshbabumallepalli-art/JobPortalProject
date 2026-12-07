
package com.jobportal;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
                          throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        String name = request.getParameter("name");
        String email = request.getParameter("email");
        String password = request.getParameter("password");

        String sql = "INSERT INTO users (name, email, password) VALUES (?, ?, ?)";

        try (
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            PrintWriter out = response.getWriter()
        ) {

                        ps.setString(1, name);
            ps.setString(2, email);

            String hashedPassword =
                    PasswordUtil.hashPassword(password);

            ps.setString(3, hashedPassword);

            int rows = ps.executeUpdate();

            System.out.println("Database: " + con.getCatalog());
            System.out.println("Auto Commit: " + con.getAutoCommit());
            System.out.println("Inserted Rows: " + rows);
            System.out.println("Registered Email: " + email);

            if (rows > 0) {
                out.println("<h2>Registration Successful!</h2>");
                out.println("<p>Welcome, " + name + "</p>");
                out.println("<p>Database: " + con.getCatalog() + "</p>");
                out.println("<p>Auto Commit: " + con.getAutoCommit() + "</p>");
                out.println("<p>Inserted Rows: " + rows + "</p>");
                out.println("<p>Registered Email: " + email + "</p>");
                out.println("<a href='login.html'>Go to Login</a>");
            }

        } catch (Exception e) {

            e.printStackTrace();

            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().println("<h2>Registration Failed!</h2>");
        }
    }
}

