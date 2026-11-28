package lebah.rest.servlets;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


import org.json.JSONException;
import org.json.JSONObject;

import jakarta.servlet.AsyncContext;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Cookie;
import lebah.rest.jetty.JettyApp;

/**
 * 
 * @author shamsulbahrin
 * created: 24 Jan 2025
 * modified: 31 Jan 2026
 * modified: 27 Nov 2026
 */

@WebServlet(urlPatterns = "/*", asyncSupported=true) 
public class RestTemplate extends HttpServlet {

	private static final long serialVersionUID = 1L;

	public static String getAuthorizationHeader(HttpServletRequest req) {
		return req.getHeader("Authorization");
	}

	private void addCorsHeaders(HttpServletResponse response) {
		response.setHeader("Access-Control-Allow-Origin", "*");
		response.setHeader("Access-Control-Allow-Methods", "GET, POST, OPTIONS, PUT, DELETE, PATCH");
		response.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization, hx-request, hx-current-url, hx-trigger, hx-target, hx-swap");
	}

	public void doOptions(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		addCorsHeaders(response);
	}
	
	public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
			throws IOException, ServletException {
		
		HttpServletResponse response = (HttpServletResponse) res;
		addCorsHeaders(response);
		chain.doFilter(req, res);
		
	}
	

	ExecutorService executor;
	
    @Override
    public void init(ServletConfig config) throws ServletException {
    	executor = Executors.newVirtualThreadPerTaskExecutor();
	}
    
    @Override
    public void destroy() {
        executor.shutdown();
    }
	
	public void doAsync(HttpServletRequest req, HttpServletResponse res, String type) throws IOException {
		res.setContentType("application/json");
		res.setCharacterEncoding("UTF-8");
	    AsyncContext asyncContext = req.startAsync();
	    asyncContext.setTimeout(0);
	    executor.execute(() -> {
	        try {
	            HttpServletResponse asyncRes = (HttpServletResponse) asyncContext.getResponse();
	            PrintWriter out = asyncRes.getWriter();
	            doService(req, asyncRes, out, type);
	            out.flush();
	        } catch (Exception e) {
	            e.printStackTrace();
	        } finally {
	            asyncContext.complete();
	        }
	    });

	}
	
//	public void noAsync(HttpServletRequest req, HttpServletResponse res, String type) throws IOException {
//		PrintWriter out = res.getWriter();
//	    doService(req, res, out, type);
//	}

	public void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
		doAsync(req, res, "get");
	}
	

	public void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException  {
		doAsync(req, res, "post");
	}

	public void doPut(HttpServletRequest req, HttpServletResponse res)  throws IOException    {
		doAsync(req, res, "put");
	}

	public void doDelete(HttpServletRequest req, HttpServletResponse res)  throws IOException    {
		doAsync(req, res, "delete");
	}

	public void doPatch(HttpServletRequest req, HttpServletResponse res)  throws IOException    {
		doAsync(req, res, "patch");
	}
	
	/**
	 * Set cookie header with jwt token
	 * @param res
	 * @param jwtToken
	 */
	void setCookieHeaderWithJwt(HttpServletResponse res, String jwtToken) {
		String headerStr ="access_token=%s; Path=/; Max-Age=3600; HttpOnly; SameSite=Strict";// "access_token=%s; Path=/; Max-Age=3600; HttpOnly; Secure; SameSite=Strict";
        String cookieHeader = String.format(
                headerStr,
                jwtToken
            );
        res.addHeader("Set-Cookie", cookieHeader);
	}
	
	void getCookieHeaderWithJwt(HttpServletRequest req, HttpServletResponse res) throws Exception {
        String jwtToken = null;
        Cookie[] cookies = req.getCookies();
        //Cari kuki bernama "access_token"
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("access_token".equals(cookie.getName())) {
                    jwtToken = cookie.getValue();
                    
                    System.out.println("jwtToken from cookies header = " + jwtToken);
                    
                    break;
                }
            }
        }
        //Kalau tak ada tolak akses suruh pegi ke login page
        if (jwtToken == null || jwtToken.isEmpty()) {
            res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            res.getWriter().write("{\"message\": \"Tiada akses. Sila log masuk.\"}");
            return;
        }
	}
	

	public void doService(HttpServletRequest req, HttpServletResponse res, PrintWriter out, String action) {
		
		String pathInfo = req.getPathInfo();
		if ( pathInfo == null || "".equals(pathInfo) || "/favicon.ico".equals(pathInfo)) {
			showDefaultMessage(out);
			return;
		}
		
		addCorsHeaders(res);

		res.setContentType("application/json");
		res.setCharacterEncoding("UTF-8");
		
		String[] params = null;
		pathInfo = pathInfo.substring(pathInfo.indexOf("/") + 1);
		if ( pathInfo.indexOf("/") > 1 ) {
			String paramPath = pathInfo.substring(pathInfo.indexOf("/") + 1);
			pathInfo = pathInfo.substring(0, pathInfo.indexOf("/"));
			params = paramPath.split("/");
		}
				
		String controllerClass = JettyApp.controllers.get(pathInfo);
		
		
		if ( controllerClass == null ) {
			return;
		}
		try {
			Object object = Class.forName(controllerClass).getDeclaredConstructor().newInstance();			
			switch ( object ) {
				case RestServlet restServlet -> {
					
					boolean isAuthorized = true;
					
					if ( restServlet.needAuthorization() ) {
						isAuthorized = AuthorizationHandler.isAuthorized(getAuthorizationHeader(req), req);
					
					}
					
					if ( isAuthorized ) {
						restServlet.doService(req, res, action, params);
					}
					else {
						res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
						showNotAuthorizedMessage(out);
					}
					
				}
				case null -> {
					System.out.println("Object is Null");
				}
				default -> {
					System.out.println("Switch Default");
				}
			}
			
		} catch ( ClassNotFoundException e ) {
			res.setStatus(HttpServletResponse.SC_NOT_FOUND);
			e.printStackTrace();
			showErrorMessage(out, "Class Not Found Exception has occured.");
		} catch ( InstantiationException e ) {
			res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
			e.printStackTrace();
			showErrorMessage(out, "Instantiation Exception has occured.");
		} catch ( IllegalAccessException e ) {
			res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
			e.printStackTrace();
			showErrorMessage(out, "Illegal Access Exception has occured.");
		} catch ( NullPointerException e ) {
			System.out.println("NULL POINTER");
			res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
			e.printStackTrace();
			showErrorMessage(out, "Bad Request.  Path is not defined.");
		} catch ( Exception e ) {
			res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
			e.printStackTrace();
			showErrorMessage(out, "An error has occured.");
		}	
		
	}

	void showDefaultMessage(PrintWriter out) {
		JSONObject obj = new JSONObject();
		try {
			obj.put("message", "Welcome to LeBAH Rest API");
			out.print(obj);
		} catch (JSONException e) {
			e.printStackTrace();
		}
	}

	void showNotAuthorizedMessage(PrintWriter out) {
		JSONObject obj = new JSONObject();
		try {
			obj.put("message", "Access has been denied.");
			out.print(obj);
		} catch (JSONException e) {
			e.printStackTrace();
		}
	}
	
	void showErrorMessage(PrintWriter out, String message) {
		JSONObject obj = new JSONObject();
		try {
			obj.put("message", message);
			out.print(obj);
		} catch (JSONException e) {
			e.printStackTrace();
		}
	}

}
