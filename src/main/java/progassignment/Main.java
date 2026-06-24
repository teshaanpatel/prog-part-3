package progassignment;

import java.util.List;
import java.util.Scanner;

/**
 * Console entry point for QuickChat.
 *
 * Runs the registration and login feature, the message menu, and the
 * stored-message tools. The user can move back to the previous menu at any
 * point so every option can be reached without restarting the program.
 *
 * @author Teshaan
 */
public class Main {

    public static void main(String[] args) {

        Scanner input = new Scanner(System.in);
        Login   login = new Login();

        // Registration
        System.out.println("=== Registration ===");

        String username, password, cell, regResult;

        while (true) {
            System.out.print("Enter username (must contain '_', max 5 chars): ");
            username = input.nextLine();

            System.out.print("Enter password (min 8 chars, uppercase, number, special char): ");
            password = input.nextLine();

            System.out.print("Enter cell number (+27...): ");
            cell = input.nextLine();

            regResult = login.registerUser(username, password, cell);
            System.out.println(regResult);

            if (regResult.equals("Registration successful.")) break;
        }

        // Login
        System.out.println("\n=== Login ===");
        boolean loggedIn = false;
        String  loginUser = "";

        while (!loggedIn) {
            System.out.print("Enter username: ");
            loginUser = input.nextLine();

            System.out.print("Enter password: ");
            String loginPass = input.nextLine();

            loggedIn = login.loginUser(loginUser, loginPass);
            System.out.println(login.returnLoginStatus(loggedIn));
        }

        // QuickChat
        System.out.println("\nWelcome to QuickChat.");

        System.out.print("How many messages do you wish to send? ");
        int numMessages = 0;
        while (true) {
            try {
                numMessages = Integer.parseInt(input.nextLine().trim());
                if (numMessages > 0) break;
                System.out.print("Please enter a positive number: ");
            } catch (NumberFormatException e) {
                System.out.print("Invalid input. Enter a number: ");
            }
        }

        int messageCounter = 0; // how many message slots have been used
        int msgNumber      = 0; // counter used when building the hash

        // Main menu loop. Keeps running until the user chooses Quit.
        boolean running = true;
        while (running) {

            System.out.println("\n--- QuickChat Menu ---");
            System.out.println("1) Send Messages");
            System.out.println("2) Show recently sent messages");
            System.out.println("3) Stored Messages");
            System.out.println("4) Quit");
            System.out.print("Choose an option: ");

            String choice = input.nextLine().trim();

            switch (choice) {

                case "1":
                    messageCounter = sendMessages(input, loginUser, numMessages, messageCounter, msgNumber);
                    msgNumber = messageCounter;
                    break;

                case "2":
                    System.out.println("Coming Soon.");
                    break;

                case "3":
                    storedMessagesMenu(input);
                    break;

                case "4":
                    System.out.println("Total messages sent: " + Message.returnTotalMessages());
                    System.out.println("\n" + Message.printMessages());
                    System.out.println("Goodbye!");
                    running = false;
                    break;

                default:
                    System.out.println("Invalid option. Please choose 1, 2, 3 or 4.");
            }
        }

        input.close();
    }

