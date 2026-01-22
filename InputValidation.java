package M4_Project_Grp2;

import java.util.InputMismatchException;
import java.util.Scanner;

public final class InputValidation {

    private InputValidation() { }

    // Added: Reads an int from Scanner. If non-numeric, throws "Invalid Selection."
    public static int requireInt(Scanner sc) throws Exception {
        try {
            return sc.nextInt();
        } catch (InputMismatchException e) {
            sc.nextLine(); // Added: clear the invalid token from buffer
            throw new Exception("Invalid Selection."); // Added: as requested
        }
    }

    // Added: Same as requireInt but prints a prompt before reading
    public static int requireInt(Scanner sc, String prompt) throws Exception {
        System.out.print(prompt);
        return requireInt(sc);
    }
}
