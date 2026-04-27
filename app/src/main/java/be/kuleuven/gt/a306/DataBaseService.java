package be.kuleuven.gt.a306;

import com.google.firebase.crashlytics.buildtools.reloc.org.apache.http.HttpRequest;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import org.json.JSONArray;
import org.json.JSONObject;
public class DataBaseService {
    private static final String BASE_URL = "https://studev.groept.be/api/a25pt306/";
    // --- GET Methods ---

    /**
     * Checks whether a username exists in the database.
     * @param username the username to look up
     * @return true if the username exists, false otherwise
     */
    public boolean verifyUsername(String username) {
        try {
            URL url = new URL(BASE_URL + "/verifyUserName/" + username);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Accept", "application/json");
            connection.connect();

            // Read the response body from the InputStream
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(connection.getInputStream())
            );
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            reader.close();
            JSONArray jsonArray = new JSONArray(sb.toString());
            return jsonArray.length() > 0;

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
            URL url = new URL(BASE_URL + "/verifyPassword/" + username);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Accept", "application/json");
            connection.connect();

            // Read the response body from the InputStream
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(connection.getInputStream())
            );
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            reader.close();

            JSONArray jsonArray = new JSONArray(sb.toString());
            return jsonArray.length() > 0;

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
