package lebah.service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import javax.crypto.SecretKey;
import java.util.Date;

public class JwtService {
	
	private String secretKeyBase64;
	private static final long EXPIRATION_MS = 15 * 60 * 1000; // 15 minutes
	
	private SecretKey getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKeyBase64);
        return Keys.hmacShaKeyFor(keyBytes);
    }
	
	public String generateToken(String userId, String role) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + EXPIRATION_MS);

        return Jwts.builder()
                .subject(userId)               // Standard 'sub' claim
                .claim("role", role)           // Custom claim
                .issuedAt(now)                 // Standard 'iat' claim
                .expiration(expiryDate)        // Standard 'exp' claim
                .signWith(getSigningKey())     // Signs using HS256 automatically based on key size
                .compact();
    }

}
