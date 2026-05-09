package com.banksphere.donne;

import io.jsonwebtoken.security.Keys;
import java.util.Base64;

public class KeyGenerator {
    public static void main(String[] args) {
        var key = Keys.secretKeyFor(io.jsonwebtoken.SignatureAlgorithm.HS512);
        String base64 = Base64.getEncoder().encodeToString(key.getEncoded());
        System.out.println(base64);
    }
}
