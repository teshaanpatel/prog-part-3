package progassignment;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Represents a chat message and holds the message data for QuickChat.
 *
 * Stores messages to a JSON file using the Google Gson library.
 * Gson reference: Google. 2024. Gson user guide. [Online].
 * Available at: https://github.com/google/gson/blob/main/UserGuide.md
 *
 * @author Teshaan
 */
public class Message {

    private String messageID;
    private int    messageNumber;
    private String sender;
    private String recipient;
    private String messageText;
    private String messageHash;
    private String flag;          // "Sent", "Stored" or "Disregarded"

    private static int totalMessagesSent = 0;

    // Arrays that hold the different categories of message during a session.
    private static final List<Message> sentMessages        = new ArrayList<>();
    private static final List<Message> disregardedMessages = new ArrayList<>();
    private static final List<Message> storedMessages      = new ArrayList<>();
    private static final List<String>  messageHashes       = new ArrayList<>();
    private static final List<String>  messageIDs          = new ArrayList<>();

    private static final String JSON_FILE = "messages.json";

    public Message(int messageNumber, String recipient, String messageText) {
        this.messageID     = generateMessageID();
        this.messageNumber = messageNumber;
        this.recipient     = recipient;
        this.messageText   = messageText;
        this.messageHash   = createMessageHash();
    }

    // Used when we also want to record who sent the message.
    public Message(int messageNumber, String sender, String recipient, String messageText) {
        this(messageNumber, recipient, messageText);
        this.sender = sender;
    }

    // Empty constructor required by Gson when reading from JSON.
    public Message() {}

    public String getMessageID()    { return messageID;     }
    public int    getMessageNumber(){ return messageNumber; }
    public String getSender()       { return sender;        }
    public String getRecipient()    { return recipient;     }
    public String getMessageText()  { return messageText;   }
    public String getMessageHash()  { return messageHash;   }
    public String getFlag()         { return flag;          }

    public void setSender(String sender) { this.sender = sender; }

    // Builds a random ten-digit message ID.
    private static String generateMessageID() {
        Random rng = new Random();
        long id = (long)(rng.nextDouble() * 9_000_000_000L) + 1_000_000_000L;
        return String.valueOf(id);
    }

    // Message ID must be ten characters or fewer.
    public boolean checkMessageID() {
        return messageID != null && messageID.length() <= 10;
    }

    // Recipient must start with an international code and be no more than 13 characters.
    public String checkRecipientCell() {
        if (recipient != null
                && recipient.startsWith("+")
                && recipient.length() <= 13
                && recipient.length() >= 10
                && recipient.substring(1).matches("\\d+")) {
            return "Cell phone number successfully captured.";
        }
        return "Cell phone number is incorrectly formatted or does not contain "
             + "an international code. Please correct the number and try again.";
    }

    // Hash is the first two ID digits, the message number, then the first and last word in caps.
    public String createMessageHash() {
        String firstTwo  = messageID.substring(0, 2);
        String[] words   = messageText.trim().split("\\s+");
        String firstWord = words[0].replaceAll("[^a-zA-Z0-9]", "");
        String lastWord  = words[words.length - 1].replaceAll("[^a-zA-Z0-9]", "");
        return (firstTwo + ":" + messageNumber + ":" + firstWord + lastWord).toUpperCase();
    }

    // A message may not be longer than 250 characters.
    public static String checkMessageLength(String text) {
        if (text.length() <= 250) {
            return "Message ready to send.";
        }
        int excess = text.length() - 250;
        return "Message exceeds 250 characters by " + excess + "; please reduce the size.";
    }

    // Sends, disregards or stores the message and files it into the right array.
    public String sentMessage(int choice) {
        switch (choice) {
            case 1:
                this.flag = "Sent";
                totalMessagesSent++;
                sentMessages.add(this);
                messageHashes.add(this.messageHash);
                messageIDs.add(this.messageID);
                return "Message successfully sent.";
            case 2:
                this.flag = "Disregarded";
                disregardedMessages.add(this);
                return "Press 0 to delete the message.";
            case 3:
                this.flag = "Stored";
                storedMessages.add(this);
                messageHashes.add(this.messageHash);
                messageIDs.add(this.messageID);
                storeMessage();
                return "Message successfully stored.";
            default:
                return "Invalid option.";
        }
    }

