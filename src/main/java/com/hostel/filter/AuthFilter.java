
package com.hostel.filter;

import java.io.IOException;
import java.util.Set;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request,
                         ServletResponse response,
                         FilterChain chain)
                         throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        String path = req.getRequestURI()
                .substring(req.getContextPath().length());

        // Allow login page and login servlet
        if (path.equals("/index.html") || path.equals("/login")) {
            chain.doFilter(request, response);
            return;
        }

        // Check admin session
        HttpSession session = req.getSession(false);

        if (session == null ||
                session.getAttribute("adminUsername") == null) {

            res.sendRedirect(req.getContextPath() + "/index.html");
            return;
        }

        // Get admin role and permissions
        boolean isMainAdmin =
                Boolean.TRUE.equals(session.getAttribute("isMainAdmin"));
        //isMainAdmin checks whether the logged-in admin is the Main Admin.

        Object permissionObject = session.getAttribute("permissions");
        //permissionObject retrieves the permissions stored during login.

        //instanceof Set<?> checks whether the retrieved object is a Set.
        Set<?> permissions = permissionObject instanceof Set<?>
                ? (Set<?>) permissionObject
                : Set.of();

        //Set.of() creates an empty, unmodifiable Set if no valid permissions are available.

        // Identify required module
        String requiredModule = null;

        if (path.equals("/students") ||
                path.equals("/add-student") ||
                path.equals("/edit-student") ||
                path.equals("/update-student") ||
                path.equals("/delete-student") ||
                path.equals("/add-student.html")){

            requiredModule = "students";

        } else if (path.equals("/rooms") ||
                path.equals("/add-room") ||
                path.equals("/edit-room") ||
                path.equals("/update-room") ||
                path.equals("/delete-room") ||
                path.equals("/add-room.html")) {

            requiredModule = "rooms";

        } else if (path.equals("/payments") ||
                path.equals("/add-payment") ||
                path.equals("/edit-payment") ||
                path.equals("/update-payment") ||
                path.equals("/delete-payment") || 
                path.equals("/add-payment.html")) {

            requiredModule = "payments";
        }
        //Only main admin can manage the other admins
        if ((path.equals("/add-admin") ||
                path.equals("/admin-management.html") ||
                path.equals("/admins") ||
                path.equals("/update-admin") ||
                path.equals("/delete-admin")) && !isMainAdmin) {

                res.sendError(HttpServletResponse.SC_FORBIDDEN, "Only Main Admin can manage admins");
                return;
            }

        // Check module permission
        if (requiredModule != null &&
                !isMainAdmin &&
                !permissions.contains(requiredModule)) {

            res.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "You do not have permission to access this module.");
            return;
        }

        chain.doFilter(request, response);
        //
    }
}
