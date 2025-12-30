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
 * UserServlet - Protected User Dashboard
 *
 * This servlet is protected by the RoleCheckFilter.
 * Users with "user" or "admin" role can access it.
 *
 * URL Pattern: /user/dashboard
 *
 * @author Java Servlets Course
 */
public class UserServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        System.out.println("\n=== UserServlet: Rendering user profile page ===");

        HttpSession session = request.getSession(false);
        String username = (session != null) ? (String) session.getAttribute("username") : "Unknown";
        String role = (session != null) ? (String) session.getAttribute("role") : "guest";
        Long loginTime = (session != null) ? (Long) session.getAttribute("loginTime") : null;

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        String contextPath = request.getContextPath();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        out.println("<!DOCTYPE html>");
        out.println("<html>");
        out.println("<head>");
        out.println("<title>User Profile</title>");
        out.println("<link rel='stylesheet' href='" + contextPath + "/css/style.css'>");
        out.println("</head>");
        out.println("<body>");
        out.println("<div class='container user-panel'>");

        out.println("<div class='header'>");
        out.println("<h1>User Profile</h1>");
        out.println("<span class='role-badge " + role + "'>" + role.toUpperCase() + "</span>");
        out.println("</div>");

        out.println("<div class='profile-card'>");
        out.println("<div class='avatar'>" + username.substring(0, 1).toUpperCase() + "</div>");
        out.println("<h2>" + username + "</h2>");
        out.println("<p class='role'>Role: " + role + "</p>");
        if (loginTime != null) {
            out.println("<p class='login-time'>Logged in: " + sdf.format(new Date(loginTime)) + "</p>");
        }
        out.println("</div>");

        out.println("<div class='user-features'>");
        out.println("<h3>Your Access</h3>");
        out.println("<ul class='access-list'>");
        out.println("<li class='allowed'>View personal profile</li>");
        out.println("<li class='allowed'>Modify account settings</li>");
        out.println("<li class='allowed'>Access user resources</li>");
        if ("admin".equals(role)) {
            out.println("<li class='allowed'>Admin control panel</li>");
            out.println("<li class='allowed'>User management</li>");
        } else {
            out.println("<li class='denied'>Admin control panel (Admin only)</li>");
            out.println("<li class='denied'>User management (Admin only)</li>");
        }
        out.println("</ul>");
        out.println("</div>");

        out.println("<div class='filter-info'>");
        out.println("<h3>How RoleCheckFilter Works</h3>");
        out.println("<ol>");
        out.println("<li>You requested <code>/user/dashboard</code></li>");
        out.println("<li>RoleCheckFilter checked your session</li>");
        out.println("<li>Your role (" + role + ") was verified against required role (user)</li>");
        out.println("<li>Access was granted - you're seeing this page!</li>");
        out.println("</ol>");
        out.println("</div>");

        out.println("<div class='actions'>");
        out.println("<a href='" + contextPath + "/loginCheck' class='btn'>Main Dashboard</a>");
        if ("admin".equals(role)) {
            out.println("<a href='" + contextPath + "/admin/dashboard' class='btn'>Admin Panel</a>");
        }
        out.println("<a href='" + contextPath + "/logout' class='btn btn-logout'>Logout</a>");
        out.println("</div>");

        out.println("</div>");
        out.println("</body>");
        out.println("</html>");
    }
}
