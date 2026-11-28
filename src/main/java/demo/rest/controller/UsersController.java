package demo.rest.controller;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import demo.data.UserReq;
import demo.data.UserRes;
import demo.entity.User;
import jakarta.servlet.http.HttpServletResponse;
import lebah.db.entity.Db;
import lebah.db.entity.Persistence;
import lebah.rest.api.Response;
import lebah.rest.api.RestRequest;
import lebah.rest.api.exception.DataNotFoundException;
import lebah.rest.servlets.Delete;
import lebah.rest.servlets.Get;
import lebah.rest.servlets.Path;
import lebah.rest.servlets.Post;
import lebah.rest.servlets.Put;

@Path("users")
public class UsersController extends RestRequest {
	
	public UsersController() {
		isAuthorized = true;
	}
	
    
	@Get("/")
	public Response getUsers() throws Exception {

        List<UserRes> listUsers = new ArrayList<>();
        String sql = "select id, full_name, email FROM users u ORDER BY u.full_name";

        try ( 	PreparedStatement ps = Db.connection.prepareStatement(sql);
        		ResultSet rs = ps.executeQuery() ) {

            while (rs.next()) {
                String id = rs.getString("id");
                String fullName = rs.getString("full_name");
                String email = rs.getString("email");

                listUsers.add(new UserRes(id, fullName, email));
            }
        }
        
        return new Response(HttpServletResponse.SC_OK).create(
        		"success", true,
        		"message", "Records retrieved successfully",
        		"total", listUsers.size(),
        		"data", listUsers
        		
        );
        
	}
	
	
	@Get("/page/{pageSize}/{pageNumber}")
	public Response listUsersByPage() throws Exception {
		List<UserRes> listUsers = new ArrayList<>();
		
		String sql = "SELECT id, full_name, email FROM users ORDER BY full_name LIMIT ? OFFSET ?";

		int pageSize = Integer.parseInt(getPathVariable("pageSize"));  
		int pageNumber = Integer.parseInt(getPathVariable("pageNumber")); 
		int offset = (pageNumber - 1) * pageSize;

		try (
		     PreparedStatement pstmt = Db.connection.prepareStatement(sql)) {

			pstmt.setInt(1, pageSize); 
		    pstmt.setInt(2, offset);

		    try (ResultSet rs = pstmt.executeQuery()) {
		        while (rs.next()) {
		        	String id = rs.getString("id");
	                String fullName = rs.getString("full_name");
	                String email = rs.getString("email");

	                listUsers.add(new UserRes(id, fullName, email));
		        }
		    }
		}
		
        
        return new Response(HttpServletResponse.SC_OK).create(
        		"success", true,
        		"message", "Records retrieved successfully.",
        		"pageSize", pageSize,
        		"pageNumber", pageNumber,
        		"data", listUsers,
        		"total", listUsers.size());
		
	}
	
	
	@Get("/{userId}")
	public Response getUser() throws Exception {
		Persistence db = Persistence.db();
		String userId = getPathVariable("userId");
		User user = db.get("select u FROM User u WHERE u.id = ?", userId);
		
		if ( user == null ) {
			
			return new Response(HttpServletResponse.SC_NOT_FOUND).create(
					"success", false,
					"message", "User not found."
					);	
			
		}
		
		return new Response(HttpServletResponse.SC_OK).create(
				"success", true,
				"data", new UserRes(user)
				);		
	}
	
	@Post("/")
	public Response addUser(UserReq userReq) throws Exception {
		
		Persistence db = Persistence.db();

		String fullName = userReq.getFullName();
		String email = userReq.getEmail();
		String roleName = userReq.getRoleName();
		String identificationNumber = userReq.getIdentificationNumber();
		
		if ( db.get("select u FROM User u WHERE u.email = ?", email) != null ) {
			return new Response(HttpServletResponse.SC_CONFLICT).create(
					"success", false,
					"message", "Email already exist."
					);
		}
		
		User user = new User();
		user.setEmail(email);
		user.setFullName(fullName);
		user.setIdentificationNumber(identificationNumber);
		user.setRoleName(roleName);

		db.save(user);

		return new Response(HttpServletResponse.SC_OK).create(
				"success", true,
				"data", new UserRes(user)
				);
	}
	
	
	@Put("{userId}")
	public Response updateUser(UserReq userReq) throws Exception {
		
		String userId = this.getPathVariable("userId");
		User user = Persistence.db().find(User.class, userId);
		
		if ( user == null ) {
			return new Response(HttpServletResponse.SC_NOT_FOUND).create(
					"success", false,
					"message", "User not found."
					);
		}
		
		Persistence db = Persistence.db();
		
		if ( db.get("select u FROM User u WHERE u.id <> ? AND u.email = ?", userId, userReq.getEmail()) != null ) {
			return new Response(HttpServletResponse.SC_CONFLICT).create(
					"success", false,
					"message", "Email already exist."
					);
		}

		if ( userReq.getFullName() != null) user.setFullName(userReq.getFullName());
		if ( userReq.getEmail() != null ) user.setEmail(userReq.getEmail());
		if ( userReq.getRoleName() != null ) user.setRoleName(userReq.getRoleName());
		if ( userReq.getIdentificationNumber() != null ) user.setIdentificationNumber(userReq.getIdentificationNumber());

		db.update(user);

		return new Response(HttpServletResponse.SC_OK).create(
				"success", true,
				"data", new UserRes(user)
				);

	}
	
	@Delete("{userId}")
	public Response deleteUser() throws Exception {
		
		String userId = this.getPathVariable("userId");
		User user = Persistence.db().find(User.class, userId);
		
		if ( user == null ) {
			return new Response(HttpServletResponse.SC_NOT_FOUND).create(
					"success", false,
					"message", "User not found."
					);
		}
		
		Persistence.db().delete(user);
		
		return new Response(HttpServletResponse.SC_OK).create(
				"success", true,
				"message", "User has been deleted."
				);
	}

}
