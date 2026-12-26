package com.hostel.servlet;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;

import com.hostel.config.DBConnection;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/add-payment")
public class AddPaymentServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null ||
            session.getAttribute("adminUsername") == null) {

            response.sendRedirect("login.html");
            return;
        }

        try {
            //request.getParameter() receives values entered in the HTML form.
            int stdId = Integer.parseInt(request.getParameter("std_id"));

            BigDecimal amount =
                new BigDecimal(request.getParameter("amount"));

            BigDecimal paid =
                new BigDecimal(request.getParameter("paid"));

            String paymentMode =
                request.getParameter("payment_mode");

            String paymentStatus =
                request.getParameter("payment_status");

            Date paymentDate =
                Date.valueOf(request.getParameter("payment_date"));
                // We use BigDecimal for money because it handles decimal values more accurately than double

            if (amount.compareTo(BigDecimal.ZERO) <= 0 ||
                paid.compareTo(BigDecimal.ZERO) < 0 ||
                paid.compareTo(amount) > 0) {

                response.getWriter().println("Invalid payment amount.");
                return;
            }

            BigDecimal remaining = amount.subtract(paid);
            //Calculates how much money is still pending

            String sql = "INSERT INTO payment " +
                "(std_id, amount, paid, remaining, payment_mode, " +
                "payment_status, payment_date) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";
                //Inserts new payment records intp the payment table

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, stdId);
                ps.setBigDecimal(2, amount);
                ps.setBigDecimal(3, paid);
                ps.setBigDecimal(4, remaining);
                ps.setString(5, paymentMode);
                ps.setString(6, paymentStatus);
                ps.setDate(7, paymentDate);

                ps.executeUpdate();
                //Executes the INSERT query and saves the payment record in PSQL
            }

            response.sendRedirect("payments");

        } catch (Exception e) {
            e.printStackTrace();
            response.getWriter().println(
                "Unable to add payment. Please check the details."
            );
        }
    }
}