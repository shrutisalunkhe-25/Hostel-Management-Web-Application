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

@WebServlet("/edit-payment")
public class EditPaymentServlet extends HttpServlet {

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
            int payId = Integer.parseInt(request.getParameter("pay_id"));

            String sql = "SELECT * FROM payment WHERE pay_id = ?";

            response.setContentType("text/html");
            response.setCharacterEncoding("UTF-8");

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, payId);

                try (ResultSet rs = ps.executeQuery()) {

                    PrintWriter out = response.getWriter();

                    if (rs.next()) {

                        out.println("<!DOCTYPE html>");
                        out.println("<html lang='en'>");
                        out.println("<head>");

                        out.println("<meta charset='UTF-8'>");
                        out.println("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
                        out.println("<title>Edit Payment</title>");

                        out.println("<style>");

                        out.println("* { box-sizing: border-box; }");

                        out.println("body {");
                        out.println("font-family: Arial, sans-serif;");
                        out.println("background: #f1f5f9;");
                        out.println("margin: 0;");
                        out.println("padding: 30px 15px;");
                        out.println("}");

                        out.println("header {");
                        out.println("background: #263849;");
                        out.println("color: white;");
                        out.println("text-align: center;");
                        out.println("padding: 20px;");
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

                        out.println("input {");
                        out.println("width: 100%;");
                        out.println("padding: 11px;");
                        out.println("border: 1px solid #cbd5e1;");
                        out.println("border-radius: 6px;");
                        out.println("font-size: 15px;");
                        out.println("}");

                        out.println("input:focus {");
                        out.println("outline: none;");
                        out.println("border-color: #2563eb;");
                        out.println("}");

                        out.println("button {");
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

                        out.println("button:hover { background: #36536b; }");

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

                        out.println("<header>");
                        out.println("<h1>Hostel Management System</h1>");
                        out.println("<p>Edit Payment Details</p>");
                        out.println("</header>");

                        out.println("<div class='container'>");

                        out.println("<h2>Update Payment Information</h2>");

                        out.println("<form action='update-payment' method='post'>");

                        out.println("<input type='hidden' name='pay_id' value='" +
                                    rs.getInt("pay_id") + "'>");

                        out.println("<label>Student ID</label>");
                        out.println("<input type='number' name='std_id' min='1' value='" +
                                    rs.getInt("std_id") + "' required>");

                        out.println("<label>Total Amount (₹)</label>");
                        out.println("<input type='number' name='amount' min='0.01' step='0.01' value='" +
                                    rs.getBigDecimal("amount") + "' required>");

                        out.println("<label>Paid Amount (₹)</label>");
                        out.println("<input type='number' name='paid' min='0' step='0.01' value='" +
                                    rs.getBigDecimal("paid") + "' required>");

                        out.println("<label>Payment Mode</label>");
                        out.println("<input type='text' name='payment_mode' maxlength='20' value='" +
                                    rs.getString("payment_mode") + "' required>");

                        out.println("<label>Payment Status</label>");
                        out.println("<input type='text' name='payment_status' maxlength='20' value='" +
                                    rs.getString("payment_status") + "' required>");

                        out.println("<label>Payment Date</label>");
                        out.println("<input type='date' name='payment_date' value='" +
                                    rs.getDate("payment_date") + "' required>");

                        out.println("<button type='submit'>Update Payment</button>");

                        out.println("</form>");

                        out.println("<a href='payments' class='back'>Back to Payment Records</a>");

                        out.println("</div>");

                        out.println("</body>");
                        out.println("</html>");

                    } else {
                        response.sendError(404, "Payment record not found.");
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            throw new ServletException("Unable to edit payment.", e);
        }
    }
}