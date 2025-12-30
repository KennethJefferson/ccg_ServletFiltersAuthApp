package com.tutorial.servlets;

import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * LoginCheckServlet - Handles Successful Login and Role-Based Redirection
 *
 * This servlet is the TARGET RESOURCE that the LoginFilter protects.
 * It only receives requests AFTER the filter has validated credentials.
 *
 * Flow:
 * 1. LoginFilter validates credentials (PRE-PROCESSING)
 * 2. If valid, filter calls chain.doFilter() to pass request here
 * 3. This servlet displays appropriate dashboard based on user role
 *
 * Key Concept: This servlet trusts that the filter has already
 * authenticated the user - it focuses only on displaying content.
 *
 * @author Java Servlets Course
 */
public class LoginCheckServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    /**
     * Process the login request and display role-appropriate dashboard
     */
    private void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        System.out.println("\n=== LoginCheckServlet: Processing request ===");

        // Get user information from session (set by LoginFilter)
        HttpSession session = request.getSession(false);

        if (session == null) {
            // No session - redirect to login (should not happen if filter is working)
            response.sendRedirect("login.html");
            return;
        }

        String username = (String) session.getAttribute("username");
        String role = (String) session.getAttribute("role");
        String welcomeMessage = (String) request.getAttribute("welcomeMessage");

        System.out.println("User: " + username + ", Role: " + role);

        // Set response content type
        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        // Generate role-appropriate dashboard
        switch (role) {
            case "admin":
                displayAdminDashboard(out, username, welcomeMessage, request);
                break;
            case "user":
                displayUserDashboard(out, username, welcomeMessage, request);
                break;
            case "guest":
                displayGuestDashboard(out, username, welcomeMessage, request);
                break;
            default:
                displayDefaultDashboard(out, username, request);
        }

        System.out.println("=== LoginCheckServlet: Response sent ===\n");
    }

    /**
     * Displays the Admin Dashboard
     */
    private void displayAdminDashboard(PrintWriter out, String username,
                                       String welcomeMessage, HttpServletRequest request) {
        String contextPath = request.getContextPath();

        out.println("<!DOCTYPE html>");
        out.println("<html>");
        out.println("<head>");
        out.println("<title>Admin Dashboard - Servlet Filters Auth</title>");
        out.println("<link rel='stylesheet' href='css/style.css'>");
        out.println("</head>");
        out.println("<body>");
        out.println("<div class='container admin-dashboard'>");
        out.println("<div class='header'>");
        out.println("<h1>Admin Dashboard</h1>");
        out.println("<span class='role-badge admin'>ADMINISTRATOR</span>");
        out.println("</div>");

        out.println("<div class='welcome-box'>");
        out.println("<h2>Welcome, " + username + "!</h2>");
        if (welcomeMessage != null) {
            out.println("<p>" + welcomeMessage + "</p>");
        }
        out.println("</div>");

        out.println("<div class='info-box'>");
        out.println("<h3>How You Got Here (Filter Flow)</h3>");
        out.println("<ol>");
        out.println("<li>You submitted the login form (login.html)</li>");
        out.println("<li><strong>LoginFilter</strong> intercepted the request (PRE-PROCESSING)</li>");
        out.println("<li>Filter validated your credentials (username: admin)</li>");
        out.println("<li>Filter called <code>chain.doFilter()</code> to pass request here</li>");
        out.println("<li>This servlet (LoginCheckServlet) received the request</li>");
        out.println("<li>Dashboard displayed based on your role</li>");
        out.println("</ol>");
        out.println("</div>");

        out.println("<div class='admin-menu'>");
        out.println("<h3>Admin Actions</h3>");
        out.println("<ul>");
        out.println("<li><a href='" + contextPath + "/admin/dashboard'>Admin Control Panel</a></li>");
        out.println("<li><a href='" + contextPath + "/user/dashboard'>View User Dashboard</a></li>");
        out.println("<li><a href='#'>Manage Users</a></li>");
        out.println("<li><a href='#'>System Settings</a></li>");
        out.println("<li><a href='#'>View Logs</a></li>");
        out.println("</ul>");
        out.println("</div>");

        out.println("<div class='actions'>");
        out.println("<a href='" + contextPath + "/logout' class='btn btn-logout'>Logout</a>");
        out.println("</div>");

        out.println("</div>");
        out.println("</body>");
        out.println("</html>");
    }

    /**
     * Displays the User Dashboard
     */
    private void displayUserDashboard(PrintWriter out, String username,
                                      String welcomeMessage, HttpServletRequest request) {
        String contextPath = request.getContextPath();

        out.println("<!DOCTYPE html>");
        out.println("<html>");
        out.println("<head>");
        out.println("<title>User Dashboard - Servlet Filters Auth</title>");
        out.println("<link rel='stylesheet' href='css/style.css'>");
        out.println("</head>");
        out.println("<body>");
        out.println("<div class='container user-dashboard'>");
        out.println("<div class='header'>");
        out.println("<h1>User Dashboard</h1>");
        out.println("<span class='role-badge user'>STANDARD USER</span>");
        out.println("</div>");

        out.println("<div class='welcome-box'>");
        out.println("<h2>Welcome, " + username + "!</h2>");
        if (welcomeMessage != null) {
            out.println("<p>" + welcomeMessage + "</p>");
        }
        out.println("</div>");

        out.println("<div class='info-box'>");
        out.println("<h3>Filter Authentication Flow</h3>");
        out.println("<p>The <strong>LoginFilter</strong> verified your credentials before allowing access.</p>");
        out.println("<p>Your role (<em>user</em>) determines what resources you can access.</p>");
        out.println("</div>");

        out.println("<div class='user-menu'>");
        out.println("<h3>User Actions</h3>");
        out.println("<ul>");
        out.println("<li><a href='" + contextPath + "/user/dashboard'>My Profile</a></li>");
        out.println("<li><a href='#'>My Settings</a></li>");
        out.println("<li><a href='#'>View Documents</a></li>");
        out.println("</ul>");
        out.println("</div>");

        out.println("<div class='restricted'>");
        out.println("<h3>Restricted Access</h3>");
        out.println("<p>Try accessing the <a href='" + contextPath + "/admin/dashboard'>Admin Dashboard</a> - ");
        out.println("you'll be blocked by the RoleCheckFilter!</p>");
        out.println("</div>");

        out.println("<div class='actions'>");
        out.println("<a href='" + contextPath + "/logout' class='btn btn-logout'>Logout</a>");
        out.println("</div>");

        out.println("</div>");
        out.println("</body>");
        out.println("</html>");
    }

    /**
     * Displays the Guest Dashboard
     */
    private void displayGuestDashboard(PrintWriter out, String username,
                                       String welcomeMessage, HttpServletRequest request) {
        String contextPath = request.getContextPath();

        out.println("<!DOCTYPE html>");
        out.println("<html>");
        out.println("<head>");
        out.println("<title>Guest Dashboard - Servlet Filters Auth</title>");
        out.println("<link rel='stylesheet' href='css/style.css'>");
        out.println("</head>");
        out.println("<body>");
        out.println("<div class='container guest-dashboard'>");
        out.println("<div class='header'>");
        out.println("<h1>Guest Dashboard</h1>");
        out.println("<span class='role-badge guest'>GUEST</span>");
        out.println("</div>");

        out.println("<div class='welcome-box'>");
        out.println("<h2>Welcome, Guest!</h2>");
        if (welcomeMessage != null) {
            out.println("<p>" + welcomeMessage + "</p>");
        }
        out.println("</div>");

        out.println("<div class='info-box'>");
        out.println("<h3>Limited Access</h3>");
        out.println("<p>As a guest, you have limited access to the application.</p>");
        out.println("<p>Contact an administrator to upgrade your account.</p>");
        out.println("</div>");

        out.println("<div class='actions'>");
        out.println("<a href='" + contextPath + "/logout' class='btn btn-logout'>Logout</a>");
        out.println("</div>");

        out.println("</div>");
        out.println("</body>");
        out.println("</html>");
    }

    /**
     * Displays a default dashboard for unknown roles
     */
    private void displayDefaultDashboard(PrintWriter out, String username,
                                         HttpServletRequest request) {
        String contextPath = request.getContextPath();

        out.println("<!DOCTYPE html>");
        out.println("<html>");
        out.println("<head><title>Dashboard</title>");
        out.println("<link rel='stylesheet' href='css/style.css'></head>");
        out.println("<body>");
        out.println("<div class='container'>");
        out.println("<h1>Welcome, " + username + "!</h1>");
        out.println("<p>Your role could not be determined.</p>");
        out.println("<a href='" + contextPath + "/logout' class='btn'>Logout</a>");
        out.println("</div>");
        out.println("</body>");
        out.println("</html>");
    }
}
