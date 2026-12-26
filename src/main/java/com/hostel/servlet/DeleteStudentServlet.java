package com.hostel.servlet;

import java.io.IOException;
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

@WebServlet("/delete-student")
public class DeleteStudentServlet extends HttpServlet {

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

        try {
            int id = Integer.parseInt(request.getParameter("id"));
            // This receives the student ID from the URL.

            String sql = "DELETE FROM students WHERE std_id = ?";
            //This SQL query deletes a particular student from the database.

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, id);//replaces ? with the selected student ID.
                ps.executeUpdate();
                // executes the DELETE query
            }
            //After successful deletion, the admin returns to the student records page.
            response.sendRedirect("students");

        } catch (NumberFormatException e) {
            response.sendError(400, "Invalid student ID.");
        } catch (SQLException e) {
            throw new ServletException("Unable to delete student.", e);
        }
    }
}