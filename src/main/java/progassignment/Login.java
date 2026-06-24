package progassignment;

/**
 * Handles user registration and login for QuickChat.
 *
 * @author Teshaan
 */
public class Login {

    private String username;
    private String password;
    private String cellPhone;
    private String firstName = "Kyle";
    private String lastName = "Smith";

    // Username must contain an underscore and be five characters or fewer.
    public boolean checkUserName(String username) {
        return username.contains("_") && username.length() <= 5;
    }

    // Password must be 8+ chars with a capital letter, a number and a special character.
    public boolean checkPasswordComplexity(String password) {
        return password.length() >= 8
                && password.matches(".*[A-Z].*")
                && password.matches(".*[0-9].*")
                && password.matches(".*[^a-zA-Z0-9].*");
    }

    /**
     * Checks a South African cell number in international format (+27 then 9 digits).
     *
     * Regular expression adapted from:
     * Oracle. 2024. Class Pattern (Java SE 21 API). [Online].
     * Available at: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/regex/Pattern.html
     */
    public boolean checkCellPhoneNumber(String number) {
        return number.matches("^\\+27\\d{9}$");
    }

    public String registerUser(String username, String password, String cellPhone) {

        if (!checkUserName(username)) {
            return "Username is not correctly formatted; please ensure that your username contains an underscore and is no more than five characters in length.";
        }

        if (!checkPasswordComplexity(password)) {
            return "Password is not correctly formatted; please ensure that the password contains at least eight characters, a capital letter, a number, and a special character.";
        }

        if (!checkCellPhoneNumber(cellPhone)) {
            return "Cell number is incorrectly formatted or does not contain an international code; please correct the number and try again.";
        }

        this.username = username;
        this.password = password;
        this.cellPhone = cellPhone;

        return "Registration successful.";
    }

    public boolean loginUser(String username, String password) {
        return this.username != null
                && this.username.equals(username)
                && this.password.equals(password);
    }

    public String returnLoginStatus(boolean success) {
        if (success) {
            return "Welcome " + firstName + " ," + lastName + " it is great to see you.";
        } else {
            return "Username or password incorrect, please try again.";
        }
    }
}
