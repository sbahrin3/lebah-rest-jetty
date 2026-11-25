# lebah-rest-jetty

This is my implementation of a REST API — a lightweight, straightforward, and efficient solution for those familiar with Java. It’s perfect for you to get started quickly without diving into more complex frameworks like Spring Boot, Jersey, Apache CXF, or other popular options.


## Who is this for?

Lebah REST is designed for:
- Java developers who understand HTTP & threading
- Small teams / solo developers
- Developers who prefer explicit code over magic

This is NOT:
- A Spring replacement for large enterprises
- A batteries-included platform
- A beginner-friendly framework

# Examples

Create a REST class by extending it to RestRequest, and annotate it with @Path.
```java
@Path("/users")
public class UsersController extends RestRequest

```

Create a REST Method by annotating a method with @Post, @Get, @Put, or @Delete according to what it does.

### For example:

### A method that returns a list of users:
```java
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
    
    return new Response().create(
            "success", true,
            "message", "Records retrieved successfully",
            "total", listUsers.size(),
            "data", listUsers
            
    );
    
}
```
HTTP GET Request
```
GET http://localhost:8080/users
```


### A method that adds a user:
```java
@Post("/")
public Response addUser(UserReq userReq) throws Exception {

    String fullName = userReq.getFullName();
    String email = userReq.getEmail();
    String identificationNumber = userReq.getIdentificationNumber();

    User user = new User();
    user.setEmail(email);
    user.setFullName(fullName);
    user.setIdentificationNumber(identificationNumber);

    Persistence.db().save(user);

    return new Response().create(new UserRes(user));
}
```
HTTP POST Request
```
POST http://localhost:8080/users

Content-Type: application/json
{ 
    "fullName": "Jafar Darwis",
    "email": "jafardarwis@yahoo.com",
    "identificationNumber": "H91223345"
}
```

### A method that returns a user:
```java
@Get("/{userId}")
public Response getUser() throws Exception {
    Persistence db = Persistence.db();
    String userId = getPathVariable("userId");
    User user = db.get("select u from User u where u.id = ?", userId);
    
    return new Response().create(new UserRes(user));
    
}
```
HTTP GET Request
```
GET http://localhost:8080/users/13
```

### A method that updates user data:
```java
@Put("{userId}")
public Response updateUser(UserReq userReq) throws Exception {
    String userId = this.getPathVariable("userId");
    User user = Persistence.db().find(User.class, userId);
    if ( user == null ) throw new DataNotFoundException();

    if ( userReq.getFullName() != null) user.setFullName(userReq.getFullName());
    if ( userReq.getEmail() != null ) user.setEmail(userReq.getEmail());
    if ( userReq.getIdentificationNumber() != null ) user.setIdentificationNumber(userReq.getIdentificationNumber());

    Persistence.db().update(user);

    return new Response().create(new UserRes(user));

}
```
HTTP PUT Request
```
PUT http://localhost:8080/users/13

Content-Type: application/json
{ 
    "fullName": "Muhammad Jafar bin Darwis",
    "identificationNumber": "H91223345"
}
```

### A method that deletes a user:
```java
@Delete("/{userId}")
public Response deleteUser() throws Exception {
    String userId = this.getPathVariable("userId");
    User user = Persistence.db().find(User.class, userId);
    if ( user == null ) throw new DataNotFoundException();

    Persistence.db().delete(user);
    
    return new Response().create("message", "User has been deleted.");
}
```
HTTP DELETE Request
```
DELETE http://localhost:8080/users/23
```


