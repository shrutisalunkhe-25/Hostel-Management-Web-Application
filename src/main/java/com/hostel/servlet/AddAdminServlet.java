
package com.hostel.servlet;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;

import com.hostel.config.*;
import jakarta.servlet.*;
import jakarta.servlet.annotation.*;
import jakarta.servlet.http.*;

@WebServlet("/add-admin")
public class AddAdminServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if(session == null ||
            !Boolean.TRUE.equals(session.getAttribute("isMainAdmin")))
        {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, 
                "Only Main Admin can create admin accounts");

                return;
        }

        String username = request.getParameter("username");
        String password = request.getParameter("password");

        String[] permissions = request.getParameterValues("permissions");
        //Why String[] for permissions? Because an admin can have access to multiple modules.

        if (username == null || username.isBlank()
                || password == null || password.isBlank()) {
            response.sendError(400, "Username and password are required.");
            return;
        }

        String hashedPassword =
                PasswordGenerator.generateHash(password);
                //converts the original pass into the secure BCrypt hash

        String sql = "INSERT INTO admin_user (username, password_hash) VALUES (?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new Exception("Database connection failed.");
            }

            con.setAutoCommit(false);//Here we use transaction like commit and rollback

            // We want two operations to succeed together:
            //1. Create the admin account.
            //2. Save the admin's permissions.

            try {
                int adminId;

                try (PreparedStatement ps = con.prepareStatement(
                        sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

                    ps.setString(1, username);
                    ps.setString(2, hashedPassword);
                    ps.executeUpdate();

                    try (var rs = ps.getGeneratedKeys()) {
                        if (!rs.next()) {
                            throw new Exception("Admin ID not generated.");
                        }
                        adminId = rs.getInt(1);
                    }
                }

                String permissionSQL =
                        "INSERT INTO admin_module_permission (admin_id, module_name) VALUES (?, ?)";

                if (permissions != null) {
                    try (PreparedStatement ps =
                            con.prepareStatement(permissionSQL)) {

                        for (String permission : permissions) {

                            if (!permission.equals("students")
                                    && !permission.equals("rooms")
                                    && !permission.equals("payments")) {
                                throw new Exception("Invalid permission.");
                            }

                            ps.setInt(1, adminId);
                            ps.setString(2, permission);
                            ps.addBatch();
                            //Add multiple SQL operations to a batch
                        }

                        ps.executeBatch();
                    }
                }

                con.commit();
                //If both conditiond succeed 
                //saves the transaction changes

                response.sendRedirect(
                        "admin-management.html?success=added");

            } catch (Exception e) {
                con.rollback();
                //If something fails
                //cancels transaction changes
                throw e;
            }

        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(500,
                    "Unable to create admin account.");
        }
    }
}
