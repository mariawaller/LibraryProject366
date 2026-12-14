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
 * a library user
 */
public class User {
    private int userId;
    private String firstName;
    private String lastName;
    private String email;
    private String password;
    private String phone;
    private boolean isActive;

    private static final Logger logger = Logger.getLogger("User");

    static {
        try {
            FileHandler fileHandler =
                    new FileHandler("User.log", true);

            fileHandler.setFormatter(new SimpleFormatter());
            logger.setUseParentHandlers(false);

            logger.addHandler(fileHandler);

        } catch (IOException e) {
            System.out.println("The operation cannot be completed, please contact the system administrator.");
        }
    }

    public User(int userId, String firstName, String lastName,
                String email, String password, String phone, boolean isActive) {
        this.userId = userId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.password = password;
        this.phone = phone;
        this.isActive = isActive;
    }

    // used for a new user before the database gives it an id
    public User(String firstName, String lastName,
                String email, String password, String phone) {
        this(0, firstName, lastName, email, password, phone, true);
    }

    // turns the current row of a ResultSet into a User
    private static User fromResultSet(ResultSet rs) throws SQLException {
        return new User(rs.getInt("user_id"),
                rs.getString("first_name"),
                rs.getString("last_name"),
                rs.getString("email"),
                rs.getString("password"),
                rs.getString("phone"),
                rs.getBoolean("is_active"));
    }

    public int insert() throws InternalException {
        String insert = "INSERT INTO users (first_name, last_name, email, password, phone) "
                + "VALUES (?, ?, ?, ?, ?)";
        int count = 0;

        try {
            PreparedStatement statement =
                    DatabaseConnectionManager.getConnection().prepareStatement(insert);
            statement.setString(1, this.firstName);
            statement.setString(2, this.lastName);
            statement.setString(3, this.email);
            statement.setString(4, this.password);
            statement.setString(5, this.phone);
            count = statement.executeUpdate();
        }
        catch (SQLException e) {
            logger.log(Level.SEVERE, e.getMessage());
            throw new InternalException("Failed to insert user.");
        }
        return count;
    }

    public static User getUser(int userId) throws InternalException {
        String select = "SELECT * FROM users WHERE user_id = ?";

        try {
            PreparedStatement statement =
                    DatabaseConnectionManager.getConnection().prepareStatement(select);
            statement.setInt(1, userId);
            ResultSet rs = statement.executeQuery();
            if (rs.next()) {
                return fromResultSet(rs);
            }
        }
        catch (SQLException e) {
            logger.log(Level.SEVERE, e.getMessage());
            throw new InternalException("Failed to get user.");
        }
        return null;
    }

    // returns the user if the email and password match, otherwise null
    public static User login(String email, String password) throws InternalException {
        String select = "SELECT * FROM users "
                + "WHERE email = ? AND password = ? AND is_active = TRUE";

        try {
            PreparedStatement statement =
                    DatabaseConnectionManager.getConnection().prepareStatement(select);
            statement.setString(1, email);
            statement.setString(2, password);
            ResultSet rs = statement.executeQuery();
            if (rs.next()) {
                return fromResultSet(rs);
            }
        }
        catch (SQLException e) {
            logger.log(Level.SEVERE, e.getMessage());
            throw new InternalException("Failed to log in.");
        }
        return null;
    }

    // update user info (name, email, phone) from this object's fields
    public int updateInfo() throws InternalException {
        String update = "UPDATE users SET first_name = ?, last_name = ?, "
                + "email = ?, phone = ? WHERE user_id = ?";
        int count = 0;

        try {
            PreparedStatement statement =
                    DatabaseConnectionManager.getConnection().prepareStatement(update);
            statement.setString(1, this.firstName);
            statement.setString(2, this.lastName);
            statement.setString(3, this.email);
            statement.setString(4, this.phone);
            statement.setInt(5, this.userId);
            count = statement.executeUpdate();
        }
        catch (SQLException e) {
            logger.log(Level.SEVERE, e.getMessage());
            throw new InternalException("Failed to update user info.");
        }
        return count;
    }

    public int updatePassword(String newPassword) throws InternalException {
        String update = "UPDATE users SET password = ? WHERE user_id = ?";
        int count = 0;

        try {
            PreparedStatement statement =
                    DatabaseConnectionManager.getConnection().prepareStatement(update);
            statement.setString(1, newPassword);
            statement.setInt(2, this.userId);
            count = statement.executeUpdate();
            this.password = newPassword;
        }
        catch (SQLException e) {
            logger.log(Level.SEVERE, e.getMessage());
            throw new InternalException("Failed to update password.");
        }
        return count;
    }

    // remove but for so old checkout records still work
    public static int removeUser(int userId) throws InternalException {
        String update = "UPDATE users SET is_active = FALSE WHERE user_id = ?";
        int count = 0;

        try {
            PreparedStatement statement =
                    DatabaseConnectionManager.getConnection().prepareStatement(update);
            statement.setInt(1, userId);
            count = statement.executeUpdate();
        }
        catch (SQLException e) {
            logger.log(Level.SEVERE, e.getMessage());
            throw new InternalException("Failed to remove user.");
        }
        return count;
    }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean isActive) { this.isActive = isActive; }
}
