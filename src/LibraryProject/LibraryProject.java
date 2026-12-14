package LibraryProject;

import java.util.Scanner;
import java.util.ArrayList;

/**
 * Talks to the user through the console
 * and calls the model classes
 *
 */
public class LibraryProject {

    private static final String TRY_AGAIN_CONTACT_ADMIN = "Please try again later "
            + "or contact the system administrator.";

    // one Scanner for the whole program; nextLine() lets names/titles have spaces
    private static final Scanner scan = new Scanner(System.in);

    public static void main(String[] args) {
        int option = showMainMenu();

        while (option != -1) {
            switch (option) {
                case 1 -> showUserMenu();
                case 2 -> showBookMenu();
                case 3 -> showCheckoutMenu();
                case 4 -> showReportMenu();
                default -> System.out.println("Invalid option.");
            }
            option = showMainMenu();
        }

        DatabaseConnectionManager.closeConnection();
        System.out.println("Goodbye!");
    }

    private static int showMainMenu() {
        System.out.println("Enter 1 to manage users, "
                + "enter 2 to manage books, "
                + "enter 3 to check out books, "
                + "enter 4 to see reports, "
                + "enter -1 to exit");
        return readInt();
    }

// input
    private static int readInt() {
        while (true) {
            String line = scan.nextLine().trim();
            try {
                return Integer.parseInt(line);
            }
            catch (NumberFormatException e) {
                System.out.print("Please enter a number: ");
            }
        }
    }

    private static int readInt(String prompt) {
        System.out.print(prompt);
        return readInt();
    }

    private static String readLine(String prompt) {
        System.out.print(prompt);
        return scan.nextLine().trim();
    }

    // ---------- users ----------

    private static void showUserMenu() {
        System.out.println("Enter 1 to add a user, "
                + "enter 2 to log in, "
                + "enter 3 to update user info, "
                + "enter 4 to update a password, "
                + "enter 5 to remove a user.");
        int option = readInt();
        switch (option) {
            case 1 -> addUser();
            case 2 -> login();
            case 3 -> updateUserInfo();
            case 4 -> updatePassword();
            case 5 -> removeUser();
            default -> System.out.println("Invalid option.");
        }
    }

    private static void addUser() {
        String first = readLine("First name: ");
        String last = readLine("Last name: ");
        String email = readLine("Email: ");
        String password = readLine("Password: ");
        String phone = readLine("Phone: ");
        User newUser = new User(first, last, email, password, phone);

        try {
            newUser.insert();
            System.out.println("User added.");
        }
        catch (InternalException e) {
            System.out.println("Cannot create the new user. " + TRY_AGAIN_CONTACT_ADMIN);
        }
    }

    private static void login() {
        String email = readLine("Email: ");
        String password = readLine("Password: ");

        try {
            User user = User.login(email, password);
            if (user == null) {
                System.out.println("Wrong email or password.");
            }
            else {
                System.out.println("Welcome, " + user.getFirstName()
                        + "! Your user ID is " + user.getUserId() + ".");
            }
        }
        catch (InternalException e) {
            System.out.println("Cannot log in. " + TRY_AGAIN_CONTACT_ADMIN);
        }
    }

    private static void updateUserInfo() {
        int id = readInt("User ID: ");

        try {
            User user = User.getUser(id);
            if (user == null) {
                System.out.println("No user with that ID.");
                return;
            }
            System.out.println("Press Enter to keep the current value.");
            String first = readLine("First name [" + user.getFirstName() + "]: ");
            String last = readLine("Last name [" + user.getLastName() + "]: ");
            String email = readLine("Email [" + user.getEmail() + "]: ");
            String phone = readLine("Phone [" + user.getPhone() + "]: ");

            if (!first.isEmpty()) user.setFirstName(first);
            if (!last.isEmpty()) user.setLastName(last);
            if (!email.isEmpty()) user.setEmail(email);
            if (!phone.isEmpty()) user.setPhone(phone);

            user.updateInfo();
            System.out.println("User info updated.");
        }
        catch (InternalException e) {
            System.out.println("Cannot update the user. " + TRY_AGAIN_CONTACT_ADMIN);
        }
    }

