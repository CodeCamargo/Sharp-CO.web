
package com.uc15.sharpWeb.model.DTO.tools;

import org.mindrot.jbcrypt.BCrypt;

public class Cripto {
    public static String cript(String Senha){
        String hash = BCrypt.hashpw(Senha, BCrypt.gensalt());
        return hash;
    }
    public static boolean checaSenha(String Senha, String hash){
        return BCrypt.checkpw(Senha, hash);
    }
}
