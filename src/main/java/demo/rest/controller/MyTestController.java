package demo.rest.controller;

import lebah.rest.api.RestRequest;
import lebah.rest.servlets.Get;
import lebah.rest.servlets.Path;

@Path("/mytest")
public class MyTestController extends RestRequest {
	
	static int counter = 0;
	
	@Get("/")
	public void mytest() {
		int cnt = ++counter;
		try {

            System.out.println(">>>>>> Start: " + cnt);
            
            Thread.sleep(5000); //Simulate Blocking Operation
            
           System.out.println(">>>>>> Finish " + cnt);
			
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
		response.put("message", "hello");
	}


}