    // Lists every message sent in the current session.
    public static String printMessages() {
        if (sentMessages.isEmpty()) {
            return "No messages have been sent.";
        }
        StringBuilder sb = new StringBuilder();
        for (Message m : sentMessages) {
            sb.append("-----------------------------\n");
            sb.append("Message ID   : ").append(m.getMessageID()).append("\n");
            sb.append("Message Hash : ").append(m.getMessageHash()).append("\n");
            sb.append("Recipient    : ").append(m.getRecipient()).append("\n");
            sb.append("Message      : ").append(m.getMessageText()).append("\n");
        }
        sb.append("-----------------------------");
        return sb.toString();
    }

    public static int returnTotalMessages() {
        return totalMessagesSent;
    }

    // Writes this message to messages.json, keeping anything already stored.
    public void storeMessage() {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        List<Message> existing = new ArrayList<>();

        File file = new File(JSON_FILE);
        if (file.exists()) {
            try (Reader reader = new FileReader(file)) {
                Type listType = new TypeToken<List<Message>>() {}.getType();
                List<Message> loaded = gson.fromJson(reader, listType);
                if (loaded != null) {
                    existing.addAll(loaded);
                }
            } catch (IOException e) {
                System.err.println("Warning: could not read existing messages file.");
            }
        }

        existing.add(this);

        try (Writer writer = new FileWriter(file)) {
            gson.toJson(existing, writer);
        } catch (IOException e) {
            System.err.println("Error: could not write messages to file.");
        }
    }

    // ---- Array access and reporting features ----

    public static List<Message> getSentMessages()        { return sentMessages;        }
    public static List<Message> getDisregardedMessages() { return disregardedMessages; }
    public static List<Message> getStoredMessages()      { return storedMessages;      }
    public static List<String>  getMessageHashes()       { return messageHashes;       }
    public static List<String>  getMessageIDs()          { return messageIDs;          }

    // Every message currently held, regardless of category.
    public static List<Message> getAllMessages() {
        List<Message> all = new ArrayList<>();
        all.addAll(sentMessages);
        all.addAll(storedMessages);
        all.addAll(disregardedMessages);
        return all;
    }

    // Empties all arrays and the counter (used to reset state in the unit tests).
    public static void resetAllData() {
        sentMessages.clear();
        disregardedMessages.clear();
        storedMessages.clear();
        messageHashes.clear();
        messageIDs.clear();
        totalMessagesSent = 0;
    }

    // Shows the sender and recipient of all sent and stored messages.
    public static String displaySendersAndRecipients() {
        StringBuilder sb = new StringBuilder();
        List<Message> combined = new ArrayList<>();
        combined.addAll(sentMessages);
        combined.addAll(storedMessages);

        if (combined.isEmpty()) {
            return "There are no sent or stored messages to display.";
        }
        for (Message m : combined) {
            String from = (m.getSender() == null || m.getSender().isEmpty())
                          ? "Unknown" : m.getSender();
            sb.append("Sender: ").append(from)
              .append("  |  Recipient: ").append(m.getRecipient()).append("\n");
        }
        return sb.toString().trim();
    }

    // Finds the longest message text held in the system.
    public static String displayLongestMessage() {
        String longest = "";
        for (Message m : getAllMessages()) {
            if (m.getMessageText() != null
                    && m.getMessageText().length() > longest.length()) {
                longest = m.getMessageText();
            }
        }
        return longest.isEmpty() ? "No messages available." : longest;
    }

    // Returns the message text for a given message ID.
    public static String searchByMessageID(String id) {
        for (Message m : getAllMessages()) {
            if (m.getMessageID().equals(id)) {
                return m.getMessageText();
            }
        }
        return "Message ID not found.";
    }

