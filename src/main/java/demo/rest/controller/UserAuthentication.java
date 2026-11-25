package demo.rest.controller;

import lebah.rest.api.AuthorizeRequest;
import lebah.rest.servlets.Authorize;

@Authorize
public class UserAuthentication implements AuthorizeRequest {

	@Override
	public boolean isAuthorized(String decodedString) {
		
		System.out.println("Checking authorization");
		
		String user = decodedString.substring(0, decodedString.indexOf(":"));
		String password = decodedString.substring(decodedString.indexOf(":") + 1);
		
		System.out.println("username = " + user);
		System.out.println("password = " + password);
		
		return user.equals(DemoUsers.user1) && password.equals(DemoUsers.password);
	}

}