    private static void updatePassword() {
        int id = readInt("User ID: ");

        try {
            User user = User.getUser(id);
            if (user == null) {
                System.out.println("No user with that ID.");
                return;
            }
            user.updatePassword(readLine("New password: "));
            System.out.println("Password updated.");
        }
        catch (InternalException e) {
            System.out.println("Cannot update the password. " + TRY_AGAIN_CONTACT_ADMIN);
        }
    }

    private static void removeUser() {
        int id = readInt("User ID to remove: ");

        try {
            if (User.removeUser(id) > 0) {
                System.out.println("User removed.");
            }
            else {
                System.out.println("No user with that ID.");
            }
        }
        catch (InternalException e) {
            System.out.println("Cannot remove the user. " + TRY_AGAIN_CONTACT_ADMIN);
        }
    }

    // books

    private static void showBookMenu() {
        System.out.println("Enter 1 to add a book, "
                + "enter 2 to update a book, "
                + "enter 3 to remove a book, "
                + "enter 4 to browse all books, "
                + "enter 5 to search books.");
        int option = readInt();
        switch (option) {
            case 1 -> addBook();
            case 2 -> updateBook();
            case 3 -> removeBook();
            case 4 -> browseBooks();
            case 5 -> searchBooks();
            default -> System.out.println("Invalid option.");
        }
    }

    private static void addBook() {
        String title = readLine("Title: ");
        String author = readLine("Author: ");
        String genre = readLine("Genre: ");
        int year = readInt("Publication year: ");
        Book newBook = new Book(title, author, genre, year);

        try {
            newBook.insert();
            System.out.println("Book added.");
        }
        catch (InternalException e) {
            System.out.println("Cannot add the book. " + TRY_AGAIN_CONTACT_ADMIN);
        }
    }

    private static void updateBook() {
        int id = readInt("Book ID: ");

        try {
            Book book = Book.getBook(id);
            if (book == null) {
                System.out.println("No book with that ID.");
                return;
            }
            System.out.println("Press Enter to keep the current value.");
            String title = readLine("Title [" + book.getTitle() + "]: ");
            String author = readLine("Author [" + book.getAuthorName() + "]: ");
            String genre = readLine("Genre [" + book.getGenreName() + "]: ");
            String year = readLine("Publication year [" + book.getPubYear() + "]: ");

            if (!title.isEmpty()) book.setTitle(title);
            if (!author.isEmpty()) book.setAuthorName(author);
            if (!genre.isEmpty()) book.setGenreName(genre);
            if (!year.isEmpty()) book.setPubYear(Integer.parseInt(year));

            book.update();
            System.out.println("Book updated.");
        }
        catch (NumberFormatException e) {
            System.out.println("The year must be a number.");
        }
        catch (InternalException e) {
            System.out.println("Cannot update the book. " + TRY_AGAIN_CONTACT_ADMIN);
        }
    }

    private static void removeBook() {
        int id = readInt("Book ID to remove: ");

        try {
            if (Book.removeBook(id) > 0) {
                System.out.println("Book removed.");
            }
            else {
                System.out.println("No book with that ID.");
            }
        }
        catch (InternalException e) {
            System.out.println("Cannot remove the book. " + TRY_AGAIN_CONTACT_ADMIN);
        }
    }

    private static void browseBooks() {
        try {
            displayBooks(Book.browseBooks());
        }
        catch (InternalException e) {
            System.out.println("Operation failed. " + TRY_AGAIN_CONTACT_ADMIN);
        }
    }

    private static void searchBooks() {
        String keyword = readLine("Search title or author: ");

        try {
            displayBooks(Book.searchBooks(keyword));
        }
        catch (InternalException e) {
            System.out.println("Operation failed. " + TRY_AGAIN_CONTACT_ADMIN);
        }
    }

    private static void displayBooks(ArrayList<Book> books) {
        if (books.isEmpty()) {
            System.out.println("No books found.");
        }
        for (Book book : books) {
            System.out.println(book.getBookId() + ": " + book.getTitle()
                    + " by " + book.getAuthorName()
                    + " (" + book.getGenreName() + ", " + book.getPubYear() + ")");
        }
        System.out.println("");
    }

    // checkouts

