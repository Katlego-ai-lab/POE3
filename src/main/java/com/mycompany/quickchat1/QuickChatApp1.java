/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.quickchat1;

import java.io.FileWriter;
import java.io.IOException;
import java.util.Scanner;

class Loginn {

    String username;
    String password;
    String firstname;
    String lastname;
    String cellPhoneNumber;

    boolean checkUserName(String u) {
        if (u == null) return false;
        return u.contains("_") && u.replaceAll("[^A-Za-z]", "").length() >= 5;
    }

    boolean checkLastName(String l) {
        return l != null && !l.trim().isEmpty();
    }

    boolean checkPassword(String p) {
        if (p == null) return false;

        boolean longEnough = p.length() >= 8;
        boolean hasUpper = p.matches(".*[A-Z].*");
        boolean hasNum = p.matches(".*\\d.*");
        boolean hasSpecial = p.matches(".*[^A-Za-z0-9].*");

        return longEnough && hasUpper && hasNum && hasSpecial;
    }

    boolean checkCellPhoneNumber(String cell) {
        return cell != null && cell.matches("^\\+27\\d{9}$");
    }

    boolean loginUser(String loginU, String loginP,String savedU, String savedP) {
        return loginU.equals(savedU) && loginP.equals(savedP);
    }
}

class Message {

    String messageID;
    String messageHash;
    String sender;
    String recipient;
    String messageText;
    String flag;

    public Message(String messageID, String messageHash,  String sender, String recipient,String messageText, String flag) {
                   
        this.messageID = messageID;
        this.messageHash = messageHash;
        this.sender = sender;
        this.recipient = recipient;
        this.messageText = messageText;
        this.flag = flag;
    }

    public String getMessageID() {
        return messageID;
    }

    public String getHash() {
        return messageHash;
    }

    public String getRecipient() {
        return recipient;
    }

    public String getMessageText() {
        return messageText;
    }

    public String toJSONString() {
        return "{"
                + "\"MessageID\":\"" + messageID + "\","
                + "\"MessageHash\":\"" + messageHash + "\","
                + "\"Sender\":\"" + sender + "\","
                + "\"Recipient\":\"" + recipient + "\","
                + "\"MessageText\":\"" + messageText + "\","
                + "\"Flag\":\"" + flag + "\""
                + "}";
    }

    @Override
    public String toString() {
        return "\nMessage ID: " + messageID
                + "\nHash: " + messageHash
                + "\nSender: " + sender
                + "\nRecipient: " + recipient
                + "\nMessage: " + messageText
                + "\nFlag: " + flag;
    }
}

public class QuickChatApp1 {

    static Message[] storedMessages = new Message[100];
    static int storedCount = 0;
    static int totalMessagesSent = 0;

    public static String createMessageHash(String messageID,  int messageIndex, String message) {
                                          

        String firstTwo = messageID.substring(0, 2);

        String[] words = message.trim().split("\\s+");

        String firstWord = words[0];
        String lastWord = words[words.length - 1];

        return (firstTwo + ":" + messageIndex + ":"  + firstWord + lastWord).toUpperCase();
                
    }

    public static String checkRecipientCell(String recipient) {

        if (recipient != null
                && recipient.startsWith("+")
                && recipient.length() >= 10) {
            return "Cell phone number successfully captured.";
        }  

        return "Cell phone number is incorrectly formatted.";
    }

    public static String checkMessageLength(String message) {

        if (message.length() <= 250) {
            return "Message ready to send.";
        }

        return "Message exceeds 250 characters by "
                + (message.length() - 250) + " characters.";
    }

    public static void saveMessagesToJson() throws IOException {

        try (FileWriter file = new FileWriter("messages.json")) {

            file.write("[\n");

            for (int i = 0; i < storedCount; i++) {

                file.write(storedMessages[i].toJSONString());

                if (i < storedCount - 1) {
                    file.write(",\n");
                }
            }

            file.write("\n]");

        }    }

    public static void addStoredMessage(Message msg) throws IOException {

        if (storedCount >= storedMessages.length) {
            System.out.println("Storage full!");
            return;
        }

        storedMessages[storedCount++] = msg;
        saveMessagesToJson();
    }

    public static void displayMessages() {

        if (storedCount == 0) {
            System.out.println("No messages stored.");
            return;
        }

        for (int i = 0; i < storedCount; i++) {
            System.out.println(storedMessages[i]);
            System.out.println("----------------------");
        }
    }

