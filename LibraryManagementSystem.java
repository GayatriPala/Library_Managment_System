import java.sql.*;
import java.util.Scanner;

public class LibraryManagementSystem {
    static final String URL = "jdbc:mysql://localhost:3306/library_db";
    static final String USER = "root"; // your MySQL username
    static final String PASSWORD = "Gayatri@1612"; // your MySQL password

    static Connection conn;
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        try {
            conn = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("✅ Connected to Database Successfully!\n");

            int choice;
            do {
                System.out.println("====== LIBRARY MANAGEMENT SYSTEM ======");
                System.out.println("1. Add Book");
                System.out.println("2. View All Books");
                System.out.println("3. Search Book");
                System.out.println("4. Issue Book");
                System.out.println("5. Return Book");
                System.out.println("6. Exit");
                System.out.print("Enter your choice: ");
                choice = sc.nextInt();
                sc.nextLine(); // consume newline

                switch (choice) {
                    case 1 -> addBook();
                    case 2 -> viewBooks();
                    case 3 -> searchBook();
                    case 4 -> issueBook();
                    case 5 -> returnBook();
                    case 6 -> System.out.println("Exiting... Goodbye!");
                    default -> System.out.println("Invalid choice. Try again!");
                }
            } while (choice != 6);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Add Book
    public static void addBook() {
        try {
            System.out.print("Enter book title: ");
            String title = sc.nextLine();
            System.out.print("Enter author name: ");
            String author = sc.nextLine();
            System.out.print("Enter quantity: ");
            int qty = sc.nextInt();

            String sql = "INSERT INTO books(title, author, quantity) VALUES (?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, title);
            ps.setString(2, author);
            ps.setInt(3, qty);
            ps.executeUpdate();
            System.out.println("✅ Book added successfully!\n");
        } catch (Exception e) {
            System.out.println("❌ Error adding book!");
        }
    }

    // View Books
    public static void viewBooks() {
        try {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM books");
            System.out.println("\n📚 List of Books:");
            while (rs.next()) {
                System.out.printf("ID: %d | Title: %s | Author: %s | Quantity: %d%n",
                        rs.getInt("book_id"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getInt("quantity"));
            }
            System.out.println();
        } catch (Exception e) {
            System.out.println("❌ Error retrieving books!");
        }
    }

    // Search Book
    public static void searchBook() {
        try {
            System.out.print("Enter book title to search: ");
            String title = sc.nextLine();
            String sql = "SELECT * FROM books WHERE title LIKE ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, "%" + title + "%");
            ResultSet rs = ps.executeQuery();
            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.printf("Found -> ID: %d | Title: %s | Author: %s | Quantity: %d%n",
                        rs.getInt("book_id"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getInt("quantity"));
            }
            if (!found) System.out.println("❌ No book found with that title!");
        } catch (Exception e) {
            System.out.println("❌ Error searching book!");
        }
    }

    // Issue Book
    public static void issueBook() {
        try {
            System.out.print("Enter User ID: ");
            int userId = sc.nextInt();
            System.out.print("Enter Book ID: ");
            int bookId = sc.nextInt();

            String check = "SELECT quantity FROM books WHERE book_id=?";
            PreparedStatement ps = conn.prepareStatement(check);
            ps.setInt(1, bookId);
            ResultSet rs = ps.executeQuery();

            if (rs.next() && rs.getInt("quantity") > 0) {
                String issue = "INSERT INTO issued_books(user_id, book_id, issue_date) VALUES (?, ?, CURDATE())";
                PreparedStatement ps2 = conn.prepareStatement(issue);
                ps2.setInt(1, userId);
                ps2.setInt(2, bookId);
                ps2.executeUpdate();

                String updateQty = "UPDATE books SET quantity=quantity-1 WHERE book_id=?";
                PreparedStatement ps3 = conn.prepareStatement(updateQty);
                ps3.setInt(1, bookId);
                ps3.executeUpdate();

                System.out.println("✅ Book issued successfully!\n");
            } else {
                System.out.println("❌ Book not available!");
            }
        } catch (Exception e) {
            System.out.println("❌ Error issuing book!");
        }
    }

    // Return Book
    public static void returnBook() {
        try {
            System.out.print("Enter Book ID to return: ");
            int bookId = sc.nextInt();
            System.out.print("Enter User ID: ");
            int userId = sc.nextInt();

            String deleteIssue = "DELETE FROM issued_books WHERE user_id=? AND book_id=?";
            PreparedStatement ps = conn.prepareStatement(deleteIssue);
            ps.setInt(1, userId);
            ps.setInt(2, bookId);
            int rows = ps.executeUpdate();

            if (rows > 0) {
                String updateQty = "UPDATE books SET quantity=quantity+1 WHERE book_id=?";
                PreparedStatement ps2 = conn.prepareStatement(updateQty);
                ps2.setInt(1, bookId);
                ps2.executeUpdate();
                System.out.println("✅ Book returned successfully!\n");
            } else {
                System.out.println("❌ No record found for this issue!");
            }
        } catch (Exception e) {
            System.out.println("❌ Error returning book!");
        }
    }
}