    private static void showCheckoutMenu() {
        System.out.println("Enter 1 to list books available to check out, "
                + "enter 2 to check out books, "
                + "enter 3 to return a book, "
                + "enter 4 to renew a book, "
                + "enter 5 to see a user's books.");
        int option = readInt();
        switch (option) {
            case 1 -> listAvailableBooks();
            case 2 -> checkoutBooks();
            case 3 -> returnBook();
            case 4 -> renewBook();
            case 5 -> listUserBooks();
            default -> System.out.println("Invalid option.");
        }
    }

    private static void listAvailableBooks() {
        try {
            displayBooks(Book.getAvailableBooks());
        }
        catch (InternalException e) {
            System.out.println("Operation failed. " + TRY_AGAIN_CONTACT_ADMIN);
        }
    }

    private static void checkoutBooks() {
        int userId = readInt("User ID: ");
        String line = readLine("Book IDs to check out, separated by commas (e.g. 3,5): ");

        ArrayList<Integer> bookIds = new ArrayList<>();
        try {
            for (String part : line.split(",")) {
                bookIds.add(Integer.parseInt(part.trim()));
            }
        }
        catch (NumberFormatException e) {
            System.out.println("Book IDs must be numbers.");
            return;
        }

        try {
            int count = Checkout.checkoutBooks(userId, bookIds);
            System.out.println(count + " book(s) checked out. Due in 14 days.");
        }
        catch (InternalException e) {
            // if the book is not available
            System.out.println("Cannot check out. " + e.getMessage());
        }
    }

    private static void returnBook() {
        int id = readInt("Checkout ID: ");

        try {
            if (Checkout.returnBook(id) > 0) {
                System.out.println("Book returned.");
            }
            else {
                System.out.println("No open checkout with that ID.");
            }
        }
        catch (InternalException e) {
            System.out.println("Cannot return the book. " + TRY_AGAIN_CONTACT_ADMIN);
        }
    }

    private static void renewBook() {
        int id = readInt("Checkout ID: ");

        try {
            if (Checkout.renewBook(id) > 0) {
                System.out.println("Book renewed for 14 more days.");
            }
            else {
                System.out.println("No open checkout with that ID.");
            }
        }
        catch (InternalException e) {
            System.out.println("Cannot renew the book. " + TRY_AGAIN_CONTACT_ADMIN);
        }
    }

    private static void listUserBooks() {
        int userId = readInt("User ID: ");
        int sort = readInt("Enter 1 to order by return date, enter 2 to order by title: ");
        String sortBy = (sort == 2) ? "title" : "due";

        try {
            ArrayList<Checkout> checkouts = Checkout.getUserBooks(userId, sortBy);
            if (checkouts.isEmpty()) {
                System.out.println("This user has no checkouts.");
            }
            for (Checkout c : checkouts) {
                String status = (c.getReturnDate() == null)
                        ? "not returned" : "returned " + c.getReturnDate();
                System.out.println("Checkout " + c.getCheckoutId() + ": " + c.getTitle()
                        + " | due " + c.getDueDate() + " | " + status
                        + " | renewals: " + c.getRenewals());
            }
            System.out.println("");
        }
        catch (InternalException e) {
            System.out.println("Operation failed. " + TRY_AGAIN_CONTACT_ADMIN);
        }
    }

    // reports

    private static void showReportMenu() {
        try {
            System.out.println("Total checkouts: " + ReportGenerator.getTotalCheckouts());
            System.out.println("Most popular book: " + ReportGenerator.getMostPopularBook());
            System.out.println("Most active user: " + ReportGenerator.getMostActiveUser());
            System.out.println("Most popular genre: " + ReportGenerator.getMostPopularGenre());
            System.out.println("Most popular author: " + ReportGenerator.getMostPopularAuthor());
            System.out.println("Most popular decade: " + ReportGenerator.getMostPopularDecade());
            System.out.printf("Books checked out right now: %.1f%%%n",
                    ReportGenerator.getPercentCheckedOut());
            System.out.println("");
        }
        catch (InternalException e) {
            System.out.println("Cannot generate the report. " + TRY_AGAIN_CONTACT_ADMIN);
        }
    }
}
