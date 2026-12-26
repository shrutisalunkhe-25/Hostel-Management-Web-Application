package com.hostel.servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import com.hostel.config.DBConnection;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

@WebServlet("/edit-student")
public class EditStudentServlet extends HttpServlet {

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

        int id;

        try {
            id = Integer.parseInt(request.getParameter("id"));

        } catch (NumberFormatException e) {
            response.sendError(400, "Invalid student ID.");
            return;
        }

        // Retrieve selected student details
        String sql = "SELECT * FROM students WHERE std_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    response.setContentType("text/html");
                    response.setCharacterEncoding("UTF-8");

                    PrintWriter out = response.getWriter();

                    out.println("<!DOCTYPE html>");
                    out.println("<html lang='en'>");
                    out.println("<head>");

                    out.println("<meta charset='UTF-8'>");
                    out.println("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
                    out.println("<title>Edit Student</title>");

                    // CSS Design
                    out.println("<style>");

                    out.println("* { margin: 0; padding: 0; box-sizing: border-box; font-family: 'Segoe UI', Arial, sans-serif; }");

                    out.println("body { background: #f1f5f9; padding: 30px 15px; color: #1e293b; }");

                    out.println(".container { max-width: 650px; margin: auto; }");

                    out.println(".header { background: #1e293b; color: white; padding: 25px; border-radius: 12px 12px 0 0; }");

                    out.println(".header h1 { font-size: 25px; margin-bottom: 7px; }");

                    out.println(".header p { color: #cbd5e1; font-size: 14px; }");

                    out.println(".form-box { background: white; padding: 30px; border-radius: 0 0 12px 12px; box-shadow: 0 4px 15px #e2e8f0; }");

                    out.println(".form-group { margin-bottom: 20px; }");

                    out.println("label { display: block; margin-bottom: 8px; font-size: 14px; font-weight: 600; color: #334155; }");

                    out.println("input { width: 100%; padding: 12px; border: 1px solid #cbd5e1; border-radius: 7px; font-size: 14px; outline: none; }");

                    out.println("input:focus { border-color: #2563eb; box-shadow: 0 0 0 3px rgba(37,99,235,0.1); }");

                    out.println(".submit-btn { width: 100%; padding: 13px; background: #1e293b; color: white; border: none; border-radius: 7px; font-size: 15px; font-weight: 600; cursor: pointer; }");

                    out.println(".submit-btn:hover { background: #2563eb; }");

                    out.println(".links { display: flex; justify-content: space-between; flex-wrap: wrap; gap: 12px; margin-top: 25px; }");

                    out.println(".links a { color: #2563eb; text-decoration: none; font-size: 14px; font-weight: 600; }");

                    out.println(".links a:hover { text-decoration: underline; }");

                    out.println("@media(max-width:500px) { .form-box { padding: 22px; } }");

                    out.println("</style>");
                    out.println("</head>");

                    out.println("<body>");

                    out.println("<div class='container'>");

                    out.println("<div class='header'>");
                    out.println("<h1>✏️ Edit Student Details</h1>");
                    out.println("<p>Update the selected student's information.</p>");
                    out.println("</div>");

                    out.println("<div class='form-box'>");

                    // Update form
                    out.println("<form action='update-student' method='post'>");

                    out.println("<input type='hidden' name='std_id' value='" + id + "'>");

                    out.println("<div class='form-group'>");
                    out.println("<label>Student Name</label>");
                    out.println("<input type='text' name='std_name' maxlength='20' value='" +
                            escapeHtml(rs.getString("std_name")) + "' required>");
                    out.println("</div>");

                    out.println("<div class='form-group'>");
                    out.println("<label>Room Number</label>");
                    out.println("<input type='number' name='room_no' min='1' value='" +
                            rs.getInt("room_no") + "' required>");
                    out.println("</div>");

                    out.println("<div class='form-group'>");
                    out.println("<label>Course</label>");
                    out.println("<input type='text' name='course' maxlength='20' value='" +
                            escapeHtml(rs.getString("course")) + "' required>");
                    out.println("</div>");

                    out.println("<div class='form-group'>");
                    out.println("<label>Academic Year</label>");
                    out.println("<input type='number' name='acadmic_year' min='1' max='3' value='" +
                            rs.getInt("acadmic_year") + "' required>");
                    out.println("</div>");

                    out.println("<div class='form-group'>");
                    out.println("<label>Contact Number</label>");
                    out.println("<input type='text' name='contact_no' maxlength='15' value='" +
                            escapeHtml(rs.getString("contact_no")) + "' required>");
                    out.println("</div>");

                    out.println("<div class='form-group'>");
                    out.println("<label>Admission Date</label>");
                    out.println("<input type='date' name='admission_date' value='" +
                            rs.getDate("addmission_date") + "' required>");
                    out.println("</div>");

                    out.println("<button type='submit' class='submit-btn'>Update Student</button>");

                    out.println("</form>");

                    out.println("<div class='links'>");
                    out.println("<a href='students'>← Student Records</a>");
                    out.println("<a href='dashboard.html'>Back to Dashboard</a>");
                    out.println("</div>");

                    out.println("</div>");
                    out.println("</div>");

                    out.println("</body>");
                    out.println("</html>");

                } else {

                    response.sendError(404, "Student not found.");
                }
            }

        } catch (Exception e) {

            throw new ServletException("Unable to load student details.", e);
        }
    }

    // Escape special HTML characters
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