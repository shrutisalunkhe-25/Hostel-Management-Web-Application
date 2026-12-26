package com.hostel;

import java.sql.Connection;
import com.hostel.config.DBConnection;

public class TestConnection 
{
    public static void main(String[] args) {

        Connection con = DBConnection.getConnection();

        if (con != null) 
        {
            System.out.println("Java is connected to PostgreSQL!");
        } 
        else 
        {
            System.out.println("Connection unsuccessful.");
        }
    }
}
