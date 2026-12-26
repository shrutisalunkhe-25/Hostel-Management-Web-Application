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

@WebServlet("/rooms")
public class RoomServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        // Check admin login
        HttpSession session = request.getSession(false);

        if (session == null ||
            session.getAttribute("adminUsername") == null) {

            response.sendRedirect("index.html");
            return;
        }

        response.setContentType("text/html");
        response.setCharacterEncoding("UTF-8");

        PrintWriter out = response.getWriter();

        // Retrieve all room records
        String sql = "SELECT room_no, hostel_id, room_type, " +
                     "capacity, current_count, fees " +
                     "FROM rooms ORDER BY room_no";

        // HTML Design
        out.println("<!DOCTYPE html>");
        out.println("<html lang='en'>");
        out.println("<head>");

        out.println("<meta charset='UTF-8'>");
        out.println("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
        out.println("<title>Room Records</title>");

        out.println("<style>");

        out.println("* { margin: 0; padding: 0; box-sizing: border-box; font-family: 'Segoe UI', Arial, sans-serif; }");

        out.println("body { background: #f1f5f9; padding: 30px; color: #1e293b; }");

        out.println(".container { max-width: 1100px; margin: auto; }");

        out.println(".header { background: #1e293b; color: white; padding: 25px; border-radius: 12px 12px 0 0; }");

        out.println(".header h1 { font-size: 25px; margin-bottom: 7px; }");

        out.println(".header p { color: #cbd5e1; font-size: 14px; }");

        out.println(".content { background: white; padding: 25px; border-radius: 0 0 12px 12px; box-shadow: 0 4px 15px #e2e8f0; }");

        out.println(".table-wrapper { overflow-x: auto; }");

        out.println("table { width: 100%; border-collapse: collapse; margin-top: 10px; min-width: 700px; }");

        out.println("th { background: #e2e8f0; color: #1e293b; padding: 14px; text-align: left; font-size: 14px; }");

        out.println("td { padding: 14px; border-bottom: 1px solid #e2e8f0; font-size: 14px; }");

        out.println("tr:hover { background: #f8fafc; }");

        out.println(".btn { display: inline-block; padding: 7px 13px; border-radius: 6px; text-decoration: none; font-size: 13px; font-weight: 600; border: none; cursor: pointer; }");

        out.println(".edit { background: #dbeafe; color: #1d4ed8; }");

        out.println(".delete { background: #fee2e2; color: #dc2626; }");

        out.println(".edit:hover { background: #bfdbfe; }");

        out.println(".delete:hover { background: #fecaca; }");

        out.println(".links { margin-top: 25px; display: flex; gap: 20px; flex-wrap: wrap; }");

        out.println(".links a { color: #2563eb; text-decoration: none; font-weight: 600; font-size: 14px; }");

        out.println(".links a:hover { text-decoration: underline; }");

        out.println("@media(max-width: 600px) { body { padding: 12px; } .content { padding: 15px; } }");

        out.println("</style>");
        out.println("</head>");

        out.println("<body>");

        out.println("<div class='container'>");

        out.println("<div class='header'>");
        out.println("<h1>🛏 Room Records</h1>");
        out.println("<p>View and manage hostel room information.</p>");
        out.println("</div>");

        out.println("<div class='content'>");

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new ServletException("Database connection failed.");
            }

            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                out.println("<div class='table-wrapper'>");
                out.println("<table>");

                out.println("<tr>");
                out.println("<th>Room Number</th>");
                out.println("<th>Hostel ID</th>");
                out.println("<th>Room Type</th>");
                out.println("<th>Capacity</th>");
                out.println("<th>Current Count</th>");
                out.println("<th>Fees (₹)</th>");
                out.println("<th>Actions</th>");
                out.println("</tr>");

                boolean hasRecords = false;

                while (rs.next()) {

                    hasRecords = true;

                    int roomNo = rs.getInt("room_no");

                    out.println("<tr>");

                    out.println("<td>" + roomNo + "</td>");
                    out.println("<td>" + rs.getInt("hostel_id") + "</td>");

                    out.println("<td>" +
                            escapeHtml(rs.getString("room_type")) +
                            "</td>");

                    out.println("<td>" + rs.getInt("capacity") + "</td>");

                    out.println("<td>" + rs.getInt("current_count") + "</td>");

                    out.println("<td>₹" + rs.getBigDecimal("fees") + "</td>");

                    // Edit button
                    out.println("<td>");

                    out.println("<a class='btn edit' href='edit-room?room_no=" +
                                roomNo + "'>Edit</a> ");

                    // Delete form
                    out.println("<form action='delete-room' method='post' style='display:inline;' " +
                            "onsubmit=\"return confirm('Are you sure you want to delete this room?');\">");

                    out.println("<input type='hidden' name='room_no' value='" +
                                roomNo + "'>");

                    out.println("<button type='submit' class='btn delete'>Delete</button>");

                    out.println("</form>");

                    out.println("</td>");

                    out.println("</tr>");
                }

                if (!hasRecords) {
                    out.println("<tr><td colspan='7' style='text-align:center;'>No room records found.</td></tr>");
                }

                out.println("</table>");
                out.println("</div>");
            }

        } catch (Exception e) {

            e.printStackTrace();

            out.println("<h3>Database Error</h3>");
            out.println("<p>Unable to load room records.</p>");
        }

        out.println("<div class='links'>");

        out.println("<a href='add-room.html'>+ Add New Room</a>");

        out.println("<a href='dashboard.html'>← Back to Dashboard</a>");

        out.println("</div>");

        out.println("</div>");
        out.println("</div>");

        out.println("</body>");
        out.println("</html>");
    }

    // Escape HTML characters
    private String escapeHtml(String value) {

        if (value == null) {
            return "";
        }

        return value.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#39;");
    }
}