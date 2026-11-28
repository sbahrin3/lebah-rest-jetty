package lebah.rest.api;

import jakarta.servlet.http.HttpServletRequest;

public interface AuthorizeRequest {
	
	boolean isAuthorized(String decodedString, HttpServletRequest req);

}
