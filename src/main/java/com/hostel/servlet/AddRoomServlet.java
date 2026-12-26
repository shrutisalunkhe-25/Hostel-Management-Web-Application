package com.hostel.servlet;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import com.hostel.config.DBConnection;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/add-room")
public class AddRoomServlet extends HttpServlet {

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
            //Gets the room details entered in the HTML form
            int roomNo = Integer.parseInt(request.getParameter("room_no"));
            int hostelId = Integer.parseInt(request.getParameter("hostel_id"));
            String roomType = request.getParameter("room_type");
            int capacity = Integer.parseInt(request.getParameter("capacity"));
            BigDecimal fees = new BigDecimal(request.getParameter("fees"));

            if (roomNo <= 0 || capacity <= 0 || fees.compareTo(BigDecimal.ZERO) < 0) {
                response.sendError(400, "Invalid room details.");
                return;
            }

            String sql = "INSERT INTO rooms " +
                         "(room_no, hostel_id, room_type, capacity, current_count, fees) " +
                         "VALUES (?, ?, ?, ?, ?, ?)";
                //Inserts the new room into the pSQL

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, roomNo);
                ps.setInt(2, hostelId);
                ps.setString(3, roomType);
                ps.setInt(4, capacity);
                // A newly created room starts with zero occupied beds
                ps.setInt(5, 0);
                ps.setBigDecimal(6, fees);

                ps.executeUpdate();
                //Executes the INSERT operation

                response.sendRedirect("rooms");
                //After adding a room, the administrator will be redirected to the Room Records page. 
                // We'll create that servlet next.

            }

        } catch (NumberFormatException e) {
            response.sendError(400, "Invalid room number or capacity.");
        } catch (SQLException e) {
            e.printStackTrace();
            throw new ServletException("Unable to add room.", e);
        }
    }
}