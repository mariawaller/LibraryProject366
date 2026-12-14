package LibraryProject;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Logger;
import java.util.logging.Level;
import java.util.logging.FileHandler;
import java.util.logging.SimpleFormatter;
import java.io.IOException;

/**
 * library stats
 */
public class ReportGenerator {

    private static final Logger logger = Logger.getLogger("ReportGenerator");

    static {
        try {
            FileHandler fileHandler =
                    new FileHandler("ReportGenerator.log", true);

            fileHandler.setFormatter(new SimpleFormatter());
            logger.setUseParentHandlers(false);

            logger.addHandler(fileHandler);

        } catch (IOException e) {
            System.out.println("The operation cannot be completed, please contact the system administrator.");
        }
    }

    // how many books have been checked out (all time)
    public static int getTotalCheckouts() throws InternalException {
        String select = "SELECT COUNT(*) AS total_checkouts FROM checkout_info";

        try {
            PreparedStatement statement =
                    DatabaseConnectionManager.getConnection().prepareStatement(select);
            ResultSet rs = statement.executeQuery();
            rs.next();
            return rs.getInt("total_checkouts");
        }
        catch (SQLException e) {
            logger.log(Level.SEVERE, e.getMessage());
            throw new InternalException("Failed to get total checkouts.");
        }
    }

   // most popular
    private static String getMostPopular(String column) throws InternalException {
        String select = "SELECT " + column + ", COUNT(*) AS times FROM checkout_info "
                + "GROUP BY " + column + " ORDER BY times DESC LIMIT 1";

        try {
            PreparedStatement statement =
                    DatabaseConnectionManager.getConnection().prepareStatement(select);
            ResultSet rs = statement.executeQuery();
            if (rs.next()) {
                return rs.getString(column) + " (" + rs.getInt("times") + " checkouts)";
            }
            return "No checkouts yet";
        }
        catch (SQLException e) {
            logger.log(Level.SEVERE, e.getMessage());
            throw new InternalException("Failed to get the most popular " + column + ".");
        }
    }

    public static String getMostPopularBook() throws InternalException {
        return getMostPopular("title");
    }

    public static String getMostPopularGenre() throws InternalException {
        return getMostPopular("genre_name");
    }

    public static String getMostPopularAuthor() throws InternalException {
        return getMostPopular("author_name");
    }

    public static String getMostPopularDecade() throws InternalException {
        return getMostPopular("decade");
    }

    public static String getMostActiveUser() throws InternalException {
        String select = "SELECT first_name, last_name, COUNT(*) AS times FROM checkout_info "
                + "GROUP BY user_id, first_name, last_name ORDER BY times DESC LIMIT 1";

        try {
            PreparedStatement statement =
                    DatabaseConnectionManager.getConnection().prepareStatement(select);
            ResultSet rs = statement.executeQuery();
            if (rs.next()) {
                return rs.getString("first_name") + " " + rs.getString("last_name")
                        + " (" + rs.getInt("times") + " checkouts)";
            }
            return "No checkouts yet";
        }
        catch (SQLException e) {
            logger.log(Level.SEVERE, e.getMessage());
            throw new InternalException("Failed to get the most active user.");
        }
    }

    // percentage of active books that are checked out right now
    public static double getPercentCheckedOut() throws InternalException {
        String select = "SELECT COUNT(*) * 100.0 / "
                + "(SELECT COUNT(*) FROM book WHERE is_active = TRUE) AS percent_checked_out "
                + "FROM checkout WHERE return_date IS NULL";

        try {
            PreparedStatement statement =
                    DatabaseConnectionManager.getConnection().prepareStatement(select);
            ResultSet rs = statement.executeQuery();
            rs.next();
            return rs.getDouble("percent_checked_out");
        }
        catch (SQLException e) {
            logger.log(Level.SEVERE, e.getMessage());
            throw new InternalException("Failed to get percent checked out.");
        }
    }
}