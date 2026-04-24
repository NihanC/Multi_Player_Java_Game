package be.kuleuven.gt.a306;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class DataBaseService {
    private static final String BASE_URL = "https://www.random.com/api";

    // --- GET Methods ---

    /**
     * Checks whether a username exists in the database.
     * @param username the username to look up
     * @return true if the username exists, false otherwise
     */
    public boolean verifyUsername(String username) {
        try {
            URL url = new URL(BASE_URL + "/users/verify?username=" + username);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.connect();

            int responseCode = connection.getResponseCode();
            connection.disconnect();

            return responseCode == HttpURLConnection.HTTP_OK;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Checks whether the given password matches the stored password for a username.
     * @param username the username to look up
     * @param password the 4-digit integer password to verify
     * @return true if the password matches, false otherwise
     */
    public boolean verifyPassword(String username, int password) {
        try {
            URL url = new URL(BASE_URL + "/users/verify?username=" + username + "&password=" + password);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.connect();

            int responseCode = connection.getResponseCode();
            connection.disconnect();

            return responseCode == HttpURLConnection.HTTP_OK;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // --- POST Methods ---

    /**
     * Saves a new user's credentials to the database.
     * @param username the new user's username
     * @param password the new user's 4-digit integer password
     */
    public void postNewUser(String username, int password) {
        try {
            URL url = new URL(BASE_URL + "/users/register");
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setDoOutput(true);

            String body = "{\"username\": \"" + username + "\", \"password\": " + password + "}";

            OutputStream os = connection.getOutputStream();
            os.write(body.getBytes());
            os.flush();
            os.close();

            connection.getResponseCode();
            connection.disconnect();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
