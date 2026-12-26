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

@WebServlet("/payments")
public class PaymentServlet extends HttpServlet {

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

        response.setContentType("text/html");
        response.setCharacterEncoding("UTF-8");

        String sql = "SELECT * FROM payment ORDER BY pay_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            PrintWriter out = response.getWriter();

            out.println("<!DOCTYPE html>");
            out.println("<html lang='en'>");
            out.println("<head>");
            out.println("<meta charset='UTF-8'>");
            out.println("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
            out.println("<title>Payment Records</title>");

            out.println("<style>");

            out.println("* { box-sizing: border-box; }");

            out.println("body {");
            out.println("font-family: Arial, sans-serif;");
            out.println("background: #f1f5f9;");
            out.println("margin: 0;");
            out.println("padding: 25px;");
            out.println("}");

            out.println("header {");
            out.println("background: #263849;");
            out.println("color: white;");
            out.println("padding: 20px;");
            out.println("text-align: center;");
            out.println("border-radius: 8px;");
            out.println("}");

            out.println(".container {");
            out.println("max-width: 1250px;");
            out.println("margin: 30px auto;");
            out.println("background: white;");
            out.println("padding: 25px;");
            out.println("border-radius: 10px;");
            out.println("box-shadow: 0 4px 12px rgba(0,0,0,0.08);");
            out.println("}");

            out.println("h2 { color: #263849; }");

            out.println(".table-wrapper { overflow-x: auto; }");

            out.println("table {");
            out.println("width: 100%;");
            out.println("border-collapse: collapse;");
            out.println("margin-top: 20px;");
            out.println("}");

            out.println("th {");
            out.println("background: #263849;");
            out.println("color: white;");
            out.println("padding: 13px;");
            out.println("text-align: center;");
            out.println("}");

            out.println("td {");
            out.println("padding: 12px;");
            out.println("border-bottom: 1px solid #e2e8f0;");
            out.println("text-align: center;");
            out.println("}");

            out.println("tr:hover { background: #f8fafc; }");

            out.println(".edit {");
            out.println("background: #2563eb;");
            out.println("color: white;");
            out.println("padding: 7px 12px;");
            out.println("border-radius: 5px;");
            out.println("text-decoration: none;");
            out.println("}");

            out.println(".delete {");
            out.println("background: #dc2626;");
            out.println("color: white;");
            out.println("padding: 7px 12px;");
            out.println("border: none;");
            out.println("border-radius: 5px;");
            out.println("cursor: pointer;");
            out.println("}");

            out.println(".back {");
            out.println("display: inline-block;");
            out.println("margin-top: 25px;");
            out.println("background: #263849;");
            out.println("color: white;");
            out.println("padding: 10px 18px;");
            out.println("border-radius: 6px;");
            out.println("text-decoration: none;");
            out.println("}");

            out.println(".add {");
            out.println("display: inline-block;");
            out.println("margin-top: 25px;");
            out.println("margin-right: 10px;");
            out.println("background: #2563eb;");
            out.println("color: white;");
            out.println("padding: 10px 18px;");
            out.println("border-radius: 6px;");
            out.println("text-decoration: none;");
            out.println("}");

            out.println(".empty {");
            out.println("text-align: center;");
            out.println("padding: 25px;");
            out.println("color: #64748b;");
            out.println("}");

            out.println("</style>");
            out.println("</head>");

            out.println("<body>");

            out.println("<header>");
            out.println("<h1>Hostel Management System</h1>");
            out.println("<p>Payment Records</p>");
            out.println("</header>");

            out.println("<div class='container'>");

            out.println("<h2>All Payment Details</h2>");

            out.println("<div class='table-wrapper'>");

            out.println("<table>");

            out.println("<tr>");
            out.println("<th>Payment ID</th>");
            out.println("<th>Student ID</th>");
            out.println("<th>Total Amount</th>");
            out.println("<th>Paid</th>");
            out.println("<th>Remaining</th>");
            out.println("<th>Payment Mode</th>");
            out.println("<th>Payment Status</th>");
            out.println("<th>Payment Date</th>");
            out.println("<th>Edit</th>");
            out.println("<th>Delete</th>");
            out.println("</tr>");

            boolean hasRecords = false;

            while (rs.next()) {

                hasRecords = true;

                int payId = rs.getInt("pay_id");

                out.println("<tr>");

                out.println("<td>" + payId + "</td>");
                out.println("<td>" + rs.getInt("std_id") + "</td>");
                out.println("<td>₹" + rs.getBigDecimal("amount") + "</td>");
                out.println("<td>₹" + rs.getBigDecimal("paid") + "</td>");
                out.println("<td>₹" + rs.getBigDecimal("remaining") + "</td>");
                out.println("<td>" + rs.getString("payment_mode") + "</td>");
                out.println("<td>" + rs.getString("payment_status") + "</td>");
                out.println("<td>" + rs.getDate("payment_date") + "</td>");

                out.println("<td>");
                out.println("<a class='edit' href='edit-payment?pay_id=" +
                            payId + "'>Edit</a>");
                out.println("</td>");

                out.println("<td>");

                out.println("<form action='delete-payment' method='post' " +
                            "onsubmit=\"return confirm('Are you sure you want to delete this payment?');\">");

                out.println("<input type='hidden' name='pay_id' value='" +
                            payId + "'>");

                out.println("<button class='delete' type='submit'>Delete</button>");

                out.println("</form>");

                out.println("</td>");

                out.println("</tr>");
            }

            if (!hasRecords) {
                out.println("<tr><td colspan='10' class='empty'>No payment records found.</td></tr>");
            }

            out.println("</table>");

            out.println("</div>");

            out.println("<a class='add' href='add-payment.html'>Add New Payment</a>");
            out.println("<a class='back' href='dashboard.html'>Back to Dashboard</a>");

            out.println("</div>");

            out.println("</body>");
            out.println("</html>");

        } catch (Exception e) {
            e.printStackTrace();
            throw new ServletException("Unable to display payment records.", e);
        }
    }
}