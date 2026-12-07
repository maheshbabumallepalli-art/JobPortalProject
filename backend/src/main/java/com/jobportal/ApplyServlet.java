
package com.jobportal;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/apply")
public class ApplyServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
                          throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect("login.html");
            return;
        }

        int userId = (Integer) session.getAttribute("userId");
        int jobId = Integer.parseInt(request.getParameter("jobId"));

        String checkSql =
            "SELECT id FROM applications WHERE user_id = ? AND job_id = ?";

        String insertSql =
            "INSERT INTO applications (user_id, job_id) VALUES (?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            // Check whether this user already applied for this job
            try (PreparedStatement checkPs =
                    con.prepareStatement(checkSql)) {

                checkPs.setInt(1, userId);
                checkPs.setInt(2, jobId);

                try (ResultSet rs = checkPs.executeQuery()) {

                    if (rs.next()) {
                        response.sendRedirect("jobs?message=already");
                        return;
                    }
                }
            }

            // Insert application if no previous application exists
            try (PreparedStatement insertPs =
                    con.prepareStatement(insertSql)) {

                insertPs.setInt(1, userId);
                insertPs.setInt(2, jobId);

                int rows = insertPs.executeUpdate();

                if (rows > 0) {
                    response.sendRedirect("jobs?message=success");
                } else {
                    response.sendRedirect("jobs?message=failed");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("jobs?message=failed");
        }
    }
}
