package lebah.rest.jetty;

import java.io.File;
import java.net.URL;
import java.net.URLDecoder;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.server.ServerConnector;
import org.eclipse.jetty.servlet.ServletContextHandler;
import org.eclipse.jetty.servlet.ServletHolder;
import org.eclipse.jetty.util.thread.QueuedThreadPool;

import lebah.db.entity.Persistence;
import lebah.rest.servlets.Path;
import lebah.rest.servlets.RestTemplate;


public class JettyApp {
	
	public static Map<String, String> controllers = new HashMap<>();

	public static void main(String[] args) throws Exception {
		JettyApp.runServer(8091, "demo.controller");
	}


	final static int maxThreads = 200; //500
	
	@SuppressWarnings("removal")
	public static void runServer(int port, String controllerPath) throws Exception {
		
		//Scanning the controllers
		controllers = findControllers(controllerPath);
		

		System.out.println("Lebah REST API, 2025");
	

		QueuedThreadPool threadPool = new QueuedThreadPool();
		threadPool.setMaxThreads(maxThreads);
		threadPool.setUseVirtualThreads(true);
		

		Server server = new Server(threadPool);
		ServerConnector connector = new ServerConnector(server);
		connector.setPort(port);
		server.addConnector(connector);
		
		System.out.println("Starting Jetty version " + Server.getVersion());

		ServletContextHandler context = new ServletContextHandler(ServletContextHandler.SESSIONS);
		context.setContextPath("/");
		context.setAttribute("controllerPath", controllerPath);

		context.addServlet(new ServletHolder(new RestTemplate()), "/*");
		server.setHandler(context);
		
		//Initialize Database
		/*
		System.out.println("Initializing Database.");
		Persistence.db();
		System.out.println("Database Initialized.");
		*/

		// Start the server
		server.start();
		System.out.println("Server started at port " + port);
		System.out.println("Controller Path is " + controllerPath);
		server.join();
		


	}
	
	public static Map<String, String> findControllers(String controllerPath) throws Exception {
	    Map<String, String> annotatedClasses = new HashMap<>();
	    String path = controllerPath.replace('.', '/');

	    Enumeration<URL> resources =
	            Thread.currentThread().getContextClassLoader().getResources(path);

	    while (resources.hasMoreElements()) {
	        URL url = resources.nextElement();

	        if (url.getProtocol().equals("file")) {
	            // IDE / exploded classes
	            File directory = new File(url.toURI());
	            for (File file : directory.listFiles(f -> f.getName().endsWith(".class"))) {
	                loadController(controllerPath, file.getName(), annotatedClasses);
	            }

	        } else if (url.getProtocol().equals("jar")) {
	            // JAR / fat JAR
	            String jarPath = url.getPath().substring(5, url.getPath().indexOf("!"));
	            try (JarFile jar = new JarFile(URLDecoder.decode(jarPath, "UTF-8"))) {
	                Enumeration<JarEntry> entries = jar.entries();
	                while (entries.hasMoreElements()) {
	                    JarEntry entry = entries.nextElement();
	                    String name = entry.getName();
	                    if (name.startsWith(path) && name.endsWith(".class")) {
	                        String className = name
	                                .replace('/', '.')
	                                .substring(0, name.length() - 6);
	                        loadControllerByClassName(className, annotatedClasses);
	                    }
	                }
	            }
	        }
	    }

	    return annotatedClasses;
	}

	

	private static void loadController(String basePath, String fileName, Map<String, String> map) throws Exception {
		String className = basePath + '.' + fileName.substring(0, fileName.length() - 6);
		loadControllerByClassName(className, map);
	}

	private static void loadControllerByClassName(String className,
			Map<String, String> map) throws Exception {
		Class<?> clazz = Class.forName(className);
		if (clazz.isAnnotationPresent(Path.class)) {
			Path p = clazz.getAnnotation(Path.class);
			String value = p.value();
			if (value != null && value.startsWith("/")) {
				value = value.substring(1);
			}
			map.put(value, clazz.getName());
		}
	}

}
