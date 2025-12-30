# Project_ServletFiltersAuthApp

## Servlet Filters Authentication Application

A Java Servlet application demonstrating the use of **Servlet Filters** for pre-processing and post-processing HTTP requests. This project implements user authentication using filters to check admin vs regular user roles and redirects users to appropriate pages based on their authorization level.

---

## Project Overview

### What Are Servlet Filters?

A **Servlet Filter** is an object that is invoked at the **pre-processing** and **post-processing** of a request:

- **Pre-processing**: Actions performed BEFORE the request reaches the target servlet
- **Post-processing**: Actions performed AFTER the servlet has processed the request, before sending the response

### Filter Lifecycle

Filters have three lifecycle methods:

1. **`init(FilterConfig config)`** - Called once when the filter is initialized
2. **`doFilter(ServletRequest, ServletResponse, FilterChain)`** - Called for each request that matches the filter's URL pattern
3. **`destroy()`** - Called once when the filter is taken out of service

### FilterChain

The `FilterChain` object is used to pass the request to the next resource in the chain (another filter or the target servlet). This is done by calling:

```java
filterChain.doFilter(request, response);
```

---

## Application Flow

```
┌─────────────┐     ┌─────────────────┐     ┌─────────────────────┐
│   Browser   │────>│  LoginFilter    │────>│  LoginCheckServlet  │
│  (Client)   │     │  (Pre-process)  │     │  (Target Resource)  │
└─────────────┘     └─────────────────┘     └─────────────────────┘
       │                    │                         │
       │                    │                         │
       ▼                    ▼                         ▼
 ┌───────────┐      ┌──────────────┐          ┌─────────────────┐
 │login.html │      │ Check Role:  │          │ Welcome Admin   │
 │ username  │      │ - Admin?     │          │ (Admin Page)    │
 │ password  │      │ - User?      │          ├─────────────────┤
 └───────────┘      └──────────────┘          │ Welcome User    │
                           │                  │ (User Page)     │
                           │                  └─────────────────┘
                           ▼
                    ┌──────────────┐
                    │ Unauthorized │
                    │ (Redirect)   │
                    └──────────────┘
```

---

## Features

1. **Login Authentication Filter** - Validates user credentials before accessing protected resources
2. **Role-Based Redirection** - Directs users to admin page or user page based on their role
3. **Filter Configuration** - Demonstrates both web.xml and annotation-based filter configuration
4. **Request Dispatcher** - Uses include/forward for handling unauthorized access
5. **Filter Chain** - Shows how to pass requests through the filter chain

---

## Project Structure

```
Project_ServletFiltersAuthApp/
├── README.md
├── pom.xml
└── src/
    └── main/
        ├── java/
        │   └── com/
        │       └── tutorial/
        │           └── servlets/
        │               ├── LoginFilter.java           # Authentication filter
        │               ├── RoleCheckFilter.java       # Role verification filter
        │               ├── LoginCheckServlet.java     # Login processing servlet
        │               ├── AdminServlet.java          # Admin dashboard
        │               ├── UserServlet.java           # User dashboard
        │               └── LogoutServlet.java         # Session logout
        └── webapp/
            ├── WEB-INF/
            │   └── web.xml                            # Filter & servlet configuration
            ├── css/
            │   └── style.css                          # Application styles
            ├── index.html                             # Welcome page
            ├── login.html                             # Login form
            ├── admin.html                             # Admin welcome
            └── user.html                              # User welcome
```

---

## Filter Configuration (web.xml)

Filters are configured in `web.xml` using `<filter>` and `<filter-mapping>` tags:

```xml
<!-- Define the filter -->
<filter>
    <filter-name>LoginFilter</filter-name>
    <filter-class>com.tutorial.servlets.LoginFilter</filter-class>
</filter>

<!-- Map the filter to a URL pattern -->
<filter-mapping>
    <filter-name>LoginFilter</filter-name>
    <url-pattern>/loginCheck</url-pattern>
</filter-mapping>
```

---

## How to Run

### Prerequisites
- Java JDK 8 or higher
- Apache Tomcat 9.x or higher
- Maven (optional, for building)

### Steps

1. **Build the project:**
   ```bash
   mvn clean package
   ```

2. **Deploy to Tomcat:**
   - Copy the generated WAR file to Tomcat's `webapps` directory
   - Or deploy directly from your IDE

3. **Access the application:**
   ```
   http://localhost:8080/ServletFiltersAuthApp/
   ```

### Test Credentials

| Username | Password | Role  |
|----------|----------|-------|
| admin    | admin123 | Admin |
| user     | user123  | User  |
| guest    | guest123 | Guest |

---

## Key Learning Points

### 1. Filter vs Servlet

| Aspect | Filter | Servlet |
|--------|--------|---------|
| Purpose | Pre/Post processing | Request handling |
| Interface | `javax.servlet.Filter` | `javax.servlet.Servlet` |
| Main Method | `doFilter()` | `service()`, `doGet()`, `doPost()` |
| Chaining | Yes (FilterChain) | No |

### 2. Filter Order of Execution

When multiple filters are mapped to the same URL pattern, they execute in the order they appear in `web.xml`.

### 3. Removing Filters

One advantage of filters is they are easy to remove - simply remove the filter configuration from `web.xml` and the filter is disabled.

---

## Code Examples from Course

### Basic Filter Structure

```java
public class LoginFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // Initialization code
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response,
                         FilterChain chain) throws IOException, ServletException {
        // Pre-processing
        String username = request.getParameter("username");

        if ("admin".equals(username)) {
            // Pass to next resource
            chain.doFilter(request, response);
        } else {
            // Handle unauthorized
            RequestDispatcher rd = request.getRequestDispatcher("login.html");
            rd.include(request, response);
        }

        // Post-processing (after servlet execution)
    }

    @Override
    public void destroy() {
        // Cleanup code
    }
}
```

---

## References

- Course: Java Servlets Tutorial - Servlet Filters (Parts 1-3)
- Lectures: 58, 59, 60

---

## License

This project is for educational purposes as part of the Java Servlets course.
