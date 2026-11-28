package demo.rest.controller;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import lebah.rest.api.AuthorizeRequest;
import lebah.rest.servlets.Authorize;
import lebah.service.JwtUtil;

@Authorize
public class UserAuthentication implements AuthorizeRequest {

	@Override
	public boolean isAuthorized(String token, HttpServletRequest req) {
		
		String encodedString = "";
		if ( token.startsWith("Basic") ) {				
			encodedString = token.substring("Basic ".length());
			return withBasicAuth(encodedString);
		}
		else if ( token.startsWith("Bearer")) {		
			encodedString = token.substring("Bearer ".length());
			return JwtUtil.validateToken(encodedString);
		} else { 
			encodedString = extractTokenFromCookie(req);
			return JwtUtil.validateToken(encodedString);
		}
	}
	
	public boolean withBasicAuth(String encodedString) {
		
		Base64.Decoder decoder = Base64.getDecoder();
		byte[] decodedBytes = decoder.decode(encodedString);
        String decodedString = new String(decodedBytes, StandardCharsets.UTF_8);

		String user = decodedString.substring(0, decodedString.indexOf(":"));
		String password = decodedString.substring(decodedString.indexOf(":") + 1);
		
		return user.equals(DemoUsers.user1) && password.equals(DemoUsers.password);
	}
	
	public String extractTokenFromCookie(HttpServletRequest request) {
	    Cookie[] cookies = request.getCookies();
	    if (cookies != null) {
	        for (Cookie cookie : cookies) {
	            if ("access_token".equals(cookie.getName())) {
	                String token = cookie.getValue();
	                return token;
	            }
	        }
	    }

	    return null;
	}
	


}
