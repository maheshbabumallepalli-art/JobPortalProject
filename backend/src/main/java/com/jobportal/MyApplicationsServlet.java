
package com.jobportal;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/my-applications")
public class MyApplicationsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
                         throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect("login.html");
            return;
        }

        int userId = (Integer) session.getAttribute("userId");

        response.setContentType("text/html;charset=UTF-8");

        String sql =
            "SELECT jobs.title, jobs.company, jobs.location, " +
            "applications.application_date, applications.status " +
            "FROM applications " +
            "JOIN jobs ON applications.job_id = jobs.id " +
            "WHERE applications.user_id = ?";

        try (
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            PrintWriter out = response.getWriter()
        ) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                String context = request.getContextPath();

                out.println("<!DOCTYPE html>");
                out.println("<html>");
                out.println("<head>");
                out.println("<title>My Applications</title>");

                out.println("<link rel='stylesheet' href='" +
                    context + "/style.css'>");

                out.println("<style>");
                out.println("body { font-family: Arial; background: #f1f5f9; padding: 20px; }");
                out.println(".application-card { background: white; max-width: 700px; margin: 20px auto; padding: 20px; border-radius: 10px; box-shadow: 0 2px 8px #ccc; }");
                out.println(".status { color: #d97706; font-weight: bold; }");
                out.println(".back-btn { display: block; text-align: center; margin: 25px; color: #172554; }");
                out.println("</style>");

                out.println("</head>");
                out.println("<body>");

                out.println("<h1 style='text-align:center'>My Job Applications</h1>");

                boolean found = false;

                while (rs.next()) {

                    found = true;

                    out.println("<div class='application-card'>");

                    out.println("<h2>" + rs.getString("title") + "</h2>");
                    out.println("<p><b>Company:</b> " +
                        rs.getString("company") + "</p>");
                    out.println("<p><b>Location:</b> " +
                        rs.getString("location") + "</p>");
                    out.println("<p><b>Applied Date:</b> " +
                        rs.getTimestamp("application_date") + "</p>");
                    out.println("<p><b>Status:</b> <span class='status'>" +
                        rs.getString("status") + "</span></p>");

                    out.println("</div>");
                }

                if (!found) {
                    out.println("<h3 style='text-align:center'>You have not applied for any jobs yet.</h3>");
                }

                out.println("<a class='back-btn' href='" +
                    context + "/dashboard'>Back to Dashboard</a>");

                out.println("</body>");
                out.println("</html>");
            }

        } catch (Exception e) {

            e.printStackTrace();

            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);

            response.getWriter().println(
                "<h2>Unable to load your applications.</h2>"
            );
        }
    }
}
