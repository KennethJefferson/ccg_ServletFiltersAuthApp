package com.tutorial.servlets;

import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * LoginFilter - Authentication Filter for Pre-Processing Login Requests
 *
 * This filter demonstrates the core concept of Servlet Filters:
 * - PRE-PROCESSING: Checking user credentials BEFORE the request reaches the servlet
 * - POST-PROCESSING: Actions performed AFTER servlet execution (logging, cleanup)
 *
 * Filter Lifecycle:
 * 1. init(FilterConfig) - Called once when filter is initialized
 * 2. doFilter() - Called for each matching request
 * 3. destroy() - Called once when filter is taken out of service
 *
 * @author Java Servlets Course
 */
public class LoginFilter implements Filter {

    // FilterConfig allows access to initialization parameters
    private FilterConfig filterConfig;

    // Hardcoded user database (in production, use a real database)
    private static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_PASSWORD = "admin123";
    private static final String USER_USERNAME = "user";
    private static final String USER_PASSWORD = "user123";
    private static final String GUEST_USERNAME = "guest";
    private static final String GUEST_PASSWORD = "guest123";

    /**
     * Filter initialization - called once when the filter is loaded
     *
     * FilterConfig provides:
     * - Filter name
     * - Initialization parameters from web.xml
     * - ServletContext reference
     */
    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        this.filterConfig = filterConfig;

        // Log filter initialization
        System.out.println("==============================================");
        System.out.println("LoginFilter initialized!");
        System.out.println("Filter Name: " + filterConfig.getFilterName());

        // Read init parameters from web.xml (if configured)
        String configuredAdmin = filterConfig.getInitParameter("adminUsername");
        if (configuredAdmin != null) {
            System.out.println("Configured Admin Username: " + configuredAdmin);
        }
        System.out.println("==============================================");
    }

    /**
     * Main filter logic - called for each request matching the URL pattern
     *
     * This is where PRE-PROCESSING and POST-PROCESSING happen:
     * - PRE-PROCESSING: Code before chain.doFilter()
     * - POST-PROCESSING: Code after chain.doFilter()
     *
     * FilterChain is used to pass the request to the next filter or servlet
     */
    @Override
    public void doFilter(ServletRequest request, ServletResponse response,
                         FilterChain chain) throws IOException, ServletException {

        System.out.println("\n--- LoginFilter: PRE-PROCESSING Started ---");

        // Cast to HTTP-specific request/response for session access
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        // Get login credentials from the form
        String username = request.getParameter("uname");
        String password = request.getParameter("pass");

        System.out.println("Received Username: " + username);
        System.out.println("Received Password: [HIDDEN]");

        // Validate credentials and determine user role
        String userRole = validateCredentials(username, password);

        if (userRole != null) {
            // ===== VALID CREDENTIALS =====
            System.out.println("Authentication SUCCESS! Role: " + userRole);

            // Create session and store user information
            HttpSession session = httpRequest.getSession(true);
            session.setAttribute("username", username);
            session.setAttribute("role", userRole);
            session.setAttribute("loginTime", System.currentTimeMillis());

            // Store role in request for the servlet to use
            request.setAttribute("userRole", userRole);
            request.setAttribute("welcomeMessage", getWelcomeMessage(username, userRole));

            // ===== PASS TO NEXT RESOURCE (FilterChain) =====
            // This is how we continue to the target servlet
            System.out.println("Passing request to LoginCheckServlet via FilterChain...");
            chain.doFilter(request, response);

            // ===== POST-PROCESSING (after servlet execution) =====
            System.out.println("--- LoginFilter: POST-PROCESSING ---");
            System.out.println("Servlet execution completed. Performing cleanup...");

        } else {
            // ===== INVALID CREDENTIALS =====
            System.out.println("Authentication FAILED! Invalid username or password.");

            // Set error message for display
            request.setAttribute("errorMessage", "Invalid username or password. Please try again.");

            // Option 1: Include the login page with error message
            response.setContentType("text/html");
            PrintWriter out = response.getWriter();

            out.println("<!DOCTYPE html>");
            out.println("<html><head><title>Authentication Failed</title>");
            out.println("<link rel='stylesheet' href='css/style.css'></head>");
            out.println("<body>");
            out.println("<div class='container error-container'>");
            out.println("<h2>Access Denied</h2>");
            out.println("<p class='error-message'>You don't have valid credentials!</p>");
            out.println("<p>Username: <strong>" + (username != null ? username : "Not provided") + "</strong></p>");
            out.println("<a href='login.html' class='btn'>Try Again</a>");
            out.println("</div>");
            out.println("</body></html>");

            // Alternative: Use RequestDispatcher to include login page
            // RequestDispatcher dispatcher = request.getRequestDispatcher("login.html");
            // dispatcher.include(request, response);
        }

        System.out.println("--- LoginFilter: Processing Complete ---\n");
    }

    /**
     * Validates user credentials and returns the user's role
     *
     * @param username The username to validate
     * @param password The password to validate
     * @return The user's role ("admin", "user", "guest") or null if invalid
     */
    private String validateCredentials(String username, String password) {
        if (username == null || password == null) {
            return null;
        }

        // Check admin credentials
        if (ADMIN_USERNAME.equals(username) && ADMIN_PASSWORD.equals(password)) {
            return "admin";
        }

        // Check regular user credentials
        if (USER_USERNAME.equals(username) && USER_PASSWORD.equals(password)) {
            return "user";
        }

        // Check guest credentials
        if (GUEST_USERNAME.equals(username) && GUEST_PASSWORD.equals(password)) {
            return "guest";
        }

        return null; // Invalid credentials
    }

    /**
     * Generates a personalized welcome message based on role
     */
    private String getWelcomeMessage(String username, String role) {
        switch (role) {
            case "admin":
                return "Welcome, Administrator " + username + "! You have full system access.";
            case "user":
                return "Welcome, " + username + "! You have standard user access.";
            case "guest":
                return "Welcome, Guest! You have limited access.";
            default:
                return "Welcome!";
        }
    }

    /**
     * Filter cleanup - called once when the filter is destroyed
     */
    @Override
    public void destroy() {
        System.out.println("==============================================");
        System.out.println("LoginFilter destroyed!");
        System.out.println("Filter was active for the entire application lifecycle.");
        System.out.println("==============================================");
        this.filterConfig = null;
    }
}
