package lebah.rest.servlets;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import lebah.rest.api.AuthorizeRequest;
import lebah.rest.jetty.JettyApp;

public class AuthorizationHandler {

	public static boolean isAuthorized(String token) {
		
		boolean allowed = false;
		
		
		String encodedString = token.substring("Basic ".length());
		
		Base64.Decoder decoder = Base64.getDecoder();
		byte[] decodedBytes = decoder.decode(encodedString);
        String decodedString = new String(decodedBytes, StandardCharsets.UTF_8);
		
		String clazzName = JettyApp.controllers.get("authorize__");
		try {
			Object object = Class.forName(clazzName).getDeclaredConstructor().newInstance();
			switch ( object ) {
				case AuthorizeRequest authorizeRequest -> {
					allowed = authorizeRequest.isAuthorized(decodedString);
				}
				default -> {
					//
				}
			}
			
		} catch ( Exception e ) {
			e.printStackTrace();
		}

		

		return allowed;
	}

}