    /**
     * Lets the user enter messages up to the number chosen at start-up.
     * Typing "back" at the recipient prompt returns to the main menu without
     * using a slot, so the rest can be sent later.
     *
     * @return the updated number of message slots used.
     */
    private static int sendMessages(Scanner input, String loginUser,
                                    int numMessages, int messageCounter, int msgNumber) {

        if (messageCounter >= numMessages) {
            System.out.println("You have already used all " + numMessages + " message slot(s).");
            return messageCounter;
        }

        for (; messageCounter < numMessages; ) {

            // Recipient (type "back" to return to the main menu)
            String recipient;
            boolean goBack = false;
            while (true) {
                System.out.print("Enter recipient cell number (or type 'back'): ");
                recipient = input.nextLine().trim();
                if (recipient.equalsIgnoreCase("back")) {
                    goBack = true;
                    break;
                }
                Message tempMsg  = new Message(msgNumber, recipient, "placeholder");
                String  cellCheck = tempMsg.checkRecipientCell();
                System.out.println(cellCheck);
                if (cellCheck.equals("Cell phone number successfully captured.")) break;
            }
            if (goBack) {
                System.out.println("Returning to the main menu.");
                break;
            }

            // Message text
            String messageText;
            while (true) {
                System.out.print("Enter your message (max 250 characters): ");
                messageText = input.nextLine();
                String lengthCheck = Message.checkMessageLength(messageText);
                System.out.println(lengthCheck);
                if (lengthCheck.equals("Message ready to send.")) break;
            }

            msgNumber++;
            Message msg = new Message(msgNumber, loginUser, recipient, messageText);

            System.out.println("\nMessage ID   : " + msg.getMessageID());
            System.out.println("Message Hash : " + msg.getMessageHash());
            System.out.println("Recipient    : " + msg.getRecipient());
            System.out.println("Message      : " + msg.getMessageText());

            // Send / Disregard / Store
            int actionChoice = 0;
            while (actionChoice < 1 || actionChoice > 3) {
                System.out.println("\n1) Send Message");
                System.out.println("2) Disregard Message");
                System.out.println("3) Store Message to send later");
                System.out.print("Choose an action: ");
                try {
                    actionChoice = Integer.parseInt(input.nextLine().trim());
                } catch (NumberFormatException e) {
                    actionChoice = 0;
                }
            }

            System.out.println(msg.sentMessage(actionChoice));
            messageCounter++;
        }

        if (messageCounter >= numMessages) {
            System.out.println("\nAll " + numMessages + " message slot(s) used.");
        }
        System.out.println("Total messages sent: " + Message.returnTotalMessages());
        return messageCounter;
    }

    /**
     * Stored-message tools. Option 0 returns to the main menu, so the user can
     * try each feature and step back without restarting the program.
     */
    private static void storedMessagesMenu(Scanner input) {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- Stored Messages ---");
            System.out.println("1) Display sender and recipient of all messages");
            System.out.println("2) Display the longest message");
            System.out.println("3) Search for a message by Message ID");
            System.out.println("4) Search messages by recipient");
            System.out.println("5) Delete a message by Message Hash");
            System.out.println("6) Display full report of sent messages");
            System.out.println("7) Read stored messages from JSON file");
            System.out.println("0) Back to main menu");
            System.out.print("Choose an option: ");

            String choice = input.nextLine().trim();

            switch (choice) {
                case "1":
                    System.out.println("\n" + Message.displaySendersAndRecipients());
                    break;
                case "2":
                    System.out.println("\nLongest message:");
                    System.out.println(Message.displayLongestMessage());
                    break;
                case "3":
                    System.out.print("Enter the Message ID to search for: ");
                    String id = input.nextLine().trim();
                    System.out.println("\n" + Message.displayByMessageID(id));
                    break;
                case "4":
                    System.out.print("Enter the recipient cell number: ");
                    String cell = input.nextLine().trim();
                    List<String> found = Message.searchByRecipient(cell);
                    if (found.isEmpty()) {
                        System.out.println("No messages found for " + cell + ".");
                    } else {
                        System.out.println("\nMessages for " + cell + ":");
                        for (String text : found) {
                            System.out.println(" - " + text);
                        }
                    }
                    break;
                case "5":
                    System.out.print("Enter the Message Hash to delete: ");
                    String hash = input.nextLine().trim();
                    System.out.println("\n" + Message.deleteByHash(hash));
                    break;
                case "6":
                    System.out.println("\n" + Message.displayReport());
                    break;
                case "7":
                    System.out.println("\n" + Message.loadAndDisplayStoredJSON());
                    break;
                case "0":
                    back = true;
                    break;
                default:
                    System.out.println("Invalid option. Please choose 0-7.");
            }
        }
    }
}
