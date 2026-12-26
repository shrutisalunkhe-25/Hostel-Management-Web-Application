package com.hostel.config;

import org.mindrot.jbcrypt.BCrypt; // This imports the BCrypt library, which helps us securely store passwords

public class PasswordGenerator {
    public static void main(String[] args)
    {
        String password = System.getenv("DB_PASSWORD"); // We store the original pass into the string variable

        String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt(12));
        
        System.out.println("Password Hash:");
        System.out.println(hashedPassword);
    }
}
