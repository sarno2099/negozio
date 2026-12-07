
package it.corsospring.service;

import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

	private final SecretKey chiave;

	public JwtService(@Value("${jwt.secret}") String secret) {
		this.chiave = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
	}

	public String generaToken(String utenza) {

		return Jwts.builder().subject(utenza).issuedAt(new Date())
				.expiration(new Date(System.currentTimeMillis() + 86400000)).signWith(chiave).compact();
	}

	public String estraiUtenza(String token) {

		Claims claims = Jwts.parser().verifyWith(chiave).build().parseSignedClaims(token).getPayload();

		return claims.getSubject();
	}
}
