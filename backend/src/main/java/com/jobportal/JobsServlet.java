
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

@WebServlet("/jobs")
public class JobsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
                         throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect("login.html");
            return;
        }

        response.setContentType("text/html;charset=UTF-8");

        String sql = "SELECT id, title, company, location, description, salary FROM jobs";

        try (
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()
        ) {

            PrintWriter out = response.getWriter();
            String context = request.getContextPath();

            out.println("<!DOCTYPE html>");
            out.println("<html>");
            out.println("<head>");
            out.println("<title>Available Jobs</title>");
            out.println("<link rel='stylesheet' href='" + context + "/style.css'>");

            out.println("<style>");
            out.println("body { font-family: Arial; background: #f1f5f9; padding: 20px; }");
            out.println(".job-card { background: white; padding: 20px; margin: 20px auto; max-width: 700px; border-radius: 10px; box-shadow: 0 2px 8px #ccc; }");
            out.println(".apply-btn { background: #172554; color: white; padding: 10px 20px; border: none; border-radius: 5px; cursor: pointer; }");
            out.println(".apply-btn:hover { background: #1e40af; }");
            out.println("</style>");

            out.println("</head>");
            out.println("<body>");

            out.println("<h1 style='text-align:center'>Available Jobs</h1>");

            String message = request.getParameter("message");

            if ("success".equals(message)) {
                out.println("<h3 style='color:green;text-align:center'>Application submitted successfully!</h3>");
            } else if ("failed".equals(message)) {
                out.println("<h3 style='color:red;text-align:center'>Application failed. Please try again.</h3>");
            }

            while (rs.next()) {

                int jobId = rs.getInt("id");

                out.println("<div class='job-card'>");
                out.println("<h2>" + rs.getString("title") + "</h2>");
                out.println("<p><b>Company:</b> " + rs.getString("company") + "</p>");
                out.println("<p><b>Location:</b> " + rs.getString("location") + "</p>");
                out.println("<p><b>Description:</b> " + rs.getString("description") + "</p>");
                out.println("<p><b>Salary:</b> " + rs.getString("salary") + "</p>");

                out.println("<form action='" + context + "/apply' method='post'>");
                out.println("<input type='hidden' name='jobId' value='" + jobId + "'>");
                out.println("<button class='apply-btn' type='submit'>Apply Now</button>");
                out.println("</form>");

                out.println("</div>");
            }

            out.println("<p style='text-align:center'><a href='dashboard'>Back to Dashboard</a></p>");
            out.println("</body>");
            out.println("</html>");

        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().println("<h2>Unable to load jobs. Please try again.</h2>");
        }
    }
}
