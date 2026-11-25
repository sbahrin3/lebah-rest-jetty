package lebah.rest.api;

public interface AuthorizeRequest {
	
	boolean isAuthorized(String decodedString);

}
