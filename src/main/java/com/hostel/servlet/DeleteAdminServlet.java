
package com.hostel.servlet;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;

import com.hostel.config.DBConnection;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/delete-admin")
public class DeleteAdminServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        // Check Main Admin access
        HttpSession session = request.getSession(false);

        if (session == null ||
                !Boolean.TRUE.equals(session.getAttribute("isMainAdmin"))) {

            response.sendError(403,
                    "Only Main Admin can delete admins.");
            return;
        }

        // Get admin ID
        String id = request.getParameter("adminId");

        try {
            int adminId = Integer.parseInt(id);

            String sql = "DELETE FROM admin_user " +
                         "WHERE admin_id = ? AND is_main_admin = FALSE";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, adminId);

                int result = ps.executeUpdate();

                if (result > 0) {
                    response.sendRedirect(
                            "admin-management.html?success=deleted");
                } else {
                    response.sendError(404,
                            "Admin not found or cannot be deleted.");
                }
            }

        } catch (NumberFormatException e) {
            response.sendError(400, "Invalid admin ID.");
        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(500, "Unable to delete admin.");
        }
    }
}
