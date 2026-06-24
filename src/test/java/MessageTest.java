import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import progassignment.Message;

/**
 * Unit tests for the Message class (Part 2).
 *
 * Test data:
 *   Message 1: +27718693002, "Hi Mike, can you join us for dinner tonight?" (Send)
 *   Message 2: 08575975889,  "Hi Keegan, did you receive the payment?"      (Discard)
 *
 * @author Teshaan
 */
public class MessageTest {

    private Message message1;
    private Message message2;

    @BeforeEach
    public void setUp() {
        message1 = new Message(0, "+27718693002",
                               "Hi Mike, can you join us for dinner tonight?");
        message2 = new Message(1, "08575975889",
                               "Hi Keegan, did you receive the payment?");
    }

    @Test
    public void testMessageLengthSuccess() {
        String result = Message.checkMessageLength(
                "Hi Mike, can you join us for dinner tonight?");
        assertEquals("Message ready to send.", result);
    }

    @Test
    public void testMessageLengthFailure() {
        String longMessage = "A".repeat(260);
        String result = Message.checkMessageLength(longMessage);
        assertEquals("Message exceeds 250 characters by 10; please reduce the size.", result);
    }

    @Test
    public void testRecipientCellSuccess() {
        assertEquals("Cell phone number successfully captured.",
                     message1.checkRecipientCell());
    }

    @Test
    public void testRecipientCellFailure() {
        assertEquals("Cell phone number is incorrectly formatted or does not contain "
                   + "an international code. Please correct the number and try again.",
                     message2.checkRecipientCell());
    }

    @Test
    public void testMessageHashMessage1() {
        String hash = message1.getMessageHash();
        String[] parts = hash.split(":");
        assertEquals(3, parts.length, "Hash must have 3 colon-separated parts");
        assertEquals("0", parts[1]);
        assertEquals("HITONIGHT", parts[2]);
    }

    @Test
    public void testMessageHashesInLoop() {
        String[][] testData = {
            { "Hi Mike, can you join us for dinner tonight?", "0", "HITONIGHT"  },
            { "Hi Keegan, did you receive the payment?",      "1", "HIPAYMENT"  },
            { "Hello world",                                  "2", "HELLOWORLD" },
        };

        for (int i = 0; i < testData.length; i++) {
            Message m = new Message(i, "+27718693002", testData[i][0]);
            String[] parts = m.getMessageHash().split(":");
            assertEquals(3, parts.length, "Hash must have 3 parts for: " + testData[i][0]);
            assertEquals(testData[i][1], parts[1], "Message number mismatch");
            assertEquals(testData[i][2], parts[2], "Word part mismatch");
        }
    }

    @Test
    public void testMessageIDGenerated() {
        String id = message1.getMessageID();
        assertNotNull(id, "Message ID should not be null");
        assertFalse(id.isEmpty(), "Message ID should not be empty");
    }

    @Test
    public void testMessageIDLength() {
        assertTrue(message1.checkMessageID(), "Message ID must be 10 characters or fewer");
        assertTrue(message2.checkMessageID(), "Message ID must be 10 characters or fewer");
    }

    @Test
    public void testSentMessageSend() {
        assertEquals("Message successfully sent.", message1.sentMessage(1));
    }

    @Test
    public void testSentMessageDisregard() {
        assertEquals("Press 0 to delete the message.", message2.sentMessage(2));
    }

    @Test
    public void testSentMessageStore() {
        Message storeMsg = new Message(3, "+27718693002", "Store this message test.");
        assertEquals("Message successfully stored.", storeMsg.sentMessage(3));
    }

    @Test
    public void testReturnTotalMessagesSent() {
        Message m1 = new Message(10, "+27718693002", "Test message one.");
        Message m2 = new Message(11, "+27718693002", "Test message two.");

        int before = Message.returnTotalMessages();
        m1.sentMessage(1);
        m2.sentMessage(1);
        int after = Message.returnTotalMessages();

        assertEquals(before + 2, after, "Total sent should increase by 2 after two sends");
    }
}
