package be.kuleuven.gt.a306;

import android.content.Context;
import android.util.Log;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class DataBaseService {
    private static final String BASE_URL = "https://studev.groept.be/api/a25pt306/";
    private final RequestQueue requestQueue;

    public DataBaseService(Context context) {
        this.requestQueue = Volley.newRequestQueue(context);
    }

    public void verifyUsername(String username, VolleyCallback callback) {
        String url = BASE_URL + "verifyUserName/" + username;

        StringRequest request = new StringRequest(
                Request.Method.GET,
                url,
                response -> {
                    try {
                        JSONArray jsonArray = new JSONArray(response);
                        callback.onSuccess(jsonArray.length() > 0);
                    } catch (Exception e) {
                        callback.onFailure(e.toString());
                    }
                },
                error -> callback.onFailure(error.toString())
        );

        requestQueue.add(request);
    }

    public void verifyPassword(String username, String password, VolleyCallback callback) {
        String url = BASE_URL + "verifyPassword/" + username + "/" + password;

        StringRequest request = new StringRequest(
                Request.Method.GET,
                url,
                response -> {
                    try {
                        JSONArray jsonArray = new JSONArray(response);
                        callback.onSuccess(jsonArray.length() > 0);
                    } catch (Exception e) {
                        callback.onFailure(e.toString());
                    }
                },
                error -> callback.onFailure(error.toString())
        );

        requestQueue.add(request);
    }

    public void fetchPlayerStats(String username, PlayerStatsCallback callback) {
        String url = BASE_URL + "getPlayerStats/" + username;

        StringRequest request = new StringRequest(
                Request.Method.GET,
                url,
                response -> {
                    try {
                        JSONArray jsonArray = new JSONArray(response);
                        if (jsonArray.length() == 0) {
                            callback.onFailure("No stats found for user " + username);
                            return;
                        }
                        JSONObject row = jsonArray.getJSONObject(0);
                        int xp = row.getInt("points");
                        int gold = row.getInt("gold");
                        callback.onSuccess(xp, gold);
                    } catch (Exception e) {
                        callback.onFailure(e.toString());
                    }
                },
                error -> callback.onFailure(error.toString())
        );

        requestQueue.add(request);
    }

    public void updatePlayerStats(String username, int xp, int gold, VolleyCallback callback) {
        String url = BASE_URL + "updatePlayerStats/" + username + "/" + xp + "/" + gold;

        StringRequest request = new StringRequest(
                Request.Method.GET,
                url,
                response -> callback.onSuccess(true),
                error -> callback.onFailure(error.toString())
        );

        requestQueue.add(request);
    }

    public void postNewUser(String username, String password, int points, int gold, int village, VolleyCallback callback) {
        String url = BASE_URL + "registerNewUser/" + username + "/" + password + "/" + points + "/" + gold + "/" + village;

        StringRequest stringRequest = new StringRequest(
                Request.Method.GET,
                url,
                response -> {
                    // Log.d("Volley", "User registered successfully: " + response);
                    Log.d("Volley_RAW", "Raw response: " + response);
                    callback.onSuccess(true);},
                error -> {
                    //Log.e("Volley", "Error registering user: " + error.toString());
                    Log.e("Volley_ERROR", "Error: " + error.toString());
                    if (error.networkResponse != null) {
                        Log.e("Volley_ERROR", "Status code: " + error.networkResponse.statusCode);
                        Log.e("Volley_ERROR", "Response body: " + new String(error.networkResponse.data));
                    }
                    callback.onFailure(error.toString()); }
        ) {
//            @Override
//            public byte[] getBody() {
//                String body = "{\"username\": \"" + username + "\", " +
//                        "\"password\": \"" + password + "\", " +
//                        "\"points\": " + points + ", " +
//                        "\"gold\": " + gold + ", " +
//                        "\"village\": " + village + "}";
//                Log.d("Volley_BODY", "Sending body: " + body);  // Log what we're sending
//                return body.getBytes();
//            }

//            @Override
//            public String getBodyContentType() {
//                return "application/json";
//            }
        };

        requestQueue.add(stringRequest);
    }

    // Callback interface for GET requests
    public interface VolleyCallback {
        void onSuccess(boolean result);
        void onFailure(String error);
    }

    // Callback interface for fetching player stats (XP + gold)
    public interface PlayerStatsCallback {
        void onSuccess(int xp, int gold);
        void onFailure(String error);
    }

    public JSONArray getInventory(String username) {
        try {
            URL url = new URL(BASE_URL + "getInventory/" + username);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Accept", "application/json");
            connection.connect();
            BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) sb.append(line);
            reader.close();
            return new JSONArray(sb.toString());
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public JSONArray getPostBox(String username) {
        try {
            URL url = new URL(BASE_URL + "getPostBox/" + username);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Accept", "application/json");
            connection.connect();
            BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) sb.append(line);
            reader.close();
            return new JSONArray(sb.toString());
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public JSONArray getFriends(String username) {
        try {
            URL url = new URL(BASE_URL + "getFriends/" + username);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Accept", "application/json");
            connection.connect();
            BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) sb.append(line);
            reader.close();
            return new JSONArray(sb.toString());
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public void sendItem(String sender, String receiver, String item, int qty) {
        try {
            URL url = new URL(BASE_URL + "sendItem/" + sender + "/" + receiver + "/" + item + "/" + qty);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Accept", "application/json");
            connection.connect();
            connection.getResponseCode();
            connection.disconnect();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void addFishToInventory(String username, int quantity) {
        try {
            URL url = new URL(BASE_URL + "addFishToInventory/" + username + "/" + quantity);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Accept", "application/json");
            connection.connect();
            connection.getResponseCode();
            connection.disconnect();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public void collectItem(int itemId) {
        try {
            // First decrease quantity
            URL url = new URL(BASE_URL + "collectItem/" + itemId);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.connect();
            connection.getResponseCode();
            connection.disconnect();

            // Then clean up empty rows
            URL url2 = new URL(BASE_URL + "cleanPostBox");
            HttpURLConnection connection2 = (HttpURLConnection) url2.openConnection();
            connection2.setRequestMethod("GET");
            connection2.connect();
            connection2.getResponseCode();
            connection2.disconnect();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    }


}