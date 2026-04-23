package edu.univ.erp;

import org.mindrot.jbcrypt.BCrypt;

public class HashTool {
    public static void main(String[] args) {
        String password = "admin123";
        String newHash = BCrypt.hashpw(password, BCrypt.gensalt());
        
        System.out.println("--- COPY THE LINE BELOW ---");
        System.out.println(newHash);
        System.out.println("---------------------------");
    }
}
