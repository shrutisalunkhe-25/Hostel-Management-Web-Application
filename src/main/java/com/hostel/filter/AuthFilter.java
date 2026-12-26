package com.hostel.filter;

import java.io.IOException;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

public class AuthFilter implements Filter {
    // Class follows the java servlet filter functionality

    @Override
    public void doFilter(ServletRequest request,
                         ServletResponse response,
                         FilterChain chain)
                         throws IOException, ServletException {


        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        String path = req.getRequestURI()
                        .substring(req.getContextPath().length());
        
            // This identifies which page the user is trying to open

        // Allow login page and login servlet
        if (path.equals("/index.html") ||
            path.equals("/login")) {

            chain.doFilter(request, response);
            return;
        }

        // Check admin session
        HttpSession session = req.getSession(false);
        // This checks whether an existing sesion is available

        if (session == null ||
            session.getAttribute("adminUsername") == null) {

            res.sendRedirect(req.getContextPath() + "/index.html");
            return;
        }

        // Allow authenticated admin
        chain.doFilter(request, response);
    }
}