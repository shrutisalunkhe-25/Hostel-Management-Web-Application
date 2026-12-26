//Save new data
package com.hostel.servlet;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Date;

import com.hostel.config.DBConnection;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/update-student")
public class UpdateStudentServlet extends HttpServlet{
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
        //This receives the Student ID, updated name and course from the HTML form.
        // The same process is used for room number, academic year, contact number and admission date.

        int id = Integer.parseInt(request.getParameter("std_id"));
        String name = request.getParameter("std_name");
        int room = Integer.parseInt(request.getParameter("room_no"));
        String course = request.getParameter("course");
        int year = Integer.parseInt(request.getParameter("acadmic_year"));
        String contact = request.getParameter("contact_no");
        Date admissionDate = Date.valueOf(request.getParameter("admission_date"));

        //This query updates the studets information
        String sql = "UPDATE students SET room_no=?, std_name=?, course=?, " +
                     "acadmic_year=?, contact_no=?, addmission_date=? " +
                     "WHERE std_id=?";
        //  The WHERE std_id=? condition ensures that only the selected student's record is updated.

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, room);
            ps.setString(2, name);
            ps.setString(3, course);
            ps.setInt(4, year);
            ps.setString(5, contact);
            ps.setDate(6, admissionDate);
            ps.setInt(7, id);

            //Executes the update query
            ps.executeUpdate();

            response.sendRedirect("students");
            //The browser returns the student Records

        } catch (SQLException e) {
            throw new ServletException("Unable to update student.", e);
        }
    }
}
