package demo.test;

import com.github.javafaker.Faker;

import demo.entity.User;
import lebah.db.entity.Persistence;

public class CreateDummies {
	
	public static void main(String...strings) throws Exception {
		
		Persistence db = Persistence.db();
		
		Faker faker = new Faker();
		for ( int i=0; i < 1000; i++ ) {
			String email = faker.internet().emailAddress();
			String fullName = faker.name().fullName();
	        String identificationNumber = faker.bothify("???########?", true);
	        
	        User user = new User();
	        user.setEmail(email);
	        user.setFullName(fullName);
	        user.setIdentificationNumber(identificationNumber);
	        user.setPassword("1234");
	        
	        db.save(user);
	       
	        System.out.println(i + ") user " + identificationNumber + " saved.");
	        
		}
		
	}

}
