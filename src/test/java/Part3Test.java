import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import progassignment.Message;

import java.util.ArrayList;
import java.util.List;

/**
 * Unit tests for Part 3 (store data and display report).
 *
 * Test data:
 *   Message 1: +27834557896, "Did you get the cake?"                                  (Sent)
 *   Message 2: +27838884567, "Where are you? You are late! I have asked you to be on time." (Stored)
 *   Message 3: +27834484567, "Yohoooo, I am at your gate."                            (Disregard)
 *   Message 4: 0838884567,   "It is dinner time !"                                    (Sent)
 *   Message 5: +27838884567, "Ok, I am leaving without you."                          (Stored)
 *
 * @author Teshaan
 */
public class Part3Test {

    private static final String M1 = "Did you get the cake?";
    private static final String M2 = "Where are you? You are late! I have asked you to be on time.";
    private static final String M3 = "Yohoooo, I am at your gate.";
    private static final String M4 = "It is dinner time !";
    private static final String M5 = "Ok, I am leaving without you.";

    @BeforeEach
    public void setUp() {
        Message.resetAllData();
    }

    // Builds and processes all five test messages with their flags.
    private Message[] populateAllFive() {
        Message m1 = new Message(1, "+27834557896", M1);
        Message m2 = new Message(2, "+27838884567", M2);
        Message m3 = new Message(3, "+27834484567", M3);
        Message m4 = new Message(4, "0838884567",   M4);
        Message m5 = new Message(5, "+27838884567", M5);

        m1.sentMessage(1); // Sent
        m2.sentMessage(3); // Stored
        m3.sentMessage(2); // Disregarded
        m4.sentMessage(1); // Sent
        m5.sentMessage(3); // Stored

        return new Message[] { m1, m2, m3, m4, m5 };
    }

    @Test
    public void testSentMessagesArrayPopulated() {
        new Message(1, "+27834557896", M1).sentMessage(1);
        new Message(2, "+27838884567", M2).sentMessage(3);
        new Message(3, "+27834484567", M3).sentMessage(2);
        new Message(4, "0838884567",   M4).sentMessage(1);

        List<Message> sent = Message.getSentMessages();
        assertEquals(2, sent.size(), "Only two messages were flagged as Sent");
        assertEquals(M1, sent.get(0).getMessageText());
        assertEquals(M4, sent.get(1).getMessageText());
    }

    @Test
    public void testDisplayLongestMessage() {
        new Message(1, "+27834557896", M1).sentMessage(1);
        new Message(2, "+27838884567", M2).sentMessage(3);
        new Message(3, "+27834484567", M3).sentMessage(2);
        new Message(4, "0838884567",   M4).sentMessage(1);

        assertEquals(M2, Message.displayLongestMessage());
    }

    @Test
    public void testSearchByMessageID() {
        Message m4 = new Message(4, "0838884567", M4);
        m4.sentMessage(1);
        assertEquals(M4, Message.searchByMessageID(m4.getMessageID()));
    }

    @Test
    public void testSearchByMessageIDNotFound() {
        populateAllFive();
        assertEquals("Message ID not found.", Message.searchByMessageID("0000000000"));
    }

    @Test
    public void testSearchByRecipient() {
        populateAllFive();

        List<String> results = Message.searchByRecipient("+27838884567");
        assertEquals(2, results.size());
        assertTrue(results.contains(M2), "Should contain message 2");
        assertTrue(results.contains(M5), "Should contain message 5");
    }

    @Test
    public void testDeleteByHash() {
        Message m2 = new Message(2, "+27838884567", M2);
        m2.sentMessage(3);

        String expected = "Message: \"" + M2 + "\" successfully deleted.";
        assertEquals(expected, Message.deleteByHash(m2.getMessageHash()));
        assertEquals(0, Message.getStoredMessages().size());
    }

    @Test
    public void testDisplayReport() {
        populateAllFive();

        String report = Message.displayReport();
        assertTrue(report.contains(M1), "Report should contain message 1");
        assertTrue(report.contains(M4), "Report should contain message 4");
        assertTrue(report.contains("Total messages sent: 2"));
    }

    @Test
    public void testHashAndIdArraysPopulated() {
        populateAllFive();
        assertEquals(4, Message.getMessageHashes().size());
        assertEquals(4, Message.getMessageIDs().size());
    }

    @Test
    public void testReadMessagesFromJSON() {
        List<Message> toStore = new ArrayList<>();
        toStore.add(new Message(2, "+27838884567", M2));
        Message.saveToJSON(toStore);

        List<Message> loaded = Message.readMessagesFromJSON();
        assertEquals(1, loaded.size());
        assertEquals(M2, loaded.get(0).getMessageText());
        assertEquals("+27838884567", loaded.get(0).getRecipient());
    }
}
