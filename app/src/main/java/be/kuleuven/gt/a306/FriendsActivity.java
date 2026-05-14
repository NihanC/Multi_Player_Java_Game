package be.kuleuven.gt.a306;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONArray;
import org.json.JSONException;

public class FriendsActivity extends AppCompatActivity {

    private Button toVillage;
    private EditText usernameSearch;
    private Button searchButton;
    private TextView searchResult;
    private Button sendRequestButton;
    private DataBaseService db;
    private String foundUsername = null;
    private LinearLayout friendsList;
    private LinearLayout requestList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_friends);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = new DataBaseService(this);

        toVillage = findViewById(R.id.btnToVillage);
        usernameSearch = findViewById(R.id.usernameSearchInput);
        searchButton = findViewById(R.id.searchButton);
        searchResult = findViewById(R.id.searchResultText);
        sendRequestButton = findViewById(R.id.sendRequestButton);
        friendsList = findViewById(R.id.friendsList);
        requestList = findViewById(R.id.requestList);

        loadFriends();
        loadPendingRequests();

        toVillage.setOnClickListener(v -> {
            Intent intent = new Intent(this, VillageActivity.class);
            startActivity(intent);
        });

        searchButton.setOnClickListener(v -> {
            String username = usernameSearch.getText().toString().trim();
            String currentUser = PlayerState.getInstance().getUsername();

            // Default state: nothing found, button hidden
            sendRequestButton.setVisibility(View.GONE);
            foundUsername = null;

            if (username.isEmpty()) {
                searchResult.setText("Please enter a username");
                return;
            }
            if (username.equalsIgnoreCase(currentUser)) {
                searchResult.setText("That's you!");
                return;
            }

            searchResult.setText("Searching...");
            db.verifyUsername(username, new DataBaseService.VolleyCallback() {
                @Override
                public void onSuccess(boolean exists) {
                    if (exists) {
                        searchResult.setText("User found: " + username);
                        foundUsername = username;
                        sendRequestButton.setVisibility(View.VISIBLE);
                    } else {
                        searchResult.setText("No user with that name");
                    }
                }

                @Override
                public void onFailure(String error) {
                    searchResult.setText("Network error, try again");
                }
            });
        });

        sendRequestButton.setOnClickListener(v -> {
            if (foundUsername == null) return;
            String sender = PlayerState.getInstance().getUsername();

            db.sendFriendRequest(sender, foundUsername, new DataBaseService.VolleyCallback() {
                @Override
                public void onSuccess(boolean result) {
                    searchResult.setText("Request sent");
                    sendRequestButton.setVisibility(View.GONE);
                    usernameSearch.setText("");
                    foundUsername = null;
                }

                @Override
                public void onFailure(String error) {
                    searchResult.setText("Could not send request");
                }
            });
        });
    }

    private void loadFriends() {
        String username = PlayerState.getInstance().getUsername();
        db.getFriends(username, new DataBaseService.JSONCallback() {
            @Override
            public void onSuccess(JSONArray result) {
                friendsList.removeAllViews();
                try {
                    for (int i = 0; i < result.length(); i++) {
                        String friendName = result.getJSONObject(i).getString("friend_username");
                        friendsList.addView(buildFriendRow(friendName));
                    }
                } catch (JSONException e) {
                    Log.e("FriendsActivity", "Parse error: " + e);
                }
            }
            @Override
            public void onFailure(String error) {
                Log.e("FriendsActivity", "getFriends failed: " + error);
            }
        });
    }

    private void loadPendingRequests() {
        String username = PlayerState.getInstance().getUsername();
        db.getPendingRequests(username, new DataBaseService.JSONCallback() {
            @Override
            public void onSuccess(JSONArray result) {
                requestList.removeAllViews();
                try {
                    for (int i = 0; i < result.length(); i++) {
                        String sender = result.getJSONObject(i).getString("sender");
                        requestList.addView(buildPendingRow(sender));
                    }
                } catch (JSONException e) {
                    Log.e("FriendsActivity", "Parse error: " + e);
                }
            }
            @Override
            public void onFailure(String error) {
                Log.e("FriendsActivity", "getPendingRequests failed: " + error);
            }
        });
    }

    private View buildPendingRow(String senderName) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(16, 8, 16, 8);

        TextView name = new TextView(this);
        name.setText(senderName);
        name.setTextSize(16);
        LinearLayout.LayoutParams nameParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        name.setLayoutParams(nameParams);

        Button accept = new Button(this);
        accept.setText("✓");
        accept.setOnClickListener(v -> respondToRequest(senderName, true));

        Button decline = new Button(this);
        decline.setText("✗");
        decline.setOnClickListener(v -> respondToRequest(senderName, false));

        row.addView(name);
        row.addView(accept);
        row.addView(decline);
        return row;
    }

    private View buildFriendRow(String friendName) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(16, 8, 16, 8);

        TextView name = new TextView(this);
        name.setText(friendName);
        name.setTextSize(16);
        LinearLayout.LayoutParams nameParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        name.setLayoutParams(nameParams);

        Button remove = new Button(this);
        remove.setText("Remove");
        remove.setOnClickListener(v -> removeFriend(friendName));

        row.addView(name);
        row.addView(remove);
        return row;
    }

    private void respondToRequest(String senderName, boolean accept) {
        String currentUser = PlayerState.getInstance().getUsername();
        DataBaseService.VolleyCallback callback = new DataBaseService.VolleyCallback() {
            @Override
            public void onSuccess(boolean result) {
                loadPendingRequests();
                if (accept) loadFriends();  // new friend appears in the friends list
            }
            @Override
            public void onFailure(String error) {
                Log.e("FriendsActivity", "Response failed: " + error);
            }
        };
        if (accept) {
            db.acceptFriendRequest(currentUser, senderName, callback);
        } else {
            db.deleteFriendship(currentUser, senderName, callback);
        }
    }

    private void removeFriend(String friendName) {
        String currentUser = PlayerState.getInstance().getUsername();
        db.deleteFriendship(currentUser, friendName, new DataBaseService.VolleyCallback() {
            @Override
            public void onSuccess(boolean result) {
                loadFriends();
            }
            @Override
            public void onFailure(String error) {
                Log.e("FriendsActivity", "Remove failed: " + error);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadFriends();
        loadPendingRequests();
    }
}