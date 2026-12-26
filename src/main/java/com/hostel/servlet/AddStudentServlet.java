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

@WebServlet("/add-student")
public class AddStudentServlet extends HttpServlet{
    @Override
    protected void doPost(HttpServletRequest request,
                            HttpServletResponse response)
                    throws ServletException, IOException{
         
        //check whether the admin is logged in or not
        HttpSession session = request.getSession(false);

        if(session == null || session.getAttribute("adminUsername") == null)
        {
            response.sendRedirect("index.html");
            return;
        }
        response.setContentType("text/html");
        response.setCharacterEncoding("UTF-8");

        // get form data
        String name = request.getParameter("std_name");
        String roomText = request.getParameter("room_no");
        String course = request.getParameter("course");
        String yearText = request.getParameter("acadmic_year");
        String contact = request.getParameter("contact_no");
        String admissionDateText = request.getParameter("admission_date");

        try{
            int roomNo = Integer.parseInt(roomText);
            int academicYear = Integer.parseInt(yearText);
            Date admissionDate = Date.valueOf(admissionDateText);

            if(roomNo <= 0 || academicYear < 1 || academicYear > 3)
            {
                response.sendError(400, "Invalid room no or Academic year.");
                return;
            }

            String sql = "INSERT INTO students " +
                        "(room_no, std_name, course, acadmic_year, contact_no, addmission_date) " +
                        "VALUES(?, ?, ?, ?, ?, ?)";

            try(Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)){

                    ps.setInt(1, roomNo);
                    ps.setString(2, name);
                    ps.setString(3, course);
                    ps.setInt(4, academicYear);
                    ps.setString(5, contact);
                    ps.setDate(6, admissionDate);

                    int rows = ps.executeUpdate();

                    if(rows > 0)
                    {
                        response.sendRedirect("students");
                    }
            }
        }
        catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid room number or academic year.");
        }
        catch (IllegalArgumentException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid admission date.");
        }
        catch (SQLException e) {
            throw new ServletException("Unable to add student: check room no and database details");
        }
    }
}