    public static void searchByID(Scanner scanner) {

        System.out.print("Enter Message ID: ");
        String id = scanner.nextLine();

        for (int i = 0; i < storedCount; i++) {

            if (storedMessages[i].getMessageID() .equalsIgnoreCase(id)) {
                   

                System.out.println(storedMessages[i]);
                return;
            }
        }

        System.out.println("Message not found.");
    }

    public static void searchByRecipient(Scanner scanner) {

        System.out.print("Enter Recipient: ");
        String recipient = scanner.nextLine();

        boolean found = false;

        for (int i = 0; i < storedCount; i++) {

            if (storedMessages[i].getRecipient()  .equalsIgnoreCase(recipient)) {
                    
                System.out.println(storedMessages[i]);
                found = true;
            }
        }

        if (!found) {
            System.out.println("No messages found.");
        }
    }

    public static void deleteByHash(Scanner scanner) throws IOException {

        System.out.print("Enter Hash: ");
        String hash = scanner.nextLine();

        for (int i = 0; i < storedCount; i++) {

            if (storedMessages[i].getHash()  .equalsIgnoreCase(hash)) {
                 
                for (int j = i; j < storedCount - 1; j++) {
                    storedMessages[j] = storedMessages[j + 1];
                }

                storedMessages[storedCount - 1] = null;
                storedCount--;

                saveMessagesToJson();

                System.out.println("Message deleted.");
                return;
            }
        }

        System.out.println("Hash not found.");
    }

