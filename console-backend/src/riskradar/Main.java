package riskradar;

import java.io.File;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * RiskRadar, a console based Smart Backlog Risk Predictor.
 *
 * Settings (all optional, environment variables):
 *   RR_DB_URL, RR_DB_USER, RR_DB_PASS   database connection (see DBConnection)
 *   RR_DEMO_AUTH=false                   turn ON real password checking (default: passwords are not checked)
 *   RR_SITE_DIR                          folder with index.html and papers/ (default: ..)
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("RiskRadar: Smart Backlog Risk Predictor (console)");

        try (Connection c = DBConnection.get()) {                    // JDBC connection test
            System.out.println("Connected to: " + c.getMetaData().getURL());
        } catch (SQLException e) {
            System.out.println("Could not connect to the database: " + e.getMessage());
            System.out.println("Check that MySQL is running, that schema.sql and data.sql were imported,");
            System.out.println("and that the user and password in DBConnection.java (or RR_DB_* variables) are right.");
            return;
        }

        boolean demoAuth = !"false".equalsIgnoreCase(System.getenv("RR_DEMO_AUTH"));
        String site = System.getenv("RR_SITE_DIR");
        File siteDir = new File(site == null || site.isEmpty() ? ".." : site);

        try {
            new ConsoleApp(demoAuth, siteDir).run();
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        } catch (Input.EndOfInput e) {
            System.out.println();
            System.out.println("Goodbye!");
        }
    }
}
