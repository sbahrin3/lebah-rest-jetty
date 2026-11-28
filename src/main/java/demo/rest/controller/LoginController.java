package demo.rest.controller;

import demo.data.UserReq;
import demo.data.UserRes;
import demo.entity.User;
import jakarta.servlet.http.HttpServletResponse;
import lebah.db.entity.Persistence;
import lebah.rest.api.Response;
import lebah.rest.api.RestRequest;
import lebah.rest.servlets.Path;
import lebah.rest.servlets.Post;
import lebah.service.JwtUtil;

@Path("login")
public class LoginController extends RestRequest {
	
	public LoginController() {
		isAuthorized = false;
	}
	
	@Post("/")
	public Response login(UserReq userReq) throws Exception {
		String email = userReq.getEmail();
		String password = userReq.getPassword();
				
		Persistence db = Persistence.db();
		User user = db.get("select u FROM User u WHERE u.email = ? AND u.password = ?", userReq.getEmail(), userReq.getPassword());
		
		if ( user == null ) {
			return new Response(HttpServletResponse.SC_UNAUTHORIZED).create(
					"success", false,
					"message", "User authentication failed."
					);
		}
		
		String role = user.getRoleName();
		String token = JwtUtil.getToken(email, role);
		return new Response(HttpServletResponse.SC_OK).create(
				"success", true,
				"user", new UserRes(user),
				"token", token
				);
	}
	

}
