//package ph.com.bpi.m2project2;
package M4_Project_Grp2;

import java.util.Scanner;
import java.util.Queue;
import java.util.LinkedList;
import org.slf4j.Logger;               
import org.slf4j.LoggerFactory;      

	public class LibraryApplication {

    private static final Logger log = LoggerFactory.getLogger(LibraryApplication.class);

    private User user;
    private Library library;
    private final Queue<Books> listbook = new LinkedList<>();

    static class Books {
        private final int id;
        private String title;
        private String author;
        public Books(int id, String title, String author) {
            this.id = id; this.title = title; this.author = author;
        }
        public int getId() { return id; }
        public String getTitle() { return title; }
        public String getAuthor() { return author; }
        public void setTitle(String title) { this.title = title; }
        public void setAuthor(String author) { this.author = author; }
        @Override public String toString() { return id + " | " + title + " | " + author; }
    }
    
    // START MENU

    public void start() {
        log.info("LibraryApplication starting...");
        try (Scanner scanner = new Scanner(System.in)) {

            System.out.print("Enter your name: ");
            String name = scanner.nextLine();
            this.user = new User(name);
            log.info("Active user: {}", name);

            this.library = new Library();
            initialBooks();
            boolean running = true;

            while (running) {
                try {
                    System.out.println("\n===== LIBRARY MENU =====");
                    System.out.println("[1] Display All Books");
                    System.out.println("[2] Display Available Books");
                    System.out.println("[3] Display Borrowed Books");
                    System.out.println("[4] Borrow Book");
                    System.out.println("[5] Return Book");
                    System.out.println("[6] Add Book");
                    System.out.println("[7] Remove Book");
                    System.out.println("[8] Update Book");
                    System.out.println("[0] Exit");
                    System.out.print("Choose option: ");

             
                    int choice = InputValidation.requireInt(scanner);

                    if (choice == 1) displayAllBooks();
                    else if (choice == 2) displayAvailableBooks();
                    else if (choice == 3) displayBorrowedBooks();
                    else if (choice == 4) borrowBook(scanner);
                    else if (choice == 5) returnBook(scanner);
                    else if (choice == 6) addBook(scanner);
                    else if (choice == 7) removeBook(scanner);
                    else if (choice == 8) updateBook(scanner);
                    else if (choice == 0) {
                        running = false;
                        log.info("User selected Exit.");
                    } else {
                        System.out.println("Invalid selection.");
                        log.warn("Invalid menu selection: {}", choice);
                    }

                } catch (Exception e) { 
                    log.warn("Menu input error: {}", e.getMessage()); 
                    System.out.println(e.getMessage());              
                
                }
            }

        } catch (Exception e) {
            log.error("Fatal error during application start", e);
            System.out.println("A critical error occurred. Exiting application.");
        }
        log.info("LibraryApplication ended.");
    }

    public void initialBooks() {
        try {
            listbook.add(new Books(1, "Java Basics", "Author A"));
            listbook.add(new Books(2, "Advanced Java", "Author B"));
            listbook.add(new Books(3, "OOP Concepts", "Author C"));
            listbook.add(new Books(4, "Data Structures", "Author D"));
            listbook.add(new Books(5, "Algorithms", "Author E"));
            log.info("Initial books loaded into available list: {}", listbook.size());
        } catch (Exception e) {
            log.error("Error initializing books", e);
        }
    }
    
    // DISPLAY ALL BOOKS

    public void displayAllBooks() {
        System.out.println("\n--- ALL BOOKS ---");
        System.out.println("Book ID | Title | Author");
        try {
            for (Books b : listbook) {
                System.out.println(b.getId() + " | " + b.getTitle() + " | " + b.getAuthor());
            }
            LinkedList<Loan> loans = library.getLoans();
            if (loans != null && !loans.isEmpty()) {
                for (Loan loan : loans) {
                    Books borrowedBook = loan.getBook();
                    System.out.println(borrowedBook.getId() + " | " + borrowedBook.getTitle() + " | " +
                            borrowedBook.getAuthor() + " (Borrowed)");
                }
            }
            if (listbook.isEmpty() && (loans == null || loans.isEmpty())) {
                System.out.println("Nothing to display.");
            }
        } catch (NullPointerException npe) {
            log.warn("Attempted to display books but library or loans was null", npe);
            System.out.println("Unable to display books at the moment.");
        } catch (Exception e) {
            log.error("Error displaying all books", e);
            System.out.println("Unable to display books right now.");
        }
    }
    
  // DISPLAYAVAILABLE BOOKS
    
    public void displayAvailableBooks() {
        System.out.println("\n--- AVAILABLE BOOKS ---");
        System.out.println("Book ID | Title | Author");
        boolean found = false;
        try {
            for (Books b : listbook) {
                System.out.println(b.getId() + " | " + b.getTitle() + " | " + b.getAuthor());
                found = true;
            }
            if (!found) {
                System.out.println("Nothing to display.");
            }
        } catch (Exception e) {
            log.error("Error displaying available books", e);
            System.out.println("An error occurred while displaying available books.");
        }
    }

    // DISPLAYEDBORROWEDBOOK
    private void displayBorrowedBooks() {
        System.out.println("\n--- BORROWED BOOKS ---");
        try {
            LinkedList<Loan> loans = library.getLoans();
            if (loans == null || loans.isEmpty()) {
                System.out.println("Nothing to display.");
                return;
            }
            for (Loan loan : loans) {
                System.out.println(loan.getBook().getTitle() +
                        " borrowed by " + loan.getUser().getName());
            }
        } catch (Exception e) {
            log.error("Error displaying borrowed books", e);
            System.out.println("An error occurred while displaying borrowed books.");
        }
    }
    
    // BORROWEDBOOK

    private void borrowBook(Scanner scanner) {
        try { 
            if (user.getBorrowedCount() >= 5) {
                System.out.println("Borrow limit reached.");
                log.warn("Borrow limit reached for user: {}", user.getName());
                return; 
            }

            System.out.println("\n--- BORROW A BOOK ---");
            displayAllBooks();

        
            int id = InputValidation.requireInt(scanner, "Enter Book ID to borrow: ");

            Books bookToBorrow = null;
            for (Books b : listbook) {
                if (b.getId() == id) {
                    bookToBorrow = b;
                    break;
                }
            }

            if (bookToBorrow != null) {
                library.setBorrowed(true);
                Loan loan = new Loan(user, bookToBorrow);
                library.addLoan(loan);
                user.incrementBorrowed();
                listbook.remove(bookToBorrow);
                log.info("Borrowed: '{}' by user {}", bookToBorrow.getTitle(), user.getName());
                System.out.println("You borrowed: " + bookToBorrow.getTitle());
                return;
            } else {
                log.warn("Borrow failed. Book ID not found or unavailable: {}", id);
                System.out.println("Book is unavailable.");
                return;
            }

        } catch (Exception e) { 
            log.warn("Borrow error: {}", e.getMessage());
            System.out.println(e.getMessage());
            return;
        }
    }

    private void returnBook(Scanner scanner) {
        System.out.println("\n--- RETURN A BOOK ---");
        try { 
            LinkedList<Loan> currentLoans = library.getLoans();
            if (currentLoans == null || currentLoans.isEmpty()) {
                System.out.println("Nothing to return.");
                return; 
            }

            System.out.println("Book ID: | Title: | Author");
            for (Loan loan : currentLoans) {
                System.out.println(loan.getBook().getId() + " | " + loan.getBook().getTitle() + " | " + loan.getBook().getAuthor());
            }

           
            int choice = InputValidation.requireInt(scanner, "Select Book ID to return: ");

            Loan loanToRemove = null;
            for (Loan loan : currentLoans) {
                if (loan.getBook().getId() == choice) {
                    loanToRemove = loan;
                    break;
                }
            }

            if (loanToRemove != null) {
                library.setBorrowed(false); 
                listbook.add(loanToRemove.getBook());
                library.removeLoan(choice);
                user.decrementBorrowed();
                log.info("Returned: '{}' by user {}", loanToRemove.getBook().getTitle(), user.getName());
                System.out.println("Book returned.");
                return; 
            } else {
                log.warn("Return failed. User '{}' doesn't have book with ID: {}", user.getName(), choice);
                System.out.println("You don't have that book on loan.");
                return; 
            }

        } catch (Exception e) { 
            log.warn("Return error: {}", e.getMessage());
            System.out.println(e.getMessage());
            return; 
        }
    }

    public void addBook(Scanner sc) {
        System.out.println("\n--- ADD NEW BOOK ---");
        try {
             System.out.print("Enter Book ID: ");
            if (!sc.hasNextInt()) {
                System.out.println("Invalid input. ID must be a number.");
                log.warn("Non-numeric ID entered in addBook.");
                sc.next();
                return; 
            }
            int id = sc.nextInt();
            sc.nextLine();

            for (Books b : listbook) {
                if (b.getId() == id) {
                    System.out.println("Book ID already exists.");
                    log.warn("Attempt to add duplicate book ID: {}", id);
                    return; 
                }
            }

            System.out.print("Enter Book Title: ");
            String title = sc.nextLine();
            if (title.trim().isEmpty()) {
                System.out.println("Book Title cannot be empty.");
                log.warn("Empty title on addBook.");
                return; 
            }

            System.out.print("Enter Author of Book: ");
            String author = sc.nextLine();
            if (author.trim().isEmpty()) {
                System.out.println("Author of Book cannot be empty.");
                log.warn("Empty author on addBook.");
                return; 
            }

            listbook.add(new Books(id, title, author));
            log.info("Book added: {} | {} | {}", id, title, author);
            System.out.println("Book added.");

        } catch (Exception e) {
            log.error("Error adding book", e);
            System.out.println("An error occurred while adding the book.");
            return;  
        }
    }

    public void removeBook(Scanner sc) {
        System.out.println("\n--- REMOVE A BOOK ---");
        try {
            displayAllBooks();
            System.out.print("Enter Book ID to remove: ");

            if (!sc.hasNextInt()) {
                System.out.println("Invalid input. Please enter a valid Book ID.");
                log.warn("Non-numeric input on removeBook.");
                sc.next();
                return;  
            }

            int id = sc.nextInt();
            sc.nextLine();

            Books book = null;
            for (Books b : listbook) {
                if (b.getId() == id) {
                    book = b;
                    break;
                }
            }

            if (book != null) {
                listbook.remove(book);
                log.info("Removed available book ID: {}", id);
                System.out.println("Book removed from available list.");
                System.out.println(book.getId() + " | " + book.getTitle() + " | " + book.getAuthor());
                return;  
            }

            LinkedList<Loan> currentLoans = library.getLoans();
            Loan loanToRemove = null;
            for (Loan loan : currentLoans) {
                if (loan.getBook().getId() == id) {
                    loanToRemove = loan;
                    break;
                }
            }

            if (loanToRemove != null) {
                library.removeLoan(id);
                User borrower = loanToRemove.getUser();
                if (borrower != null) {
                    borrower.decrementBorrowed();
                }
                library.setBorrowed(false);

                log.info("Removed borrowed book (loan deleted), ID: {}", id);
                System.out.println("Borrowed book removed.");
                System.out.println(loanToRemove.getBook().getId() + " | " +
                        loanToRemove.getBook().getTitle() + " | " +
                        loanToRemove.getBook().getAuthor());
                return; 
            }

            log.warn("Attempted to remove non-existent book ID: {}", id);
            System.out.println("Book not found.");
            return; 

        } catch (Exception e) {
            log.error("Error removing book", e);
            System.out.println("An error occurred while removing the book.");
            return; 
        }
    }

    public void updateBook(Scanner sc) {
        System.out.println("\n--- UPDATE BOOK DETAILS ---");
        try {
            for (Books b : listbook) {
                System.out.println(b.getId() + " | " + b.getTitle() + " | " + b.getAuthor());
            }

            System.out.print("Enter Book ID to update: ");
            if (!sc.hasNextInt()) {
                System.out.println("Invalid input. ID must be a number.");
                log.warn("Non-numeric input on updateBook.");
                sc.next();
                return; 
            }
            int id = sc.nextInt();
            sc.nextLine();

            Books book = null;
            for (Books b : listbook) {
                System.out.println(b.getId() + " | " + b.getTitle() + " | " + b.getAuthor());
                if (b.getId() == id) {
                    book = b;
                    break;
                }
            }

            if (book == null) {
                log.warn("Update failed. Book ID not found: {}", id);
                System.out.println("Book not found.");
                return;  
            }

            System.out.println("Current Title: " + book.getTitle());
            System.out.print("Enter New Title (or press Enter to keep current): ");
            String newTitle = sc.nextLine();
            if (!newTitle.trim().isEmpty()) {
                book.setTitle(newTitle);
            }

            System.out.println("Current Author: " + book.getAuthor());
            System.out.print("Enter New Author (or press Enter to keep current): ");
            String newAuthor = sc.nextLine();
            if (!newAuthor.trim().isEmpty()) {
                book.setAuthor(newAuthor);
            }

            log.info("Updated book ID: {}", book.getId());
            System.out.println("Book updated.");

        } catch (Exception e) {
            log.error("Error updating book", e);
            System.out.println("An error occurred while updating the book.");
            return;  
        }
    }
}
