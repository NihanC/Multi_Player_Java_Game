package be.kuleuven.gt.a306;

import android.content.Context;
import android.util.Log;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;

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

    public void postNewUser(String username, String password, int point, int gold, int village_id) {
        String url = BASE_URL + "registerNewUser/" + username + "/" + password + "/" + point + "/" + gold + "/" + village_id;

        StringRequest stringRequest = new StringRequest(
                Request.Method.POST,
                url,
                response -> Log.d("Volley", "User registered successfully: " + response),
                error -> Log.e("Volley", "Error registering user: " + error.toString())
        ) {
            @Override
            public byte[] getBody() {
                String body = "{\"username\": \"" + username + "\", " +
                        "\"password\": \"" + password + "\", " +
                        "\"points\": " + point + ", " +
                        "\"gold\": " + gold + ", " +
                        "\"village\": " + village_id + "}";
                return body.getBytes();
            }

            @Override
            public String getBodyContentType() {
                return "application/json";
            }
        };

        requestQueue.add(stringRequest);
    }

    // Callback interface for GET requests
    public interface VolleyCallback {
        void onSuccess(boolean result);
        void onFailure(String error);
    }
}