package com.tutorial.servlets;

import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * RoleCheckFilter - Authorization Filter for Protected Resources
 *
 * This filter protects admin and user pages by:
 * 1. Checking if user has an active session
 * 2. Verifying the user has the appropriate role for the requested resource
 * 3. Redirecting unauthorized users to the login page
 *
 * URL Patterns:
 * - /admin/* - Requires "admin" role
 * - /user/*  - Requires "user" or "admin" role
 *
 * @author Java Servlets Course
 */
public class RoleCheckFilter implements Filter {

    private FilterConfig filterConfig;

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        this.filterConfig = filterConfig;
        System.out.println("RoleCheckFilter initialized - Protecting admin and user resources");
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response,
                         FilterChain chain) throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        // Get the requested URI
        String requestURI = httpRequest.getRequestURI();
        String contextPath = httpRequest.getContextPath();

        System.out.println("\n--- RoleCheckFilter: Checking authorization ---");
        System.out.println("Requested URI: " + requestURI);

        // Get the session (don't create if doesn't exist)
        HttpSession session = httpRequest.getSession(false);

        // Check if user is logged in
        if (session == null || session.getAttribute("username") == null) {
            System.out.println("No active session - Redirecting to login");
            handleUnauthorized(httpRequest, httpResponse, "Please log in to access this resource.");
            return;
        }

        // Get user role from session
        String userRole = (String) session.getAttribute("role");
        String username = (String) session.getAttribute("username");

        System.out.println("User: " + username + ", Role: " + userRole);

        // Determine required role based on URL pattern
        String requiredRole = getRequiredRole(requestURI, contextPath);
        System.out.println("Required role for this resource: " + requiredRole);

        // Check if user has required role
        if (hasAccess(userRole, requiredRole)) {
            System.out.println("Access GRANTED - Proceeding to resource");
            chain.doFilter(request, response);
        } else {
            System.out.println("Access DENIED - Insufficient privileges");
            handleForbidden(httpRequest, httpResponse, userRole, requiredRole);
        }
    }

    /**
     * Determines the required role based on the URL pattern
     */
    private String getRequiredRole(String requestURI, String contextPath) {
        String path = requestURI.substring(contextPath.length());

        if (path.startsWith("/admin")) {
            return "admin";
        } else if (path.startsWith("/user")) {
            return "user";
        }
        return "guest"; // Default - minimal access
    }

    /**
     * Checks if the user's role grants access to the required resource
     *
     * Role hierarchy:
     * - admin: Can access everything
     * - user: Can access user and guest resources
     * - guest: Can only access guest resources
     */
    private boolean hasAccess(String userRole, String requiredRole) {
        if (userRole == null) return false;

        switch (userRole) {
            case "admin":
                return true; // Admin can access everything
            case "user":
                return "user".equals(requiredRole) || "guest".equals(requiredRole);
            case "guest":
                return "guest".equals(requiredRole);
            default:
                return false;
        }
    }

    /**
     * Handles unauthorized access (not logged in)
     */
    private void handleUnauthorized(HttpServletRequest request,
                                    HttpServletResponse response,
                                    String message) throws IOException {

        response.setContentType("text/html");
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);

        PrintWriter out = response.getWriter();
        out.println("<!DOCTYPE html>");
        out.println("<html><head><title>Login Required</title>");
        out.println("<link rel='stylesheet' href='" + request.getContextPath() + "/css/style.css'></head>");
        out.println("<body>");
        out.println("<div class='container warning-container'>");
        out.println("<h2>Authentication Required</h2>");
        out.println("<p class='warning-message'>" + message + "</p>");
        out.println("<a href='" + request.getContextPath() + "/login.html' class='btn'>Go to Login</a>");
        out.println("</div>");
        out.println("</body></html>");
    }

    /**
     * Handles forbidden access (logged in but insufficient privileges)
     */
    private void handleForbidden(HttpServletRequest request,
                                 HttpServletResponse response,
                                 String userRole,
                                 String requiredRole) throws IOException {

        response.setContentType("text/html");
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);

        PrintWriter out = response.getWriter();
        out.println("<!DOCTYPE html>");
        out.println("<html><head><title>Access Forbidden</title>");
        out.println("<link rel='stylesheet' href='" + request.getContextPath() + "/css/style.css'></head>");
        out.println("<body>");
        out.println("<div class='container error-container'>");
        out.println("<h2>Access Forbidden</h2>");
        out.println("<p class='error-message'>You don't have permission to access this resource.</p>");
        out.println("<p>Your role: <strong>" + userRole + "</strong></p>");
        out.println("<p>Required role: <strong>" + requiredRole + "</strong></p>");
        out.println("<a href='" + request.getContextPath() + "/loginCheck' class='btn'>Go to Dashboard</a>");
        out.println("<a href='" + request.getContextPath() + "/logout' class='btn btn-secondary'>Logout</a>");
        out.println("</div>");
        out.println("</body></html>");
    }

    @Override
    public void destroy() {
        System.out.println("RoleCheckFilter destroyed");
        this.filterConfig = null;
    }
}
