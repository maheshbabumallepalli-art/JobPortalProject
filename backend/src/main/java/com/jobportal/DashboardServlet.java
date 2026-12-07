
package com.jobportal;

import java.io.IOException;
import java.io.PrintWriter;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
                         throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect("login.html");
            return;
        }

        String userName = (String) session.getAttribute("userName");
        String context = request.getContextPath();

        response.setContentType("text/html;charset=UTF-8");

        PrintWriter out = response.getWriter();

        out.println("<!DOCTYPE html>");
        out.println("<html>");
        out.println("<head>");
        out.println("<title>Job Portal Dashboard</title>");

        // Connect external CSS file
        out.println("<link rel='stylesheet' href='" + context + "/style.css'>");

        // Dashboard-specific styles
        out.println("<style>");
        out.println("body { font-family: Arial; background: #f1f5f9; margin: 0; padding: 30px; }");
        out.println(".dashboard { max-width: 700px; margin: 60px auto; background: white; padding: 35px; border-radius: 12px; text-align: center; box-shadow: 0 4px 12px #ccc; }");
        out.println(".dashboard a { display: block; margin: 18px auto; padding: 14px; max-width: 300px; background: #172554; color: white; text-decoration: none; border-radius: 6px; }");
        out.println(".dashboard a:hover { background: #1e40af; }");
        out.println("</style>");

        out.println("</head>");
        out.println("<body>");

        out.println("<div class='dashboard'>");

        out.println("<h1>Welcome, " + userName + "!</h1>");
        out.println("<h2>Your Job Portal Dashboard</h2>");
        out.println("<p>You have successfully logged in.</p>");

        out.println("<a href='" + context + "/jobs'>View Available Jobs</a>");
        out.println("<a href='" + context + "/my-applications'>My Applications</a>");
        out.println("<a href='" + context + "/logout'>Logout</a>");

        out.println("</div>");

        out.println("</body>");
        out.println("</html>");
    }
}
