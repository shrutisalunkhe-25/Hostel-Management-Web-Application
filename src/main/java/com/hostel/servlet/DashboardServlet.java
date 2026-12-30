
package com.hostel.servlet;

import java.io.IOException;
import java.util.Set;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/dashboard-permissions")
public class DashboardServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null ||
                session.getAttribute("adminUsername") == null) {

            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        boolean isMainAdmin =
                Boolean.TRUE.equals(session.getAttribute("isMainAdmin"));

        Set<?> permissions =
                (Set<?>) session.getAttribute("permissions");

        if (permissions == null) {
            permissions = Set.of();
        }

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String json = "{"
                + "\"isMainAdmin\":" + isMainAdmin + ","
                + "\"permissions\":["
                + (isMainAdmin
                    ? "\"students\",\"rooms\",\"payments\""
                    : String.join(",",
                        permissions.stream()
                            .map(p -> "\"" + p + "\"")
                            .toList()))
                + "]}";

        response.getWriter().print(json);
    }
}
