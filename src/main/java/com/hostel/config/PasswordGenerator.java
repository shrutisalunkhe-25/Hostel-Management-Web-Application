package com.hostel.config;

import org.mindrot.jbcrypt.BCrypt; // This imports the BCrypt library, which helps us securely store passwords

public class PasswordGenerator {
    //Other servlets can reuse this method
    
    public static String generateHash(String password)
    //Accepts the admin password 
    {
        return BCrypt.hashpw(password, BCrypt.gensalt(12));
        //BCrypt.hashpw securely hashes it
    }
}
