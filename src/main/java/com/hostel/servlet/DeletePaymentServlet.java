package com.hostel.servlet;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;

import com.hostel.config.DBConnection;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/delete-payment")
public class DeletePaymentServlet extends HttpServlet {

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
            int payId = Integer.parseInt(
                request.getParameter("pay_id")
            );

            String sql = "DELETE FROM payment WHERE pay_id = ?";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, payId);//Provides the selected payment ID

                int rows = ps.executeUpdate();

                if (rows > 0) {
                    response.sendRedirect("payments");
                } else {
                    response.getWriter().println(
                        "Payment record not found."
                    );
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            response.getWriter().println(
                "Unable to delete payment record."
            );
        }
    }
}