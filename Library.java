//package ph.com.bpi.m2project2;
package M4_Project_Grp2;

import java.util.LinkedList;

// LOG: SLF4J imports for class-level logging with Logback backend.
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Library extends Book {

    // LOG: Logger bound to this class for loan operations tracing.
    private static final Logger log = LoggerFactory.getLogger(Library.class);

    private LinkedList<Loan> loans = new LinkedList<>();

    public Library() { }

    public Library(Integer id, String title, String author) {
        super();
        this.setId(id);
        this.setTitle(title);
        this.setAuthor(author);
        this.isBorrowed();
    }

    public LinkedList<Loan> getLoans() {
        // LOG: Defensive re-init trace in case loans becomes null.
        if (loans == null) {
            loans = new LinkedList<>();
            log.warn("Loans list was null. Reinitialized.");
        }
        return loans;
    }

    public void removeLoan(int id) {
        try {
            int before = loans.size();
            loans.removeIf(loan -> loan.getBook() != null && loan.getBook().getId() == id);
            int after = loans.size();
            // LOG: Record how many loan entries were removed (usually 0 or 1).
            log.info("removeLoan for bookId={} removed={}", id, (before - after));
        } catch (Exception e) {
            // LOG: Failure trace for loan removal.
            log.error("Error removing loan for bookId={}", id, e);
        }
    }

    public void addLoan(Loan loan) {
        try {
            if (loan == null) {
                // LOG: Guard trace against null.
                log.warn("Attempted to add null loan.");
                return;
            }
            loans.add(loan);
            // LOG: Record who borrowed (if known).
            log.info("Loan added for user={}", (loan.getUser() != null ? loan.getUser().getName() : "unknown"));
        } catch (Exception e) {
            // LOG: Failure trace for loan addition.
            log.error("Error adding loan", e);
        }
    }
}
