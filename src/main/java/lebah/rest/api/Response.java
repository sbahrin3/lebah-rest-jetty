package lebah.rest.api;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

public class Response {
	
	private Map<String, Object> response = new HashMap<>();
	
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

}
