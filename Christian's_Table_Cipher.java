import java.util.Scanner;

public class App {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("=== Christian's Table Cipher ===");
        System.out.println("Type 'out nako, byers' at Plain Text prompt to quit.");

        while (true) {
            System.out.print("\nPlain Text: ");
            String pt = scanner.nextLine();
            if (pt.equalsIgnoreCase("out nako, byers")) break;

           
            if (pt.matches(".*\\d.*")) {
                System.out.println("Error: Plaintext must not contain numbers (0-9).");
                continue;
            }

            System.out.print("Chan's Auto Key: ");
            String keyString = scanner.nextLine().trim();
            if (keyString.equalsIgnoreCase("out nako, byers")) break;

            
            if (!keyString.matches("[1-9]+")) {
                System.out.println("Error: Key must be a positive integer composed of digits 1..9 (no 0).");
                continue;
            }

            int numCols = keyString.length();
            int offsetCharLength = (pt.length() % numCols) == 0 ? 0 : numCols - (pt.length() % numCols);
            int numRows = (pt.length() + offsetCharLength) / numCols;

            System.out.println("\nNumber of columns: " + numCols);
            System.out.println("Number of rows: " + numRows);

            String encryptedText = encrypt(pt, keyString, numCols, numRows, offsetCharLength);
            System.out.println("\nEncrypted Text: " + encryptedText);

            String decryptedText = decrypt(encryptedText, keyString, numCols, numRows, offsetCharLength);
            System.out.println("\nDecrypted Text: " + decryptedText);
        }

        System.out.println("out nako, byers");
        scanner.close();
    }

    public static String encrypt(String text, String keyString, int numCols, int numRows, int offsetCharLength) {
       
        for (int i = 0; i < offsetCharLength; i++) text += "z";

        char[][] td = new char[numRows][numCols];
        int ptIndex = 0;
        for (int r = 0; r < numRows; r++) {
            for (int c = 0; c < numCols; c++) {
                td[r][c] = text.charAt(ptIndex++);
            }
        }

        System.out.println("\n====== Encryption Table ======");
        displayTable(td, numCols, numRows);

        
        StringBuilder encrypted = new StringBuilder();
        for (int i = 0; i < keyString.length(); i++) {
            int col = Character.getNumericValue(keyString.charAt(i));
            if (col < 1 || col > numCols) {
                throw new IllegalArgumentException("Key digit out of range: " + col);
            }
            for (int r = 0; r < numRows; r++) {
                encrypted.append(td[r][col - 1]);
            }
        }
        return encrypted.toString();
    }

    public static String decrypt(String text, String keyString, int numCols, int numRows, int offsetCharLength) {
        if (text.length() != numCols * numRows) {
            System.out.println("Warning: ciphertext length mismatch; expected " + (numCols * numRows) + " got " + text.length());
        }

        System.out.println("\n====== Decryption Table ======");
        
        String[] groups = new String[numCols];
        int idx = 0;
        for (int c = 0; c < numCols; c++) {
            StringBuilder sb = new StringBuilder();
            for (int r = 0; r < numRows && idx < text.length(); r++) {
                sb.append(text.charAt(idx++));
            }
            groups[c] = sb.toString();
            System.out.print("| " + groups[c] + " |  ");
        }
        System.out.println();

        
        char[][] td = new char[numRows][numCols];
        for (int i = 0; i < keyString.length(); i++) {
            int col = Character.getNumericValue(keyString.charAt(i));
            String g = groups[i];
            for (int r = 0; r < numRows; r++) {
                char ch = (r < g.length()) ? g.charAt(r) : 'z';
                td[r][col - 1] = ch;
            }
        }

        displayTable(td, numCols, numRows);

        
        StringBuilder decrypted = new StringBuilder();
        for (int r = 0; r < numRows; r++) {
            for (int c = 0; c < numCols; c++) {
                decrypted.append(td[r][c]);
            }
        }
        String result = decrypted.toString();
        if (offsetCharLength > 0 && offsetCharLength <= result.length()) {
            result = result.substring(0, result.length() - offsetCharLength);
        }
        return result;
    }

    public static void displayTable(char[][] td, int numCols, int numRows) {
        System.out.print("   ");
        for (int c = 0; c < numCols; c++) System.out.print("  " + (c + 1) + " ");
        System.out.println();
        printHLineTable(numCols);

        for (int r = 0; r < numRows; r++) {
            System.out.print("| " + (r + 1) + " ");
            for (int c = 0; c < numCols; c++) {
                System.out.print("| " + td[r][c] + " ");
            }
            System.out.println("|");
            printHLineTable(numCols);
        }
    }

    public static void printHLineTable(int numCols) {
        System.out.print("   ");
        for (int i = 0; i < numCols; i++) System.out.print("----");
        System.out.println("-");
    }
}
