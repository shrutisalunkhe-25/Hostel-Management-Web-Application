package com.hostel.servlet;

import java.io.IOException; //used when i/o operation produces an error
import java.io.PrintWriter; //used to send text or HTML response to the browser 
import java.sql.Connection; //establishes a connection to the PostegreSQL database 
import java.sql.PreparedStatement; //executes SQL queries safely with parameters
import java.sql.ResultSet; //Stroes the result returned an SQL SELELCT queary
import java.util.HashSet;
import java.util.Set;

import com.hostel.config.DBConnection; // Import our main DBConnection class
import org.mindrot.jbcrypt.BCrypt; // This imports the BCrypt library, which helps us securely store passwords

//These classes help Java communicate with the browser through Tomcat.
import jakarta.servlet.ServletException; //handales servlet related errors
import jakarta.servlet.annotation.WebServlet;//Maps the URL to  servlet
import jakarta.servlet.http.HttpServlet;//provides servlet functionallity for http
import jakarta.servlet.http.HttpServletRequest;//Recieves the borwser data
import jakarta.servlet.http.HttpServletResponse;//sends responces to browser
import jakarta.servlet.http.HttpSession;//manages user session data

@WebServlet("/login")
// class specific end point
public class LoginServlet extends HttpServlet {
    @Override  // It tells java that we are providing our own implementation of the inherited doPost() method
    protected void doPost(HttpServletRequest request,HttpServletResponse response)
            throws ServletException, IOException{

        // Receive username from HTML form
        String username = request.getParameter("username");//Request : recieves information sent by the browser
        // Receive password from HTML form
        String password = request.getParameter("password");

        // Send response to browser
        response.setContentType("text/html");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();//response : sends information back to the browser

        if (username == null || username.isBlank()
                || password == null || password.isBlank()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.println("<h2>Username and password are required.</h2>");
            return;
        }

        // This SQL query searches for the admin's password hash.
        String sql = "SELECT admin_id, password_hash, is_main_admin FROM public.admin_user WHERE username = ?";

        try (Connection con = DBConnection.getConnection()) {
            //This condition checks that situation and raise an exception if the connection is unsuccessful 
            // instead of trying to execute the query without a connection
            if (con == null) {
                throw new java.sql.SQLException("Database connection is unavailable");
            }

            try (PreparedStatement statement = con.prepareStatement(sql)) {
                statement.setString(1, username);

                try (ResultSet result = statement.executeQuery()) {
                    if (result.next()) {
                        String passwordHash = result.getString("password_hash");

                        //This line checks weather the pass entered by the admin matches the stored BCrypt hash
                        if (passwordHash != null && BCrypt.checkpw(password, passwordHash)) {

                            //Session helps the application remember that an admin has logged in
                            // so they don't have to log in again on every page.

                            int adminId = result.getInt("admin_id");
                            Boolean isMainAdmin = result.getBoolean("is_main_admin");

                            Set<String> permissions = new HashSet<>();

                            if(!isMainAdmin)
                            {
                                String permissionSQL = "SELECT module_name FROM admin_module_permission " +
                                                        "WHERE admin_id = ?";

                                try(PreparedStatement ps = con.prepareStatement(permissionSQL))
                                {
                                    ps.setInt(1, adminId);

                                    try(ResultSet rs = ps.executeQuery())
                                    {
                                        while(rs.next())
                                        {
                                            permissions.add(rs.getString("module_name"));
                                        }
                                    }
                                }
                            }

                            HttpSession session = request.getSession();
                            session.setAttribute("adminId", adminId);
                            session.setAttribute("adminUsername", username);
                            session.setAttribute("isMainAdmin", isMainAdmin);
                            session.setAttribute("permissions", permissions);

                            response.sendRedirect("dashboard.html");
                            return;
                        }
                    }
                }
                //This sets HTTP status code 401 meaning the login was not authorized 
                // sends a message to the browser indicating that the username or password is invalid.
                response.sendRedirect("index.html?error=invalid");
                return;
            }
        } 
        catch (java.sql.SQLException | IllegalArgumentException e) {//this catches exceptions that occur inside the try block
            e.printStackTrace(); // prints the deatailed error in the Tomcat console
            //This helps developers identify problems

            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            //Browser receives a general error message
            out.println("<h2>Login is temporarily unavailable.</h2>");
        }
    }
}
