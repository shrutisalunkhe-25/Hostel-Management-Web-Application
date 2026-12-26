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

@WebServlet("/delete-room")
public class DeleteRoomServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null ||
            session.getAttribute("adminUsername") == null) {
            response.sendRedirect("index.html");
            return;
        }

        try {
            int roomNo = Integer.parseInt(request.getParameter("room_no"));

            String sql = "DELETE FROM rooms WHERE room_no = ?";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, roomNo);

                int rows = ps.executeUpdate();

                if (rows > 0) {
                    response.sendRedirect("rooms");
                } else {
                    response.sendError(404, "Room not found.");
                }
            }

        } catch (NumberFormatException e) {
            response.sendError(400, "Invalid room number.");
        } catch (Exception e) {
            e.printStackTrace();
            throw new ServletException("Unable to delete room.", e);
        }
    }
}