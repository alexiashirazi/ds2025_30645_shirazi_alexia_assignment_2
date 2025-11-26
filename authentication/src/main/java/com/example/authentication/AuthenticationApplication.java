package com.example.authentication;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.Date;
import java.util.UUID;

@SpringBootApplication
public class AuthenticationApplication {

	public static void main(String[] args) {
//		String secret = "MyVerySecureSecretKeyThatIsLongEnough123456789";
//		long hundredYears = 100L * 365 * 24 * 60 * 60 * 1000;
//
//
//		String token = Jwts.builder()
//				.setSubject("admin")
//				.claim("id", UUID.randomUUID().toString())
//				.claim("role", "ADMIN")
//				.setIssuedAt(new Date())
//				.setExpiration(new Date(System.currentTimeMillis() + hundredYears))
//				.signWith(SignatureAlgorithm.HS256, secret.getBytes())
//				.compact();
//
//		System.out.println("Admin Token: " + token);
		SpringApplication.run(AuthenticationApplication.class, args);
	}

}
