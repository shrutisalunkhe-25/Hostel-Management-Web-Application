package com.hostel.servlet;

import java.io.IOException;
import java.sql.*;

import com.hostel.config.*;

import jakarta.servlet.*;
import jakarta.servlet.annotation.*;
import jakarta.servlet.http.*;

@WebServlet("/update-admin")
public class UpdateAdminServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)  
        throws ServletException, IOException
        {
            HttpSession session = request.getSession(false);

            if (session == null || !Boolean.TRUE.equals(session.getAttribute("isMainAdmin"))) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN,
                        "Only Main Admin can update admins");
                return;
            }

            String id = request.getParameter("adminId");
            String username = request.getParameter("username");
            String[] permissions = request.getParameterValues("permissions");

            if (id == null || username == null
                    || username.isBlank()
                    || username.trim().length() > 20) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid Admin Details");
                return;
            }

            if (permissions != null) {
                for (String permission : permissions) {
                    if (!permission.equals("students")
                            && !permission.equals("rooms")
                            && !permission.equals("payments")) {
                        response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid permission.");
                        return;
                    }
                }
            }

            int adminId;
            try {
                adminId = Integer.parseInt(id);
            } catch (NumberFormatException e) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid admin ID");
                return;
            }

            username = username.trim();

            try (Connection con = DBConnection.getConnection()) {
                if (con == null) {
                    throw new SQLException("Database connection failed.");
                }

                con.setAutoCommit(false);

                try {
                    String updateSQL =
                            "UPDATE admin_user SET username = ? "
                            + "WHERE admin_id = ? AND is_main_admin = FALSE";

                    int updated;
                    try (PreparedStatement ps = con.prepareStatement(updateSQL)) {
                        ps.setString(1, username);
                        ps.setInt(2, adminId);
                        updated = ps.executeUpdate();
                    }

                    if (updated == 0) {
                        con.rollback();
                        response.sendError(HttpServletResponse.SC_NOT_FOUND,
                                "Admin not found or cannot be updated");
                        return;
                    }

                    String deleteSQL =
                            "DELETE FROM admin_module_permission WHERE admin_id = ?";
                    try (PreparedStatement ps = con.prepareStatement(deleteSQL)) {
                        ps.setInt(1, adminId);
                        ps.executeUpdate();
                    }

                    if (permissions != null) {
                        String insertSQL =
                                "INSERT INTO admin_module_permission(admin_id, module_name) "
                                + "VALUES (?, ?)";
                        try (PreparedStatement ps = con.prepareStatement(insertSQL)) {
                            for (String permission : permissions) {
                                ps.setInt(1, adminId);
                                ps.setString(2, permission);
                                ps.addBatch();
                            }
                            ps.executeBatch();
                        }
                    }
                    con.commit();
                    response.sendRedirect("admin-management.html?success=updated");
                } 
                catch (Exception e) {
                    con.rollback();
                    throw e;
                }
            } 
            catch (Exception e) {
                e.printStackTrace();
                response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                        "Unable to update admin");
            }
        }
    }
