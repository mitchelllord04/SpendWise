package com.example.sprint1.view;

import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.ImageDecoder;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.provider.MediaStore;
import android.util.Base64;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.example.sprint1.R;
import com.example.sprint1.model.FirestoreHelper;
import com.example.sprint1.viewmodel.UserProfileViewModel;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

import java.io.ByteArrayOutputStream;

public class UserProfileActivity extends FinanceActivity {

    private ImageButton dashboardButton;
    private ImageButton expenseLogButton;
    private ImageButton budgetButton;
    private ImageButton savingsCircleButton;
    private ImageButton chatbotButton;
    private ImageButton profileButton;
    private TextView email;
    private TextView iD;
    private SwitchMaterial colorSwitch;
    private Button friendsButton;
    private TextView count;
    private TextView expenseCount;
    

    private static final String PREFS_NAME = "theme_prefs";
    private static final String KEY_DARK_MODE = "dark_mode";

    private ImageView pfp;
    private TextView changePfpBtn;
    private static final int PICK_IMAGE_REQUEST = 100;

    private UserProfileViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_profile);

        viewModel = new ViewModelProvider(this).get(UserProfileViewModel.class);

        setupViews();
        loadUserProfile();
        darkMode();
        setupFriendsButton();
        loadFriends();
        loadTotalExpenses();

        viewModel.getProfileImageUrl().observe(this, base64 -> {
            if (base64 != null && !base64.isEmpty()) {
                byte[] bytes = Base64.decode(base64, Base64.DEFAULT);

                Glide.with(this)
                        .asBitmap()
                        .load(bytes)
                        .circleCrop()
                        .placeholder(R.drawable.default_pfp)
                        .into(pfp);
            } else {
                Glide.with(this)
                        .load(R.drawable.default_pfp)
                        .circleCrop()
                        .into(pfp);
            }
        });

        viewModel.getUploadStatus().observe(this, msg -> {
            if (msg != null)
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
        });

        viewModel.loadExistingProfile();

        setupChangePfpBtn();

        setupBottomNavBar(
                profileButton,
                dashboardButton,
                expenseLogButton,
                budgetButton,
                savingsCircleButton,
                chatbotButton,
                profileButton
        );

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.profile_activity), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void setupViews() {
        pfp = findViewById(R.id.profileImage);
        changePfpBtn = findViewById(R.id.btn_upload_pfp);
        dashboardButton = findViewById(R.id.nav_dashboard);
        expenseLogButton = findViewById(R.id.nav_expense_log);
        budgetButton = findViewById(R.id.nav_budget);
        savingsCircleButton = findViewById(R.id.nav_savings_circle);
        chatbotButton = findViewById(R.id.nav_chatbot);
        profileButton = findViewById(R.id.nav_profile);
        email = findViewById(R.id.tv_user_email);
        iD = findViewById(R.id.tv_user_id);
        colorSwitch = findViewById(R.id.switch_dark_mode);
        friendsButton = findViewById(R.id.btn_friends);
        count = findViewById(R.id.tv_friend_count);
        expenseCount = findViewById(R.id.tv_budget_count);
    }

    private void darkMode() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        boolean isDarkMode = prefs.getBoolean(KEY_DARK_MODE, false);
        colorSwitch.setChecked(isDarkMode);
        colorSwitch.setOnCheckedChangeListener((b, isChecked) -> {
            prefs.edit().putBoolean(KEY_DARK_MODE, isChecked).apply();
            AppCompatDelegate.setDefaultNightMode(
                    isChecked ? AppCompatDelegate.MODE_NIGHT_YES :
                            AppCompatDelegate.MODE_NIGHT_NO
            );
        });
    }

    private void loadUserProfile() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            email.setText("Email: " + user.getEmail());
            iD.setText("User ID: " + user.getUid());
        }
    }

    private void setupChangePfpBtn() {
        changePfpBtn.setOnClickListener(v -> openImageSelector());
    }

    private void openImageSelector() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    private String encodeImage(Uri uri) {
        try {
            Bitmap bitmap;

            if (Build.VERSION.SDK_INT >= 28) {
                bitmap = ImageDecoder.decodeBitmap(ImageDecoder.createSource(getContentResolver(), uri));
            } else {
                bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), uri);
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 80, out);
            return Base64.encodeToString(out.toByteArray(), Base64.DEFAULT);

        } catch (Exception e) {
            return null;
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null) {

            Uri imageUri = data.getData();
            if (imageUri == null) return;

            Glide.with(this)
                    .load(imageUri)
                    .circleCrop()
                    .into(pfp);

            String base64 = encodeImage(imageUri);
            if (base64 != null) {
                viewModel.uploadProfilePicture(base64);
            }
        }
    }

    private void setupFriendsButton() {
        friendsButton.setOnClickListener(v -> showFriends());
    }

    private void showFriends() {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_friends);
        setup(dialog);

        EditText search = dialog.findViewById(R.id.search_username);
        search.setHint("Search by user ID");
        LinearLayout results = dialog.findViewById(R.id.search_results);

        search.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.length() > 0) {
                    search(s.toString(), results);
                } else {
                    results.removeAllViews();
                }
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        dialog.findViewById(R.id.btn_close).setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private void setup(Dialog dialog) {
        int width = (int) (getResources().getDisplayMetrics().widthPixels * 0.9);
        dialog.getWindow().setLayout(width, android.view.ViewGroup.LayoutParams.WRAP_CONTENT);
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
    }

    private void search(String query, LinearLayout results) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        results.removeAllViews();
        if (query.isEmpty()) return;
        
        String firstChar = query.substring(0, 1).toLowerCase();
        String lowerQuery = query.toLowerCase();
        
        FirebaseFirestore.getInstance().collection("users")
                .get()
                .addOnSuccessListener(snapshot -> {
                    List<DocumentSnapshot> docs = snapshot.getDocuments();
                    for (int i = 0; i < docs.size(); i++) {
                        DocumentSnapshot doc = docs.get(i);
                        if (doc.exists()) {
                            String id = doc.getId();
                            if (id.toLowerCase().startsWith(firstChar) && id.toLowerCase().contains(lowerQuery) && !id.equals(user.getUid())) {
                                addRow(results, id, id, user.getUid());
                            }
                        }
                    }
                })
                .addOnFailureListener(e -> toast("Error: " + e.getMessage()));
    }

    private void addRow(LinearLayout parent, String name, String id, String currentId) {
        LinearLayout row = new LinearLayout(this);
        row.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(16, 12, 16, 12);

        TextView text = new TextView(this);
        text.setText(name);
        text.setTextSize(16);
        text.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        text.setTextColor(getResources().getColor(android.R.color.black, null));

        Button btn = new Button(this);
        btn.setText("Add");
        btn.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        btn.setOnClickListener(v -> add(currentId, id, name));

        row.addView(text);
        row.addView(btn);
        parent.addView(row);
    }

    private void add(String currentId, String friendId, String friendName) {
        FirebaseFirestore.getInstance().collection("users").document(currentId)
                .update("friends", com.google.firebase.firestore.FieldValue.arrayUnion(friendId))
                .addOnSuccessListener(aVoid -> {
                    toast("Added " + friendName);
                    loadFriends();
                })
                .addOnFailureListener(e -> toast("Error adding friend"));
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }

    private void loadFriends() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        LinearLayout list = findViewById(R.id.friends_list);
        if (list == null) return;
        list.removeAllViews();

        FirebaseFirestore.getInstance()
                .collection("users")
                .document(user.getUid())
                .get()
                .addOnSuccessListener(doc -> {
                    if (!doc.exists()) return;
                    Object raw = doc.get("friends");
                    if (!(raw instanceof java.util.List)) return;
                    @SuppressWarnings("unchecked")
                    java.util.List<String> friends = (java.util.List<String>) raw;
                    for (int i = 0; i < friends.size(); i++) {
                        String friendId = friends.get(i);
                        addFriendRow(list, friendId);
                    }
                    count.setText("Friends: " + friends.size());
                });
    }

    private void addFriendRow(LinearLayout parent, String friendId) {
        LinearLayout row = new LinearLayout(this);
        row.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(16, 12, 16, 12);

        TextView tv = new TextView(this);
        tv.setText(friendId);
        tv.setTextSize(16);
        tv.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        tv.setTextColor(getResources().getColor(android.R.color.black, null));

        Button removeBtn = new Button(this);
        removeBtn.setText("Remove");
        removeBtn.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        removeBtn.setOnClickListener(v -> removeFriend(friendId));

        row.addView(tv);
        row.addView(removeBtn);
        parent.addView(row);
    }

    private void loadTotalExpenses() {
        FirestoreHelper.getInstance().getTotalSpent(
                total -> expenseCount.setText(String.format("Total Expenses: $%.2f", total)),
                e -> expenseCount.setText("Total Expenses: $0.00")
        );
    }

    private void removeFriend(String friendId) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        FirebaseFirestore.getInstance().collection("users").document(user.getUid())
                .update("friends", com.google.firebase.firestore.FieldValue.arrayRemove(friendId))
                .addOnSuccessListener(aVoid -> {
                    toast("Removed " + friendId);
                    loadFriends();
                })
                .addOnFailureListener(e -> toast("Error removing friend"));
    }
}

