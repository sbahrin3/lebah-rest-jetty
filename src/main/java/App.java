import lebah.db.entity.Db;
import lebah.rest.jetty.JettyApp;

public class App {

	public static void main(String[] args) throws Exception {
		try {
			new Db();
		} catch ( Exception e ) {
			e.printStackTrace();
		}
		JettyApp.runServer(8092, "demo.rest.controller");
	}

}
