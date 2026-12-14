package LibraryProject;

import java.sql.Connection;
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
 * a book in the catalog
 */
public class Book {
    private int bookId;
    private String title;
    private String authorName;
    private String genreName;
    private int pubYear;
    private boolean isActive;

    private static final Logger logger = Logger.getLogger("Book");

    static {
        try {
            FileHandler fileHandler =
                    new FileHandler("Book.log", true);

            fileHandler.setFormatter(new SimpleFormatter());
            logger.setUseParentHandlers(false);

            logger.addHandler(fileHandler);

        } catch (IOException e) {
            System.out.println("The operation cannot be completed, please contact the system administrator.");
        }
    }

    // joins book with author and genre to get names
    private static final String SELECT_BOOKS =
            "SELECT b.book_id, b.title, a.author_name, g.genre_name, b.pub_year, b.is_active "
            + "FROM book b "
            + "JOIN author a ON b.author_id = a.author_id "
            + "JOIN genre g ON b.genre_id = g.genre_id ";

    public Book(int bookId, String title, String authorName,
                String genreName, int pubYear, boolean isActive) {
        this.bookId = bookId;
        this.title = title;
        this.authorName = authorName;
        this.genreName = genreName;
        this.pubYear = pubYear;
        this.isActive = isActive;
    }

    // used for a new book before the database gives it an id
    public Book(String title, String authorName, String genreName, int pubYear) {
        this(0, title, authorName, genreName, pubYear, true);
    }

    private static ArrayList<Book> toList(ResultSet rs) throws SQLException {
        ArrayList<Book> books = new ArrayList<>();
        while (rs.next()) {
            books.add(new Book(rs.getInt("book_id"),
                    rs.getString("title"),
                    rs.getString("author_name"),
                    rs.getString("genre_name"),
                    rs.getInt("pub_year"),
                    rs.getBoolean("is_active")));
        }
        return books;
    }

    
    // This finds the id for a name, and adds the author/genre if it is new.
    
    private static int getOrCreateId(String table, String name) throws SQLException {
        Connection connection = DatabaseConnectionManager.getConnection();
        String idColumn = table + "_id";
        String nameColumn = table + "_name";

        PreparedStatement select = connection.prepareStatement(
                "SELECT " + idColumn + " FROM " + table + " WHERE " + nameColumn + " = ?");
        select.setString(1, name);
        ResultSet rs = select.executeQuery();
        if (rs.next()) {
            return rs.getInt(1);
        }

        PreparedStatement insert = connection.prepareStatement(
                "INSERT INTO " + table + " (" + nameColumn + ") VALUES (?)",
                PreparedStatement.RETURN_GENERATED_KEYS);
        insert.setString(1, name);
        insert.executeUpdate();
        ResultSet keys = insert.getGeneratedKeys();
        keys.next();
        return keys.getInt(1);
    }

    public int insert() throws InternalException {
        String insert = "INSERT INTO book (title, author_id, genre_id, pub_year) "
                + "VALUES (?, ?, ?, ?)";
        int count = 0;

        try {
            PreparedStatement statement =
                    DatabaseConnectionManager.getConnection().prepareStatement(insert);
            statement.setString(1, this.title);
            statement.setInt(2, getOrCreateId("author", this.authorName));
            statement.setInt(3, getOrCreateId("genre", this.genreName));
            statement.setInt(4, this.pubYear);
            count = statement.executeUpdate();
        }
        catch (SQLException e) {
            logger.log(Level.SEVERE, e.getMessage());
            throw new InternalException("Failed to insert book.");
        }
        return count;
    }

