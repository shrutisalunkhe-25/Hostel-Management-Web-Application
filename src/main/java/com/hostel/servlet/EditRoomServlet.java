package com.hostel.servlet;

import java.io.IOException;
import java.io.PrintWriter;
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

@WebServlet("/edit-room")
public class EditRoomServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null ||
            session.getAttribute("adminUsername") == null) {
            response.sendRedirect("index.html");
            return;
        }

        int roomNo = Integer.parseInt(request.getParameter("room_no"));

        response.setContentType("text/html");
        response.setCharacterEncoding("UTF-8");

        PrintWriter out = response.getWriter();

        String sql = "SELECT * FROM rooms WHERE room_no = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, roomNo);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    out.println("<!DOCTYPE html>");
                    out.println("<html lang='en'>");
                    out.println("<head>");
                    out.println("<meta charset='UTF-8'>");
                    out.println("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
                    out.println("<title>Edit Room</title>");

                    out.println("<style>");

                    out.println("* { box-sizing: border-box; }");

                    out.println("body {");
                    out.println("font-family: Arial, sans-serif;");
                    out.println("background: #f1f5f9;");
                    out.println("margin: 0;");
                    out.println("padding: 30px 15px;");
                    out.println("}");

                    out.println(".header {");
                    out.println("background: #263849;");
                    out.println("color: white;");
                    out.println("padding: 20px;");
                    out.println("text-align: center;");
                    out.println("border-radius: 8px;");
                    out.println("}");

                    out.println(".container {");
                    out.println("max-width: 550px;");
                    out.println("margin: 30px auto;");
                    out.println("background: white;");
                    out.println("padding: 30px;");
                    out.println("border-radius: 10px;");
                    out.println("box-shadow: 0 4px 12px rgba(0,0,0,0.08);");
                    out.println("}");

                    out.println("h2 { color: #263849; margin-top: 0; }");

                    out.println("label {");
                    out.println("display: block;");
                    out.println("margin-top: 18px;");
                    out.println("margin-bottom: 7px;");
                    out.println("font-weight: bold;");
                    out.println("color: #334155;");
                    out.println("}");

                    out.println("input, select {");
                    out.println("width: 100%;");
                    out.println("padding: 11px;");
                    out.println("border: 1px solid #cbd5e1;");
                    out.println("border-radius: 6px;");
                    out.println("font-size: 15px;");
                    out.println("}");

                    out.println("input:focus, select:focus {");
                    out.println("outline: none;");
                    out.println("border-color: #2563eb;");
                    out.println("}");

                    out.println(".btn {");
                    out.println("width: 100%;");
                    out.println("margin-top: 25px;");
                    out.println("padding: 12px;");
                    out.println("background: #263849;");
                    out.println("color: white;");
                    out.println("border: none;");
                    out.println("border-radius: 6px;");
                    out.println("font-size: 16px;");
                    out.println("cursor: pointer;");
                    out.println("}");

                    out.println(".btn:hover { background: #36536b; }");

                    out.println(".back {");
                    out.println("display: block;");
                    out.println("text-align: center;");
                    out.println("margin-top: 20px;");
                    out.println("color: #2563eb;");
                    out.println("text-decoration: none;");
                    out.println("}");

                    out.println(".back:hover { text-decoration: underline; }");

                    out.println("</style>");
                    out.println("</head>");

                    out.println("<body>");

                    out.println("<div class='header'>");
                    out.println("<h1>Edit Room Details</h1>");
                    out.println("</div>");

                    out.println("<div class='container'>");
                    out.println("<h2>Update Room Information</h2>");

                    out.println("<form action='update-room' method='post'>");

                    out.println("<input type='hidden' name='room_no' value='" +
                                rs.getInt("room_no") + "'>");

                    out.println("<label>Room Number</label>");
                    out.println("<input type='number' value='" +
                                rs.getInt("room_no") + "' disabled>");

                    out.println("<label>Hostel ID</label>");
                    out.println("<input type='number' name='hostel_id' min='1' value='" +
                                rs.getInt("hostel_id") + "' required>");

                    out.println("<label>Room Type</label>");
                    out.println("<select name='room_type' required>");

                    out.println("<option value='single' " +
                                ("single".equals(rs.getString("room_type")) ? "selected" : "") +
                                ">Single</option>");

                    out.println("<option value='double' " +
                                ("double".equals(rs.getString("room_type")) ? "selected" : "") +
                                ">Double</option>");

                    out.println("<option value='triple' " +
                                ("triple".equals(rs.getString("room_type")) ? "selected" : "") +
                                ">Triple</option>");

                    out.println("</select>");

                    out.println("<label>Capacity</label>");
                    out.println("<input type='number' name='capacity' min='1' value='" +
                                rs.getInt("capacity") + "' required>");

                    out.println("<label>Room Fees (₹)</label>");
                    out.println("<input type='number' name='fees' min='0' step='0.01' value='" +
                                rs.getBigDecimal("fees") + "' required>");

                    out.println("<button type='submit' class='btn'>Update Room</button>");

                    out.println("</form>");

                    out.println("<a href='rooms' class='back'>Back to Room Records</a>");

                    out.println("</div>");
                    out.println("</body>");
                    out.println("</html>");

                } else {
                    response.sendError(404, "Room not found.");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            throw new ServletException("Unable to load room details.", e);
        }
    }
}