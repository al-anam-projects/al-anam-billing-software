package org.example.backend.auth.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.example.backend.auth.service.UserDetailService;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

@Component
public class JwtUtils {

    private final UserDetailService userDetailService;

    public JwtUtils(UserDetailService userDetailService){

        this.userDetailService=userDetailService;
    }


     private final String SECRET = "myy name is ajkds bvjkwef jkwebgvj sdkn vbjkw vjkl bwr  w bv knjwiov m, jlwbevj wrj biow jkv  is zaheer imy falimy is veerythuing and i need to speond more tiom wwithnthme needed";
     private final SecretKey key = Keys.hmacShaKeyFor(SECRET.getBytes());
     private final long EXPIRATION = 1000*60*60*24*7;

    //----------- generate the token
    public String generateToken(Long id){

        return Jwts.builder()
                .subject(String.valueOf(id))
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis()+EXPIRATION))
                .signWith(key)
                .compact();
    }

    //-----------extract username details -------------
    public String extractUser(String token) {

        return extractClaims(token).getSubject();

    }

    //------ extract claims ----------------------
    private Claims extractClaims(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }


    //------------------- validate users -----------
    public boolean validation(String token){

        Long id = Long.valueOf(extractUser(token));

        UserDetails userDetails = userDetailService.loadUserById(id);
        
        return userDetails !=null && !isTokenExpired(token);
        
    }
    
    
    //------------------ expiration time -------------
    public boolean isTokenExpired(String token){
        
        return extractClaims(token).getExpiration().before(new Date());
        
        
    }

}
