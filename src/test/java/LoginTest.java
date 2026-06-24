import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import progassignment.Login;

/**
 * Unit tests for the Login class (Part 1).
 *
 * @author Teshaan
 */
public class LoginTest {

    Login login = new Login();

    @Test
    public void testUsernameCorrect() {
        assertEquals(true, login.checkUserName("kyl_1"));
    }

    @Test
    public void testUsernameIncorrect() {
        assertEquals(false, login.checkUserName("kyle!!!!!!!"));
    }

    @Test
    public void testPasswordCorrect() {
        String result = login.checkPasswordComplexity("Ch&&sec@ke99!")
                ? "Password successfully captured."
                : "";
        assertEquals("Password successfully captured.", result);
    }

    @Test
    public void testPasswordIncorrect() {
        String result = !login.checkPasswordComplexity("password")
                ? "Password is not correctly formatted; please ensure that the password contains at least eight characters, a capital letter, a number, and a special character."
                : "";
        assertEquals("Password is not correctly formatted; please ensure that the password contains at least eight characters, a capital letter, a number, and a special character.", result);
    }

    @Test
    public void testCellCorrect() {
        String result = login.checkCellPhoneNumber("+27838968976")
                ? "Cell number successfully captured."
                : "";
        assertEquals("Cell number successfully captured.", result);
    }

    @Test
    public void testCellIncorrect() {
        String result = !login.checkCellPhoneNumber("08966553")
                ? "Cell number is incorrectly formatted or does not contain an international code; please correct the number and try again."
                : "";
        assertEquals("Cell number is incorrectly formatted or does not contain an international code; please correct the number and try again.", result);
    }

    @Test
    public void testLoginSuccess() {
        login.registerUser("kyl_1", "Ch&&sec@ke99!", "+27838968976");
        assertTrue(login.loginUser("kyl_1", "Ch&&sec@ke99!"));
    }

    @Test
    public void testLoginFail() {
        login.registerUser("kyl_1", "Ch&&sec@ke99!", "+27838968976");
        assertFalse(login.loginUser("wrong", "wrong"));
    }

    @Test
    public void testLoginMessage() {
        login.registerUser("kyl_1", "Ch&&sec@ke99!", "+27838968976");
        String message = login.returnLoginStatus(true);
        assertEquals("Welcome Kyle ,Smith it is great to see you.", message);
    }
}
