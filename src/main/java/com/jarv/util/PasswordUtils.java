package com.jarv.util;

import org.mindrot.jbcrypt.BCrypt;

public class PasswordUtils {

    private PasswordUtils(){}

    public static String hashPassword(String password){
        return BCrypt.hashpw(password, BCrypt.gensalt());

    }

    public static boolean checkPassword(String plainPassword, String hashedPassword) {
        return BCrypt.checkpw(plainPassword, hashedPassword);
    }

}
