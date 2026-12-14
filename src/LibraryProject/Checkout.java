package LibraryProject;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.logging.Logger;
import java.util.logging.Level;
import java.util.logging.FileHandler;
import java.util.logging.SimpleFormatter;
import java.io.IOException;

/**
 * checking out, returning, and renewing
 */
public class Checkout {
    private int checkoutId;
    private int userId;
    private int bookId;
    private String title;
    private Date checkoutDate;
    private Date dueDate;
    private Date returnDate;
    private int renewals;

    private static final int LOAN_DAYS = 14;

    private static final Logger logger = Logger.getLogger("Checkout");

    static {
        try {
            FileHandler fileHandler =
                    new FileHandler("Checkout.log", true);

            fileHandler.setFormatter(new SimpleFormatter());
            logger.setUseParentHandlers(false);

            logger.addHandler(fileHandler);

        } catch (IOException e) {
            System.out.println("The operation cannot be completed, please contact the system administrator.");
        }
    }

    public Checkout(int checkoutId, int userId, int bookId, String title,
                    Date checkoutDate, Date dueDate, Date returnDate, int renewals) {
        this.checkoutId = checkoutId;
        this.userId = userId;
        this.bookId = bookId;
        this.title = title;
        this.checkoutDate = checkoutDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.renewals = renewals;
    }

  // checkout books
    public static int checkoutBooks(int userId, ArrayList<Integer> bookIds)
            throws InternalException {
        Connection connection = DatabaseConnectionManager.getConnection();
        String isAvailable = "SELECT COUNT(*) FROM book WHERE book_id = ? AND is_active = TRUE "
                + "AND book_id NOT IN (SELECT book_id FROM checkout WHERE return_date IS NULL)";
        String insert = "INSERT INTO checkout (user_id, book_id, checkout_date, due_date) "
                + "VALUES (?, ?, CURRENT_DATE, CURRENT_DATE + " + LOAN_DAYS + ")";
        int count = 0;

        try {
            connection.setAutoCommit(false);

            for (int bookId : bookIds) {
                PreparedStatement check = connection.prepareStatement(isAvailable);
                check.setInt(1, bookId);
                ResultSet rs = check.executeQuery();
                rs.next();
                if (rs.getInt(1) == 0) {
                    connection.rollback();
                    throw new InternalException("Book " + bookId + " is not available.");
                }

                PreparedStatement statement = connection.prepareStatement(insert);
                statement.setInt(1, userId);
                statement.setInt(2, bookId);
                count += statement.executeUpdate();
            }

            connection.commit();
        }
        catch (SQLException e) {
            logger.log(Level.SEVERE, e.getMessage());
            try {
                connection.rollback();
            } catch (SQLException ex) {
                logger.log(Level.SEVERE, ex.getMessage());
            }
            throw new InternalException("Failed to check out books.");
        }
        finally {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException e) {
                logger.log(Level.SEVERE, e.getMessage());
            }
        }
        return count;
    }

    public static int returnBook(int checkoutId) throws InternalException {
        String update = "UPDATE checkout SET return_date = CURRENT_DATE "
                + "WHERE checkout_id = ? AND return_date IS NULL";
        int count = 0;

        try {
            PreparedStatement statement =
                    DatabaseConnectionManager.getConnection().prepareStatement(update);
            statement.setInt(1, checkoutId);
            count = statement.executeUpdate();
        }
        catch (SQLException e) {
            logger.log(Level.SEVERE, e.getMessage());
            throw new InternalException("Failed to return book.");
        }
        return count;
    }

    // adds 14 days to the due date, only if the book is still checked out
    public static int renewBook(int checkoutId) throws InternalException {
        String update = "UPDATE checkout "
                + "SET due_date = due_date + " + LOAN_DAYS + ", "
                + "renewals = renewals + 1 "
                + "WHERE checkout_id = ? AND return_date IS NULL";
        int count = 0;

        try {
            PreparedStatement statement =
                    DatabaseConnectionManager.getConnection().prepareStatement(update);
            statement.setInt(1, checkoutId);
            count = statement.executeUpdate();
        }
        catch (SQLException e) {
            logger.log(Level.SEVERE, e.getMessage());
            throw new InternalException("Failed to renew book.");
        }
        return count;
    }

 // ordered by due date
    public static ArrayList<Checkout> getUserBooks(int userId, String sortBy)
            throws InternalException {
        ArrayList<Checkout> checkouts = new ArrayList<>();
        String orderBy = sortBy.equals("title") ? "title" : "due_date";
        String select = "SELECT * FROM checkout_info WHERE user_id = ? ORDER BY " + orderBy;

        try {
            PreparedStatement statement =
                    DatabaseConnectionManager.getConnection().prepareStatement(select);
            statement.setInt(1, userId);
            ResultSet rs = statement.executeQuery();
            while (rs.next()) {
                checkouts.add(new Checkout(rs.getInt("checkout_id"),
                        rs.getInt("user_id"),
                        rs.getInt("book_id"),
                        rs.getString("title"),
                        rs.getDate("checkout_date"),
                        rs.getDate("due_date"),
                        rs.getDate("return_date"),
                        rs.getInt("renewals")));
            }
        }
        catch (SQLException e) {
            logger.log(Level.SEVERE, e.getMessage());
            throw new InternalException("Failed to get the user's books.");
        }
        return checkouts;
    }

    public int getCheckoutId() { return checkoutId; }
    public void setCheckoutId(int checkoutId) { this.checkoutId = checkoutId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getBookId() { return bookId; }
    public void setBookId(int bookId) { this.bookId = bookId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public Date getCheckoutDate() { return checkoutDate; }
    public void setCheckoutDate(Date checkoutDate) { this.checkoutDate = checkoutDate; }

    public Date getDueDate() { return dueDate; }
    public void setDueDate(Date dueDate) { this.dueDate = dueDate; }

    public Date getReturnDate() { return returnDate; }
    public void setReturnDate(Date returnDate) { this.returnDate = returnDate; }

    public int getRenewals() { return renewals; }
    public void setRenewals(int renewals) { this.renewals = renewals; }
}