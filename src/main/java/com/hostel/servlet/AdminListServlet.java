
package com.hostel.servlet;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import com.hostel.config.DBConnection;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/admins")
public class AdminListServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null ||
                !Boolean.TRUE.equals(session.getAttribute("isMainAdmin"))) {

            response.sendError(403,
                    "Only Main Admin can view admins.");
            return;
        }

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String sql = """
                SELECT a.admin_id, a.username,
                COALESCE(string_agg(p.module_name, ','), '') AS permissions
                FROM admin_user a
                LEFT JOIN admin_module_permission p
                ON a.admin_id = p.admin_id
                WHERE a.is_main_admin = FALSE
                GROUP BY a.admin_id, a.username
                ORDER BY a.admin_id
                """;
                //The main purpose of this query is 
                // to retrieve every secondary admin 
                // along with all their assigned module permissions in a single result.
                
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            response.getWriter().print("{\"admins\":[");

            boolean first = true;

            while (rs.next()) {

                if (!first) {
                    response.getWriter().print(",");
                }

                first = false;

                int adminId = rs.getInt("admin_id");
                String username = rs.getString("username");
                String permissions = rs.getString("permissions");

                response.getWriter().print(
                    "{\"adminId\":" + adminId +
                    ",\"username\":\"" + escape(username) +
                    "\",\"permissions\":[");

                String[] modules = permissions.isEmpty()
                        ? new String[0]
                        : permissions.split(",");

                for (int i = 0; i < modules.length; i++) {

                    if (i > 0) {
                        response.getWriter().print(",");
                    }

                    response.getWriter().print(
                            "\"" + escape(modules[i]) + "\"");
                }

                response.getWriter().print("]}");
            }

            response.getWriter().print("]}");

        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(500,
                    "Unable to load admin accounts.");
        }
    }

    private String escape(String value) {
        return value.replace("\\", "\\\\")
                    .replace("\"", "\\\"");
    }
}
