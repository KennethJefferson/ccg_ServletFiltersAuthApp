package com.tutorial.servlets;

import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * AdminServlet - Protected Admin Dashboard
 *
 * This servlet is protected by the RoleCheckFilter.
 * Only users with "admin" role can access it.
 *
 * URL Pattern: /admin/dashboard
 *
 * @author Java Servlets Course
 */
public class AdminServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        System.out.println("\n=== AdminServlet: Rendering admin control panel ===");

        HttpSession session = request.getSession(false);
        String username = (session != null) ? (String) session.getAttribute("username") : "Unknown";
        Long loginTime = (session != null) ? (Long) session.getAttribute("loginTime") : null;

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        String contextPath = request.getContextPath();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        out.println("<!DOCTYPE html>");
        out.println("<html>");
        out.println("<head>");
        out.println("<title>Admin Control Panel</title>");
        out.println("<link rel='stylesheet' href='" + contextPath + "/css/style.css'>");
        out.println("</head>");
        out.println("<body>");
        out.println("<div class='container admin-panel'>");

        out.println("<div class='header'>");
        out.println("<h1>Admin Control Panel</h1>");
        out.println("<span class='role-badge admin'>FULL ACCESS</span>");
        out.println("</div>");

        out.println("<div class='session-info'>");
        out.println("<h3>Session Information</h3>");
        out.println("<table>");
        out.println("<tr><td>Username:</td><td><strong>" + username + "</strong></td></tr>");
        out.println("<tr><td>Session ID:</td><td>" +
                    (session != null ? session.getId().substring(0, 20) + "..." : "N/A") + "</td></tr>");
        if (loginTime != null) {
            out.println("<tr><td>Login Time:</td><td>" + sdf.format(new Date(loginTime)) + "</td></tr>");
            long duration = (System.currentTimeMillis() - loginTime) / 1000;
            out.println("<tr><td>Session Duration:</td><td>" + duration + " seconds</td></tr>");
        }
        out.println("</table>");
        out.println("</div>");

        out.println("<div class='admin-features'>");
        out.println("<h3>Admin Features</h3>");
        out.println("<div class='feature-grid'>");
        out.println("<div class='feature-card'>");
        out.println("<h4>User Management</h4>");
        out.println("<p>View, create, edit, and delete users</p>");
        out.println("</div>");
        out.println("<div class='feature-card'>");
        out.println("<h4>System Logs</h4>");
        out.println("<p>Monitor application activity and errors</p>");
        out.println("</div>");
        out.println("<div class='feature-card'>");
        out.println("<h4>Configuration</h4>");
        out.println("<p>Manage application settings and filters</p>");
        out.println("</div>");
        out.println("<div class='feature-card'>");
        out.println("<h4>Security</h4>");
        out.println("<p>Configure authentication and authorization</p>");
        out.println("</div>");
        out.println("</div>");
        out.println("</div>");

        out.println("<div class='filter-info'>");
        out.println("<h3>Filter Protection</h3>");
        out.println("<p>This page is protected by <strong>RoleCheckFilter</strong>.</p>");
        out.println("<p>The filter checks your session for the 'admin' role before allowing access.</p>");
        out.println("<p>Non-admin users attempting to access /admin/* are redirected.</p>");
        out.println("</div>");

        out.println("<div class='actions'>");
        out.println("<a href='" + contextPath + "/loginCheck' class='btn'>Back to Dashboard</a>");
        out.println("<a href='" + contextPath + "/user/dashboard' class='btn'>User Dashboard</a>");
        out.println("<a href='" + contextPath + "/logout' class='btn btn-logout'>Logout</a>");
        out.println("</div>");

        out.println("</div>");
        out.println("</body>");
        out.println("</html>");
    }
}
