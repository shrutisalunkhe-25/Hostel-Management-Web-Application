package com.hostel.servlet;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;

import com.hostel.config.DBConnection;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/update-room")
public class UpdateRoomServlet extends HttpServlet {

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
            int hostelId = Integer.parseInt(request.getParameter("hostel_id"));
            String roomType = request.getParameter("room_type");
            int capacity = Integer.parseInt(request.getParameter("capacity"));
            BigDecimal fees = new BigDecimal(request.getParameter("fees"));

            if (roomNo <= 0 || hostelId <= 0 ||
                capacity <= 0 || fees.compareTo(BigDecimal.ZERO) < 0) {
                response.sendError(400, "Invalid room details.");
                return;
            }

            String sql = "UPDATE rooms SET hostel_id = ?, room_type = ?, " +
                         "capacity = ?, fees = ? " +
                         "WHERE room_no = ? AND current_count <= ?";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, hostelId);
                ps.setString(2, roomType);
                ps.setInt(3, capacity);
                ps.setBigDecimal(4, fees);
                ps.setInt(5, roomNo);
                ps.setInt(6, capacity);

                int rows = ps.executeUpdate();

                if (rows > 0) {
                    response.sendRedirect("rooms");
                } else {
                    response.sendError(400,
                        "Room not found or capacity is less than current occupancy.");
                }
            }

        } catch (NumberFormatException e) {
            response.sendError(400, "Invalid room details.");
        } catch (Exception e) {
            e.printStackTrace();
            throw new ServletException("Unable to update room.", e);
        }
    }
}