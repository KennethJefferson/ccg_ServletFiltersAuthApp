package com.tutorial.servlets;

import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * LogoutServlet - Handles User Logout
 *
 * Demonstrates session management:
 * - Retrieves session information before invalidation
 * - Invalidates the session to log user out
 * - Redirects to login page or shows logout confirmation
 *
 * URL Pattern: /logout
 *
 * @author Java Servlets Course
 */
public class LogoutServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        System.out.println("\n=== LogoutServlet: Processing logout ===");

        HttpSession session = request.getSession(false);
        String username = "Guest";

        if (session != null) {
            username = (String) session.getAttribute("username");
            String role = (String) session.getAttribute("role");

            System.out.println("Logging out user: " + username + " (Role: " + role + ")");

            // Invalidate the session
            session.invalidate();
            System.out.println("Session invalidated successfully");
        }

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        String contextPath = request.getContextPath();

        out.println("<!DOCTYPE html>");
        out.println("<html>");
        out.println("<head>");
        out.println("<title>Logged Out</title>");
        out.println("<link rel='stylesheet' href='css/style.css'>");
        out.println("<meta http-equiv='refresh' content='5;url=" + contextPath + "/login.html'>");
        out.println("</head>");
        out.println("<body>");
        out.println("<div class='container logout-container'>");

        out.println("<div class='logout-icon'>&#10003;</div>");
        out.println("<h1>Goodbye, " + username + "!</h1>");
        out.println("<p>You have been successfully logged out.</p>");
        out.println("<p class='redirect-notice'>You will be redirected to the login page in 5 seconds...</p>");

        out.println("<div class='actions'>");
        out.println("<a href='" + contextPath + "/login.html' class='btn'>Login Again</a>");
        out.println("<a href='" + contextPath + "/' class='btn btn-secondary'>Home</a>");
        out.println("</div>");

        out.println("</div>");
        out.println("</body>");
        out.println("</html>");

        System.out.println("=== LogoutServlet: Logout complete ===\n");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}