    public static void messageAdministrationMenu(
            Scanner scanner,
            String sender) throws IOException {

        String choice;

        do {
            System.out.println("\n===== STORED MESSAGES =====");
            System.out.println("a. Display the sender and recipient of all stored message");
            System.out.println("b. Display the longest stored messages");
            System.out.println("c. Search for a Message ID and display the corresponding recipient and message");
            System.out.println("d. Search for all the messages stored for a particular recipient");
            System.out.println("e. Delete a message using the message Hash");
            System.out.println("f. Display a report that lists the full details of all the stored messages");
            System.out.println("x. Exit");
            System.out.print("Select option: ");

            choice = scanner.nextLine().trim().toLowerCase();

            switch (choice) {

                case "a" -> {
                    if (storedCount == 0) {
                        System.out.println("No messages stored.");
                    } else {
                        for (int i = 0; i < storedCount; i++) {
                            System.out.println("Sender: " + storedMessages[i].sender + " | Recipient: " + storedMessages[i].recipient);
                        }
                    }
                }

                case "b" -> displayMessages();

                case "c" -> searchByID(scanner);

                case "d" -> searchByRecipient(scanner);

                case "e" -> deleteByHash(scanner);

                case "f" -> {
                    displayMessages();
                    System.out.println("\nTotal Sent: " + totalMessagesSent);
                            
                }
               
                case "x" -> System.out.println("Exiting Stored Messages Menu.");

                default -> System.out.println("Invalid option.");
            }

            
    if (!choice.equals("x") && (choice.equals("a") || choice.equals("b") || choice.equals("c") || choice.equals("d") || choice.equals("e") || choice.equals("f"))) {
                System.out.println("\n=== MESSAGE SYSTEMS");
                System.out.println("1. Send Messages");
                System.out.println("2. Discard Messages");
                System.out.println("3. Store Message");
                System.out.print("Select option: ");
                
                String actionInput = scanner.nextLine().trim();
                if (!actionInput.isEmpty()) {
                    try {
                        int action = Integer.parseInt(actionInput);
                        switch (action) {
                            case 1 -> System.out.println("Message is successfully sent");
                            case 2 -> System.out.println("Message is successfully discarded");
                            case 3 -> System.out.println("Message is successfully stored");
                            default -> System.out.println("Invalid option.");
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid entry.");
                    }
                }
            }

        } while (!choice.equals("x"));
    }

    public static void main(String[] args) throws IOException {

        try (Scanner scanner = new Scanner(System.in)) {
            Loginn user = new Loginn();
            
            System.out.println("===== REGISTRATION =====");
            
            System.out.print("First Name: ");
            String firstName = scanner.nextLine();
            
            System.out.print("Last Name: ");
            String lastName = scanner.nextLine();
            
            while (!user.checkLastName(lastName)) {
                System.out.print("Last Name: ");
                lastName = scanner.nextLine();
            }
            
            String username;
            
            do {
                System.out.print("Username: ");
                username = scanner.nextLine();
                
                if (!user.checkUserName(username)) {
                    System.out.println("Username must contain '_' and at least 5 letters.");
                }
                
            } while (!user.checkUserName(username));
            
            String password;
            
            do {
                System.out.print("Password: ");
                password = scanner.nextLine();
                
                if (!user.checkPassword(password)) {
                    System.out.println("Password must be 8+ chars, include capital, number and special character.");
                }
                
            } while (!user.checkPassword(password));
            
            String phone;
            
            do {
                System.out.print("Cell Number (+27...): ");
                phone = scanner.nextLine();
                
                if (!user.checkCellPhoneNumber(phone)) {
                    System.out.println("Invalid cellphone.");
                }
                
            } while (!user.checkCellPhoneNumber(phone));
            
            System.out.println("\nRegistration Successful!");
            
            System.out.println("\n===== QUICKCHAT LOGIN =====");
            
            System.out.print("Username: ");
            String loginUser = scanner.nextLine();
            
            System.out.print("Password: ");
            String loginPass = scanner.nextLine();
            
            if (!user.loginUser( loginUser, loginPass, username,password)) {
                    
                System.out.println("Login failed.");
                return;
            }
            
            System.out.println("\nHi "  + firstName + " "  + lastName +  ", Welcome!");
            
            boolean exitApp = false;

            while (!exitApp) {

                System.out.println("\n--- MAIN MENU ---");
                System.out.println("1. Send Messages");
                System.out.println("2. Stored Messages");
                System.out.println("3. Discard Message");
                System.out.println("4. Quit");
                System.out.print("Select option: ");

                String input = scanner.nextLine().trim();
                if (input.isEmpty()) continue;
                
                int choice;
                try {
                    choice = Integer.parseInt(input);
                } catch (NumberFormatException e) {
                    System.out.println("Invalid input. Please enter a valid menu number.");
                    continue;
                }

                switch (choice) {

                    case 1 -> {
                        System.out.print("Recipient: ");
                        String recipient = scanner.nextLine();

                        System.out.println(checkRecipientCell(recipient));

                        System.out.print("Message: ");
                        String text = scanner.nextLine();

                        String validation = checkMessageLength(text);
                        System.out.println(validation);

                        if (!validation.startsWith("Message ready")) {
                            break;
                        }

                        String id = String.valueOf((long) (Math.random() * 9000000000L) + 1000000000L);
                        String hash = createMessageHash(id, storedCount + 1, text);
                        System.out.println(" Message ID: " + id);
                        System.out.println(" Hash: " + hash);
                        
                        System.out.println("\n=== MESSAGE SYSTEMS ===");
                        System.out.println("1. Send Messages");
                        System.out.println("2. Discard Messages");
                        System.out.println("3. Store Message");
                        System.out.print("Select option: ");

                        int action = Integer.parseInt(scanner.nextLine());

                        if (action == 1 || action == 3) {
                            Message msg = new Message( id,hash,username,recipient,text,action == 1 ? "Sent" : "Stored" );
                                 
                            addStoredMessage(msg);

                            if (action == 1) {
                                totalMessagesSent++;
                            }

                            System.out.println("Hash: " + hash);
                        } else if (action == 2) {
                            System.out.println("Message discarded.");
                        }
                    }

                    case 2 -> {
                        messageAdministrationMenu(scanner, username);
                    }

                    case 3 -> {
                        System.out.print("Enter message to discard: ");
                        String discardText = scanner.nextLine();
                        System.out.println("Checking length: " + checkMessageLength(discardText));
                        
                        String id = String.valueOf((long) (Math.random() * 9000000000L) + 1000000000L);
                        String hash = createMessageHash(id, storedCount + 1, discardText);
                        System.out.println("Message ID: " + id);
                        System.out.println("Hash: " + hash);
                        
                        System.out.println("Message has been successfully discarded .");
                    }

                    case 4 -> {
                        System.out.println("Total sent: " + totalMessagesSent);
                        exitApp = true;
                    }

                    default -> System.out.println("Invalid option");
                }
            }
        }
    }
}