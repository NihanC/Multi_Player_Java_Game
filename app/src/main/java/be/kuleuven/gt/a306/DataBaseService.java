package be.kuleuven.gt.a306;

import android.content.Context;
import android.net.Uri;
import android.os.Build;
import android.util.Log;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import be.kuleuven.gt.a306.Enums.Items;
import be.kuleuven.gt.a306.helperclass.InventorySlot;
import be.kuleuven.gt.a306.helperclass.PlayerInventory;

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
    public interface AvatarCallback {
        void onSuccess(String avatarName);
        void onFailure(String error);
    }
    public void fetchAvatar(int playerId, AvatarCallback callback) {
        String url = BASE_URL + "fetchAvatar/" + playerId;
        StringRequest request = new StringRequest(
                Request.Method.GET,
                url,
                response -> {
                    try {
                        JSONArray jsonArray = new JSONArray(response);
                        if (jsonArray.length() == 0) {
                            callback.onFailure("No avatar found");
                            return;
                        }
                        JSONObject row = jsonArray.getJSONObject(0);
                        String avatarName = row.getString("avatar"); // adjust key if different
                        callback.onSuccess(avatarName);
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
                        callback.onSuccess(xp);
                    } catch (Exception e) {
                        callback.onFailure(e.toString());
                    }
                },
                error -> callback.onFailure(error.toString())
        );

        requestQueue.add(request);
    }

    public void updatePlayerStats(String username, int xp, VolleyCallback callback) {
        String url = BASE_URL + "updatePlayerStats/" + xp  + "/" + username;

        StringRequest request = new StringRequest(
                Request.Method.GET,
                url,
                response -> callback.onSuccess(true),
                error -> callback.onFailure(error.toString())
        );

        requestQueue.add(request);
    }

    public void postNewUser(String username, String password, int points, int village, int wood, int berry, int fish, String avatarName, VolleyCallback callback) {
        String url = BASE_URL + "registerNewUser/" + username + "/" + password + "/" + points  + "/" + village+"/"+ wood+"/"+berry+"/"+fish+"/"+avatarName;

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
        );
        requestQueue.add(stringRequest);
    }

    // Fetch all items for a player and rebuild inventory
    public void getPlayerItems(int playerId, PlayerItemsCallback callback) {
        String url = BASE_URL + "getPlayerItems/" + playerId;

        StringRequest request = new StringRequest(
                Request.Method.GET, url,
                response -> {
                    try {
                        JSONArray array = new JSONArray(response);
                        PlayerInventory inventory = new PlayerInventory();

                        for (int i = 0; i < array.length(); i++) {
                            JSONObject obj      = array.getJSONObject(i);
                            // Skip rows where slot_index is NULL
                            if (obj.isNull("slot_index")) continue;
                            String itemName     = obj.getString("item_name");
                            int quantity        = obj.getInt("quantity");
                            int onPlayer        = obj.getInt("on_player");
                            if (obj.isNull("slot_index") || obj.getInt("slot_index") < 0) continue;
                            int slotIndex = obj.getInt("slot_index");

                            // Match item_name string to Items enum
                            Items item = null;
                            for (Items it : Items.values()) {
                                if (it.getName().equalsIgnoreCase(itemName)) {
                                    item = it;
                                    break;
                                }
                            }
                            if (item == null) continue;

                            InventorySlot slot = new InventorySlot(item, quantity);
                            if (slotIndex >= 0 && slotIndex < inventory.getBackpack().length) {
                                inventory.getBackpack()[slotIndex] = slot;
                            }
                        }
                        callback.onSuccess(inventory);
                    } catch (Exception e) {
                        callback.onFailure(e.toString());
                    }
                },
                error -> callback.onFailure(error.toString())
        );
        requestQueue.add(request);
    }

    // Update or insert a specific slot
    public void updatePlayerSlot( int playerId, String itemName, int quantity, int onPlayer, int slotIndex) {
        String url = BASE_URL + "updatePlayerSlot/" + playerId + "/" + itemName+"/"+ quantity
                + "/" + onPlayer + "/" + slotIndex +"/"+ itemName+"/"+quantity;

        Log.d("Volley_SLOT", "Calling URL: " + url);

        StringRequest request = new StringRequest(
                Request.Method.GET, url,
                response -> Log.d("Volley", "Slot updated: " + response),
                error  -> Log.e("Volley", "Error updating slot: " + error.toString())
        );
        requestQueue.add(request);
    }
    //update avatar
    public void updateAvatar(String avatarName, int playerId){
        String url = BASE_URL + "updateAvatar/" + avatarName+"/"+playerId;
        StringRequest request = new StringRequest(
                Request.Method.GET, url,
                response -> Log.d("Volley", "avatar updated: " + response),
                error  -> Log.e("Volley", "Error updating avatar: " + error.toString())
        );
        requestQueue.add(request);
    }

    // Delete a specific slot row
    public void deletePlayerSlot(int playerId, int onPlayer, int slotIndex) {
        String url = BASE_URL + "deletePlayerSlot/" + playerId + "/"+ onPlayer + "/" + slotIndex;

        StringRequest request = new StringRequest(
                Request.Method.GET, url,
                response -> Log.d("Volley", "Slot deleted: " + response),
                error  -> Log.e("Volley", "Error deleting slot: " + error.toString())
        );
        requestQueue.add(request);
    }
    public void getPlayerData(String username, PlayerDataCallback callback) {
        String url = BASE_URL + "getPlayerData/" + username;
        StringRequest request = new StringRequest(
                Request.Method.GET, url,
                response -> {
                    try {
                        JSONArray array = new JSONArray(response);
                        if (array.length() > 0) {
                            JSONObject obj = array.getJSONObject(0);
                            callback.onSuccess(
                                    obj.getInt("player_id"),
                                    obj.getString("username"),
                                    obj.getInt("points"),
                                    obj.getInt("village"),
                                    obj.getInt("wood"),
                                    obj.getInt("berry"),
                                    obj.getInt("fish"),
                                    obj.getString("avatar")
                            );
                        } else {
                            callback.onFailure("Player not found");
                        }
                    } catch (Exception e) {
                        callback.onFailure(e.toString());
                    }
                },
                error -> callback.onFailure(error.toString())
        );
        requestQueue.add(request);
    }
    public interface PlayerDataCallback {
        void onSuccess(int playerId, String username, int points,
                       int village, int wood, int berry, int fish, String avatarName);
        void onFailure(String error);
    }

    // Add this callback interface alongside your existing VolleyCallback
    public interface PlayerItemsCallback {
        void onSuccess(PlayerInventory inventory);
        void onFailure(String error);
    }

    // Callback interface for GET requests
    public interface VolleyCallback {
        void onSuccess(boolean result);
        void onFailure(String error);
    }

    // Callback interface for fetching player stats (XP + gold)
    public interface PlayerStatsCallback {
        void onSuccess(int xp);
        void onFailure(String error);

    }
    public interface JSONCallback {
        void onSuccess(JSONArray result);
        void onFailure(String error);
    }

    public void getInventory(String username, JSONCallback callback) {
        String url = BASE_URL + "getInventory/" + username;
        StringRequest request = new StringRequest(
                Request.Method.GET, url,
                response -> {
                    try {
                        callback.onSuccess(new JSONArray(response));
                    } catch (Exception e) {
                        callback.onFailure(e.toString());
                    }
                },
                error -> callback.onFailure(error.toString())
        );
        requestQueue.add(request);
    }
    public void getPostBox(String username, JSONCallback callback) {
        String url = BASE_URL + "getPostBox/" + username;
        StringRequest request = new StringRequest(
                Request.Method.GET, url,
                response -> {
                    try {
                        callback.onSuccess(new JSONArray(response));
                    } catch (Exception e) {
                        callback.onFailure(e.toString());
                    }
                },
                error -> callback.onFailure(error.toString())
        );
        requestQueue.add(request);
    }
    public void getFriends(String username, JSONCallback callback) {
        String url = BASE_URL + "getFriends/" + username + "/" + username;
        StringRequest request = new StringRequest(
                Request.Method.GET, url,
                response -> {
                    try {
                        callback.onSuccess(new JSONArray(response));
                    } catch (Exception e) {
                        callback.onFailure(e.toString());
                    }
                },
                error -> callback.onFailure(error.toString())
        );
        requestQueue.add(request);
    }
    public void sendItem(String sender, String receiver, String item, int qty, VolleyCallback callback) {
        String url = BASE_URL + "sendItem/" + enc(sender) + "/" + enc(receiver) + "/" + enc(item) + "/" + qty;
        StringRequest request = new StringRequest(
                Request.Method.GET, url,
                response -> callback.onSuccess(true),
                error -> callback.onFailure(error.toString())
        );
        requestQueue.add(request);
    }
    public void addFishToInventory(String username, int quantity, VolleyCallback callback) {
        String url = BASE_URL + "addFishToInventory/" + username + "/fish/" + quantity;
        StringRequest request = new StringRequest(
                Request.Method.GET, url,
                response -> callback.onSuccess(true),
                error -> callback.onFailure(error.toString())
        );
        requestQueue.add(request);
    }
    public void collectItem(int itemId, VolleyCallback callback) {
        String url = BASE_URL + "collectItem/" + itemId;
        StringRequest request = new StringRequest(
                Request.Method.GET, url,
                response -> {
                    String url2 = BASE_URL + "cleanPostBox";
                    StringRequest request2 = new StringRequest(
                            Request.Method.GET, url2,
                            response2 -> callback.onSuccess(true),
                            error -> callback.onFailure(error.toString())
                    );
                    requestQueue.add(request2);
                },
                error -> callback.onFailure(error.toString())
        );
        requestQueue.add(request);
    }

    //M
    public interface CurrencyCallback {
        void onSuccess(int wood, int berry, int fish);
        void onFailure(String error);
    }

    public void getPlayerCurrencies(String username, CurrencyCallback callback) {
        String url = BASE_URL + "getPlayerCurrencies/" + enc(username);

        StringRequest request = new StringRequest(
                Request.Method.GET,
                url,
                response -> {
                    try {
                        JSONArray arr = new JSONArray(response);
                        JSONObject obj = arr.getJSONObject(0);
                        callback.onSuccess(
                                obj.getInt("wood"),
                                obj.getInt("berry"),
                                obj.getInt("fish")
                        );
                    } catch (Exception e) {
                        callback.onFailure(e.toString());
                    }
                },
                error -> callback.onFailure(error.toString())
        );

        requestQueue.add(request);
    }

    public void updatePlayerCurrencies(String username, int wood, int berry, int fish, VolleyCallback callback) {
        String url = BASE_URL + "updatePlayerCurrencies/" + wood + "/" + berry + "/" + fish + "/" + enc(username);

        StringRequest request = new StringRequest(
                Request.Method.GET,
                url,
                response -> callback.onSuccess(true),
                error -> callback.onFailure(error.toString())
        );

        requestQueue.add(request);
    }

    public void getPlayerResources(String username, JSONCallback callback) {
        String url = BASE_URL + "getPlayerResources/" + enc(username);

        StringRequest request = new StringRequest(
                Request.Method.GET,
                url,
                response -> {
                    try {
                        callback.onSuccess(new JSONArray(response));
                    } catch (Exception e) {
                        callback.onFailure(e.toString());
                    }
                },
                error -> callback.onFailure(error.toString())
        );

        requestQueue.add(request);
    }

    public void addPlayerResource(String username, String itemName, int quantity, VolleyCallback callback) {
        String url = BASE_URL + "addPlayerResource/" + enc(username) + "/" + enc(itemName) + "/" + quantity;

        StringRequest request = new StringRequest(
                Request.Method.GET,
                url,
                response -> callback.onSuccess(true),
                error -> callback.onFailure(error.toString())
        );

        requestQueue.add(request);
    }

    public void removePlayerResource(String username, String itemName, VolleyCallback callback) {
        String url = BASE_URL + "removePlayerResource/" + enc(username) + "/" + enc(itemName);

        StringRequest request = new StringRequest(
                Request.Method.GET,
                url,
                response -> callback.onSuccess(true),
                error -> callback.onFailure(error.toString())
        );

        requestQueue.add(request);
    }

    public void deleteEmptyResources(VolleyCallback callback) {
        String url = BASE_URL + "deleteEmptyResources";

        StringRequest request = new StringRequest(
                Request.Method.GET,
                url,
                response -> callback.onSuccess(true),
                error -> callback.onFailure(error.toString())
        );

        requestQueue.add(request);
    }

    private String enc(String value) {
        try {
            return URLEncoder.encode(value, "UTF-8");
        } catch (java.io.UnsupportedEncodingException e) {
            return value;  // UTF-8 is always supported, this can't actually happen
        }
    }
    public void sendFriendRequest(String sender, String receiver, VolleyCallback callback) {
        String userA, userB;
        if (sender.compareTo(receiver) < 0) {
            userA = sender;
            userB = receiver;
        } else {
            userA = receiver;
            userB = sender;
        }

        String url = BASE_URL + "sendFriendRequest/" + userA + "/" + userB + "/" + sender;
        StringRequest request = new StringRequest(
                Request.Method.GET, url,
                response -> callback.onSuccess(true),
                error -> callback.onFailure(error.toString())
        );
        requestQueue.add(request);
    }

    public void getPendingRequests(String username, JSONCallback callback) {
        String url = BASE_URL + "getPendingRequests/" + username + "/" + username;
        StringRequest request = new StringRequest(
                Request.Method.GET, url,
                response -> {
                    try {
                        callback.onSuccess(new JSONArray(response));
                    } catch (Exception e) {
                        callback.onFailure(e.toString());
                    }
                },
                error -> callback.onFailure(error.toString())
        );
        requestQueue.add(request);
    }

    public void acceptFriendRequest(String currentUser, String otherUser, VolleyCallback callback) {
        String userA, userB;
        if (currentUser.compareTo(otherUser) < 0) {
            userA = currentUser; userB = otherUser;
        } else {
            userA = otherUser; userB = currentUser;
        }
        String url = BASE_URL + "acceptFriendRequest/" + userA + "/" + userB;
        StringRequest request = new StringRequest(
                Request.Method.GET, url,
                response -> callback.onSuccess(true),
                error -> callback.onFailure(error.toString())
        );
        requestQueue.add(request);
    }

    public void deleteFriendship(String currentUser, String otherUser, VolleyCallback callback) {
        String userA, userB;
        if (currentUser.compareTo(otherUser) < 0) {
            userA = currentUser; userB = otherUser;
        } else {
            userA = otherUser; userB = currentUser;
        }
        String url = BASE_URL + "deleteFriendship/" + userA + "/" + userB;
        StringRequest request = new StringRequest(
                Request.Method.GET, url,
                response -> callback.onSuccess(true),
                error -> callback.onFailure(error.toString())
        );
        requestQueue.add(request);
    }

    public void saveInventorySlot(
            int playerId,
            String itemName,
            int quantity,
            int slotIndex,
            VolleyCallback callback
    ) {
        String url = BASE_URL + "saveInventorySlot/"
                + playerId + "/"
                + Uri.encode(itemName) + "/"
                + quantity + "/"
                + slotIndex;

        StringRequest request = new StringRequest(
                Request.Method.GET,
                url,
                response -> callback.onSuccess(true),
                error -> callback.onFailure(error.toString())
        );

        requestQueue.add(request);
    }

    public void deleteInventorySlot(
            int playerId,
            boolean onPlayer,
            int slotIndex,
            VolleyCallback callback
    ) {
        String url = BASE_URL + "deleteInventorySlot/"
                + playerId + "/"
                + (onPlayer ? 1 : 0) + "/"
                + slotIndex;

        StringRequest request = new StringRequest(
                Request.Method.GET,
                url,
                response -> callback.onSuccess(true),
                error -> callback.onFailure(error.toString())
        );

        requestQueue.add(request);
    }

    public void deleteEmptyInventoryItems(
            int playerId,
            VolleyCallback callback
    ) {
        String url = BASE_URL + "deleteEmptyInventoryItems/" + playerId;

        StringRequest request = new StringRequest(
                Request.Method.GET,
                url,
                response -> callback.onSuccess(true),
                error -> callback.onFailure(error.toString())
        );

        requestQueue.add(request);
    }

    public void decreaseInventoryItem(
            int playerId,
            String itemName,
            VolleyCallback callback
    ) {
        String url = BASE_URL + "decreaseInventoryItem/"
                + playerId + "/"
                + Uri.encode(itemName);

        StringRequest request = new StringRequest(
                Request.Method.GET,
                url,
                response -> callback.onSuccess(true),
                error -> callback.onFailure(error.toString())
        );

        requestQueue.add(request);
    }

    public interface IntCallback {
        void onSuccess(int value);
        void onFailure(String error);
    }

    public void getSpellUnlockCount(int playerId, int level, IntCallback callback) {
        String url = BASE_URL + "getSpellUnlockCount/" + playerId + "/" + level;

        StringRequest request = new StringRequest(
                Request.Method.GET,
                url,
                response -> {
                    try {
                        JSONArray array = new JSONArray(response);

                        if (array.length() == 0) {
                            callback.onSuccess(0);
                            return;
                        }

                        JSONObject obj = array.getJSONObject(0);
                        callback.onSuccess(obj.getInt("unlocked_count"));

                    } catch (Exception e) {
                        callback.onFailure(e.toString());
                    }
                },
                error -> callback.onFailure(error.toString())
        );

        requestQueue.add(request);
    }

    public void saveSpellUnlockCount(int playerId, int level, int unlockedCount, VolleyCallback callback) {
        String url = BASE_URL + "saveSpellUnlockCount/"
                + playerId + "/"
                + level + "/"
                + unlockedCount;

        StringRequest request = new StringRequest(
                Request.Method.GET,
                url,
                response -> callback.onSuccess(true),
                error -> callback.onFailure(error.toString())
        );

        requestQueue.add(request);
    }
}

