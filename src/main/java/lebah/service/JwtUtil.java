package lebah.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.util.Date;

public class JwtUtil {
	
	private static JwtUtil instance = null;

    private static final long EXPIRATION_MS = 3600_000; // 1 hour
    private final SecretKey signingKey;
    
    //
    private static final String base64Key = "cLT+A332hTc//Ot8OFm5UZH70WrxHFeDitOe/wzPf1U=";

    public JwtUtil(String base64SecretKey) {
        // Decode the 44-character Base64 string back into 32 raw bytes
        byte[] keyBytes = Decoders.BASE64.decode(base64SecretKey);
        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
    }

    // Generate a signed JWT
    public String generateToken(String userId, String role) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + EXPIRATION_MS);

        return Jwts.builder()
                .subject(userId)
                .claim("role", role)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(signingKey) // Automatically uses HS256 for a 256-bit key
                .compact();
    }

    // Validate token and extract claims (throws JwtException if invalid or expired)
    public Claims validateAndGetClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
    
    public static JwtUtil getInstance() {
    	if ( instance == null ) {
    		/*
    		String base64Key = System.getenv("JWT_SECRET_KEY");
            if (base64Key == null) {
                SecretKey randomKey = Jwts.SIG.HS256.key().build();
                base64Key = java.util.Base64.getEncoder().encodeToString(randomKey.getEncoded());
                System.out.println("Generated Base64 Key: " + base64Key);
            }
            */
            instance = new JwtUtil(base64Key);
    	}
    	
    	return instance;
    }
    
    public static String getToken(String username, String role) {
        JwtUtil jwtUtil = JwtUtil.getInstance();
        String token = jwtUtil.generateToken(username, role);
        return token;
        
        
	}

	public static boolean validateToken(String token) {
		try {
			JwtUtil jwtUtil = JwtUtil.getInstance();
			Claims claims = jwtUtil.validateAndGetClaims(token);
			System.out.println("Authorized User: " + claims.getSubject());
			System.out.println("User Role: " + claims.get("role", String.class));
			return true;
		} catch (JwtException e) {
			System.err.println("Unauthorized: Invalid or expired token.");
		}
		return false;
	}

    // Example usage
    public static void main(String[] args) {
    	//Create token
        String token = JwtUtil.getInstance().generateToken("user_123", "ADMIN");
        System.out.println("JWT: " + token);

        // 3. Verify token during authorization
        try {
            Claims claims = JwtUtil.getInstance().validateAndGetClaims(token);
            System.out.println("Authorized User: " + claims.getSubject());
            System.out.println("User Role: " + claims.get("role", String.class));
        } catch (JwtException e) {
            System.err.println("Unauthorized: Invalid or expired token.");
        }
    }
}
