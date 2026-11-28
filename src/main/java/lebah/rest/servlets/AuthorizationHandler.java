package lebah.rest.servlets;

import jakarta.servlet.http.HttpServletRequest;
import lebah.rest.api.AuthorizeRequest;
import lebah.rest.jetty.JettyApp;

public class AuthorizationHandler {

	public static boolean isAuthorized(String token, HttpServletRequest req) {
		
		boolean allowed = false;

		
		String clazzName = JettyApp.controllers.get("authorize__");
		try {
			Object object = Class.forName(clazzName).getDeclaredConstructor().newInstance();
			switch ( object ) {
				case AuthorizeRequest authorizeRequest -> {
					allowed = authorizeRequest.isAuthorized(token, req);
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