    // Returns the recipient and message for a given message ID.
    public static String displayByMessageID(String id) {
        for (Message m : getAllMessages()) {
            if (m.getMessageID().equals(id)) {
                return "Recipient: " + m.getRecipient()
                     + "\nMessage  : " + m.getMessageText();
            }
        }
        return "Message ID not found.";
    }

    // Returns every message sent to a particular recipient.
    public static List<String> searchByRecipient(String cell) {
        List<String> results = new ArrayList<>();
        for (Message m : getAllMessages()) {
            if (m.getRecipient() != null && m.getRecipient().equals(cell)) {
                results.add(m.getMessageText());
            }
        }
        return results;
    }

    // Deletes a message using its hash and reports what was removed.
    public static String deleteByHash(String hash) {
        List<List<Message>> arrays = new ArrayList<>();
        arrays.add(sentMessages);
        arrays.add(storedMessages);
        arrays.add(disregardedMessages);

        for (List<Message> array : arrays) {
            for (int i = 0; i < array.size(); i++) {
                Message m = array.get(i);
                if (m.getMessageHash().equals(hash)) {
                    String text = m.getMessageText();
                    array.remove(i);
                    messageHashes.remove(m.getMessageHash());
                    messageIDs.remove(m.getMessageID());
                    return "Message: \"" + text + "\" successfully deleted.";
                }
            }
        }
        return "Message with hash " + hash + " was not found.";
    }

    // Builds a report of all sent messages.
    public static String displayReport() {
        if (sentMessages.isEmpty()) {
            return "No messages have been sent.";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("=========== MESSAGE REPORT ===========\n");
        int count = 1;
        for (Message m : sentMessages) {
            sb.append("Message ").append(count++).append("\n");
            sb.append("  Message Hash : ").append(m.getMessageHash()).append("\n");
            sb.append("  Recipient    : ").append(m.getRecipient()).append("\n");
            sb.append("  Message      : ").append(m.getMessageText()).append("\n");
            sb.append("--------------------------------------\n");
        }
        sb.append("Total messages sent: ").append(sentMessages.size());
        return sb.toString();
    }

    // Overwrites messages.json with the given list of messages.
    public static void saveToJSON(List<Message> messages) {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        try (Writer writer = new FileWriter(JSON_FILE)) {
            gson.toJson(messages, writer);
        } catch (IOException e) {
            System.err.println("Error: could not write messages to file.");
        }
    }

    // Reads messages.json back into a list of messages.
    public static List<Message> readMessagesFromJSON() {
        Gson gson = new Gson();
        File file = new File(JSON_FILE);
        if (!file.exists()) {
            return new ArrayList<>();
        }
        try (Reader reader = new FileReader(file)) {
            Type listType = new TypeToken<List<Message>>() {}.getType();
            List<Message> loaded = gson.fromJson(reader, listType);
            return (loaded == null) ? new ArrayList<>() : loaded;
        } catch (IOException e) {
            System.err.println("Error: could not read messages from file.");
            return new ArrayList<>();
        }
    }

    // Reads the stored messages from JSON and returns them for display.
    public static String loadAndDisplayStoredJSON() {
        List<Message> fromFile = readMessagesFromJSON();
        if (fromFile.isEmpty()) {
            return "No stored messages were found in the JSON file.";
        }
        storedMessages.clear();
        storedMessages.addAll(fromFile);

        StringBuilder sb = new StringBuilder();
        sb.append("======= STORED MESSAGES (from JSON) =======\n");
        for (Message m : fromFile) {
            sb.append("Message ID   : ").append(m.getMessageID()).append("\n");
            sb.append("Message Hash : ").append(m.getMessageHash()).append("\n");
            sb.append("Recipient    : ").append(m.getRecipient()).append("\n");
            sb.append("Message      : ").append(m.getMessageText()).append("\n");
            sb.append("-------------------------------------------\n");
        }
        return sb.toString().trim();
    }

    @Override
    public String toString() {
        return "Message ID   : " + messageID   + "\n"
             + "Message Hash : " + messageHash + "\n"
             + "Recipient    : " + recipient   + "\n"
             + "Message      : " + messageText;
    }
}
