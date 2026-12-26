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

@WebServlet("/students")
public class StudentServlet extends HttpServlet {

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

        String sql = "SELECT std_id, room_no, std_name, course, " +
                     "acadmic_year, contact_no, addmission_date " +
                     "FROM students ORDER BY std_id";

        PrintWriter out = response.getWriter();

        // HTML Design
        out.println("<!DOCTYPE html>");
        out.println("<html lang='en'>");
        out.println("<head>");
        out.println("<meta charset='UTF-8'>");
        out.println("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
        out.println("<title>Student Records</title>");

        out.println("<style>");

        out.println("* { box-sizing: border-box; margin: 0; padding: 0; font-family: 'Segoe UI', Arial, sans-serif; }");

        out.println("body { background: #f1f5f9; padding: 30px; color: #1e293b; }");

        out.println(".container { max-width: 1200px; margin: auto; }");

        out.println(".header { background: #1e293b; color: white; padding: 25px; border-radius: 12px 12px 0 0; }");

        out.println(".header h1 { font-size: 25px; margin-bottom: 7px; }");

        out.println(".header p { color: #cbd5e1; font-size: 14px; }");

        out.println(".content { background: white; padding: 25px; border-radius: 0 0 12px 12px; box-shadow: 0 4px 15px #e2e8f0; }");

        out.println(".table-wrapper { overflow-x: auto; }");

        out.println("table { width: 100%; border-collapse: collapse; margin-top: 10px; min-width: 850px; }");

        out.println("th { background: #e2e8f0; color: #1e293b; padding: 14px; text-align: left; font-size: 14px; }");

        out.println("td { padding: 13px; border-bottom: 1px solid #e2e8f0; font-size: 14px; }");

        out.println("tr:hover { background: #f8fafc; }");

        out.println(".btn { display: inline-block; padding: 7px 13px; border-radius: 6px; text-decoration: none; font-size: 13px; font-weight: 600; }");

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
        out.println("<h1>👨‍🎓 Student Records</h1>");
        out.println("<p>View and manage registered student information.</p>");
        out.println("</div>");

        out.println("<div class='content'>");

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new ServletException("Database connection failed");
            }

            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                out.println("<div class='table-wrapper'>");
                out.println("<table>");

                out.println("<tr>");
                out.println("<th>ID</th>");
                out.println("<th>Room</th>");
                out.println("<th>Name</th>");
                out.println("<th>Course</th>");
                out.println("<th>Academic Year</th>");
                out.println("<th>Contact No</th>");
                out.println("<th>Admission Date</th>");
                out.println("<th>Actions</th>");
                out.println("</tr>");

                boolean hasRecords = false;

                while (rs.next()) {

                    hasRecords = true;

                    int studentId = rs.getInt("std_id");

                    out.println("<tr>");

                    out.println("<td>" + studentId + "</td>");
                    out.println("<td>" + rs.getInt("room_no") + "</td>");

                    out.println("<td>" + escapeHtml(rs.getString("std_name")) + "</td>");

                    out.println("<td>" + escapeHtml(rs.getString("course")) + "</td>");

                    out.println("<td>" + rs.getInt("acadmic_year") + "</td>");

                    out.println("<td>" + escapeHtml(rs.getString("contact_no")) + "</td>");

                    out.println("<td>" + rs.getDate("addmission_date") + "</td>");

                    // Edit and Delete buttons
                    out.println("<td>");

                    out.println("<a class='btn edit' href='edit-student?id=" +
                                studentId + "'>Edit</a> ");

                    out.println("<a class='btn delete' href='delete-student?id=" +
                                studentId + "' onclick=\"return confirm('Are you sure you want to delete this student?');\">Delete</a>");

                    out.println("</td>");

                    out.println("</tr>");
                }

                if (!hasRecords) {
                    out.println("<tr><td colspan='8' style='text-align:center;'>No student records found.</td></tr>");
                }

                out.println("</table>");
                out.println("</div>");
            }

        } catch (Exception e) {

            e.printStackTrace();

            out.println("<h3>Database Error</h3>");
            out.println("<p>" + escapeHtml(e.getMessage()) + "</p>");
        }

        out.println("<div class='links'>");

        out.println("<a href='add-student.html'>+ Add New Student</a>");

        out.println("<a href='dashboard.html'>← Back to Dashboard</a>");

        out.println("</div>");

        out.println("</div>");
        out.println("</div>");

        out.println("</body>");
        out.println("</html>");
    }

    // Protect database text from HTML injection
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