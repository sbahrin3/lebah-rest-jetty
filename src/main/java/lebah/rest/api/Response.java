package lebah.rest.api;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import jakarta.servlet.http.HttpServletResponse;

public class Response {
	
	private Map<String, Object> response = new HashMap<>();
	private int httpStatus;
	
	
	public Response() {
		//default status is ok
		httpStatus = HttpServletResponse.SC_OK;
	}
	
	public Response(int sc) {
		//default status is ok
		httpStatus = sc;
	}
	
	
	public Map<String, Object> get() {
		return response;
	}
	
		
	public Response create(Object... pairs) {
				
		String key = "";
		int pos = 0;
		for (Object obj : pairs ) {
			if ( pos == 0 ) {
				pos = 1;
				key = (String) obj;
			} else {
				response.put(key, obj);
				pos = 0;
			}
		}
		
		return this;
			
	}
	
	
	public Response create(Object object) {
		Gson gson = new Gson();
		String json = gson.toJson(object);
		Type mapType = new TypeToken<Map<String, Object>>() {}.getType();
		response = gson.fromJson(json, mapType);
		
		return this;
		
	}
	
	/**
	 * 
	 * @param sc
	 * @return HttpServletResponse status
	 */
	public Response setHttpStatus(int httpStatus) {
		
		this.httpStatus = httpStatus;
		
		return this;
	}
	
	public int getHttpStatus() {
		return httpStatus;
	}

}
