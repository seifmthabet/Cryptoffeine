package tech.seifmthabet;

import java.io.IOException;
import java.nio.file.NoSuchFileException;
import java.security.GeneralSecurityException;
import java.util.InputMismatchException;
import java.util.Scanner;


public class Main {
    static Scanner scanner = new Scanner(System.in);
    static String password;
    static String filePath;
    static boolean running = true;
    static void main() {
        while(running) {
            try {
                menu();
                System.out.println();
                System.out.print("Enter Your Choice : ");
                int choice = scanner.nextInt();
                while (choice < 0 || choice > 2) {
                    System.out.print("Invalid Choice. Please Enter Your Choice : ");
                    choice = scanner.nextInt();
                }
                scanner.nextLine();
                System.out.println();
                if  (choice == 0) {
                    System.out.println("Good Bye!");
                    running = false;
                    continue;
                }

                System.out.println("══════════════════════════════");
                System.out.print("Enter File Path: ");
                filePath = scanner.nextLine();
                System.out.println();
                System.out.print("Enter Password: ");
                if (System.console() != null) {
                    password = new String(System.console().readPassword());
                } else {
                    password = scanner.nextLine();
                }

                switch (choice) {
                    case 1:
                        CryptoUtils.encryptFile(filePath, password);
                        System.out.println();
                        System.out.printf(" %-26s%n","\u001B[32m File Encrypted Successfully! \u001B[0m");
                        break;
                    case 2:
                        CryptoUtils.decryptFile(filePath, password);
                        System.out.println();
                        System.out.printf(" %-26s%n","\u001B[32m File Decrypted Successfully! \u001B[0m");
                        break;
                }

            } catch (InputMismatchException e) {
                System.out.printf("%n \u001B[31m Invalid input. Please enter a number. \u001B[0m%n");
                scanner.nextLine(); // clear bad input

            } catch (NoSuchFileException e) {
                System.out.printf("%n \u001B[31m File not found: %s \u001B[0m%n", e.getFile());

            } catch (IOException e) {
                System.out.printf("%n \u001B[31m File error: %s \u001B[0m%n", e.getMessage());

            } catch (SecurityException | IllegalArgumentException e) {
                System.out.printf("%n \u001B[31m %s \u001B[0m%n", e.getMessage());

            } catch (GeneralSecurityException e) {
                System.out.printf("%n \u001B[31m Encryption error: %s \u001B[0m%n", e.getMessage());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }

            if (running) {
                System.out.println();
                System.out.print("Would you like to continue? (y/n): ");
                String answer = scanner.nextLine().trim().toLowerCase();
                if (answer.equals("n") || answer.equals("no")) {
                    System.out.println("Good Bye!");
                    running = false;
                }
                System.out.println();
            }
        }
        scanner.close();

    }

    static void menu() {
        System.out.println("╔════════════════════════════╗");
        System.out.printf("║ %-26s     ║ %n", "  \u001B[36m     Cryptoffeine   \u001B[0m");
        System.out.println("╠════════════════════════════╣");
        System.out.println("║ 1- Encrypt File            ║");
        System.out.println("║ 2- Decrypt File            ║");
        System.out.println("║ 0- Exit                    ║");
        System.out.println("╚════════════════════════════╝");
    }
}
