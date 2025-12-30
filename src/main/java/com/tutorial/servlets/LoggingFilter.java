package com.tutorial.servlets;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Enumeration;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * LoggingFilter - Request/Response Logging Filter
 *
 * This filter demonstrates POST-PROCESSING capabilities:
 * - Logs request details before processing
 * - Measures request processing time
 * - Logs response status after processing
 *
 * Applied to all URLs (/*) for comprehensive monitoring.
 *
 * @author Java Servlets Course
 */
public class LoggingFilter implements Filter {

    private FilterConfig filterConfig;
    private SimpleDateFormat dateFormat;
    private long requestCount = 0;

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        this.filterConfig = filterConfig;
        this.dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
        System.out.println("LoggingFilter initialized - Monitoring all requests");
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response,
                         FilterChain chain) throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        // ===== PRE-PROCESSING: Log incoming request =====
        requestCount++;
        long startTime = System.currentTimeMillis();
        String timestamp = dateFormat.format(new Date());

        System.out.println("\n========== REQUEST #" + requestCount + " ==========");
        System.out.println("Timestamp: " + timestamp);
        System.out.println("Method: " + httpRequest.getMethod());
        System.out.println("URI: " + httpRequest.getRequestURI());
        System.out.println("Query String: " + httpRequest.getQueryString());
        System.out.println("Remote IP: " + httpRequest.getRemoteAddr());
        System.out.println("User-Agent: " + httpRequest.getHeader("User-Agent"));

        // Log request parameters (excluding passwords)
        logParameters(httpRequest);

        // ===== PASS TO NEXT FILTER/SERVLET =====
        chain.doFilter(request, response);

        // ===== POST-PROCESSING: Log response details =====
        long endTime = System.currentTimeMillis();
        long processingTime = endTime - startTime;

        System.out.println("---------- RESPONSE ----------");
        System.out.println("Status: " + httpResponse.getStatus());
        System.out.println("Content-Type: " + httpResponse.getContentType());
        System.out.println("Processing Time: " + processingTime + " ms");
        System.out.println("==============================\n");
    }

    /**
     * Logs request parameters (masks password fields for security)
     */
    private void logParameters(HttpServletRequest request) {
        Enumeration<String> paramNames = request.getParameterNames();

        if (paramNames.hasMoreElements()) {
            System.out.println("Parameters:");
            while (paramNames.hasMoreElements()) {
                String paramName = paramNames.nextElement();
                String paramValue = request.getParameter(paramName);

                // Mask password fields
                if (paramName.toLowerCase().contains("pass") ||
                    paramName.toLowerCase().contains("pwd")) {
                    paramValue = "******";
                }

                System.out.println("  - " + paramName + " = " + paramValue);
            }
        }
    }

    @Override
    public void destroy() {
        System.out.println("LoggingFilter destroyed - Total requests processed: " + requestCount);
        this.filterConfig = null;
    }
}