    // update book info from this object's fields
    public int update() throws InternalException {
        String update = "UPDATE book SET title = ?, author_id = ?, genre_id = ?, pub_year = ? "
                + "WHERE book_id = ?";
        int count = 0;

        try {
            PreparedStatement statement =
                    DatabaseConnectionManager.getConnection().prepareStatement(update);
            statement.setString(1, this.title);
            statement.setInt(2, getOrCreateId("author", this.authorName));
            statement.setInt(3, getOrCreateId("genre", this.genreName));
            statement.setInt(4, this.pubYear);
            statement.setInt(5, this.bookId);
            count = statement.executeUpdate();
        }
        catch (SQLException e) {
            logger.log(Level.SEVERE, e.getMessage());
            throw new InternalException("Failed to update book.");
        }
        return count;
    }

    // remove and make sure old checkout records still work
    public static int removeBook(int bookId) throws InternalException {
        String update = "UPDATE book SET is_active = FALSE WHERE book_id = ?";
        int count = 0;

        try {
            PreparedStatement statement =
                    DatabaseConnectionManager.getConnection().prepareStatement(update);
            statement.setInt(1, bookId);
            count = statement.executeUpdate();
        }
        catch (SQLException e) {
            logger.log(Level.SEVERE, e.getMessage());
            throw new InternalException("Failed to remove book.");
        }
        return count;
    }

    public static Book getBook(int bookId) throws InternalException {
        try {
            PreparedStatement statement = DatabaseConnectionManager.getConnection()
                    .prepareStatement(SELECT_BOOKS + "WHERE b.book_id = ?");
            statement.setInt(1, bookId);
            ArrayList<Book> books = toList(statement.executeQuery());
            return books.isEmpty() ? null : books.get(0);
        }
        catch (SQLException e) {
            logger.log(Level.SEVERE, e.getMessage());
            throw new InternalException("Failed to get book.");
        }
    }

    public static ArrayList<Book> browseBooks() throws InternalException {
        try {
            PreparedStatement statement = DatabaseConnectionManager.getConnection()
                    .prepareStatement(SELECT_BOOKS + "WHERE b.is_active = TRUE ORDER BY b.title");
            return toList(statement.executeQuery());
        }
        catch (SQLException e) {
            logger.log(Level.SEVERE, e.getMessage());
            throw new InternalException("Failed to browse books.");
        }
    }

    // search by part of the title or author name
    public static ArrayList<Book> searchBooks(String keyword) throws InternalException {
        try {
            PreparedStatement statement = DatabaseConnectionManager.getConnection()
                    .prepareStatement(SELECT_BOOKS
                    + "WHERE b.is_active = TRUE AND (b.title LIKE ? OR a.author_name LIKE ?) "
                    + "ORDER BY b.title");
            statement.setString(1, "%" + keyword + "%");
            statement.setString(2, "%" + keyword + "%");
            return toList(statement.executeQuery());
        }
        catch (SQLException e) {
            logger.log(Level.SEVERE, e.getMessage());
            throw new InternalException("Failed to search books.");
        }
    }

    // books a user can check out (active and not currently checked out)
    public static ArrayList<Book> getAvailableBooks() throws InternalException {
        try {
            PreparedStatement statement = DatabaseConnectionManager.getConnection()
                    .prepareStatement(SELECT_BOOKS
                    + "WHERE b.is_active = TRUE "
                    + "AND b.book_id NOT IN (SELECT book_id FROM checkout WHERE return_date IS NULL) "
                    + "ORDER BY b.title");
            return toList(statement.executeQuery());
        }
        catch (SQLException e) {
            logger.log(Level.SEVERE, e.getMessage());
            throw new InternalException("Failed to get available books.");
        }
    }

    public int getBookId() { return bookId; }
    public void setBookId(int bookId) { this.bookId = bookId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAuthorName() { return authorName; }
    public void setAuthorName(String authorName) { this.authorName = authorName; }

    public String getGenreName() { return genreName; }
    public void setGenreName(String genreName) { this.genreName = genreName; }

    public int getPubYear() { return pubYear; }
    public void setPubYear(int pubYear) { this.pubYear = pubYear; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean isActive) { this.isActive = isActive; }
}
