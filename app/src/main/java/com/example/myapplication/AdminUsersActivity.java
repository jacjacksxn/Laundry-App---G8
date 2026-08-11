package com.example.myapplication;

import android.app.AlertDialog;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class AdminUsersActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private UserAdapter adapter;
    private List<User> userList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_users);

        dbHelper = new DatabaseHelper(this);
        userList = new ArrayList<>();
        RecyclerView rvUsers = findViewById(R.id.rv_users);
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        adapter = new UserAdapter(userList, new UserAdapter.UserActionListener() {
            @Override
            public void onDelete(User user) {
                showDeleteConfirmation(user);
            }

            @Override
            public void onMessage(User user) {
                showMessageDialog(user);
            }
        });
        rvUsers.setLayoutManager(new LinearLayoutManager(this));
        rvUsers.setAdapter(adapter);

        loadUsers();
    }

    private void loadUsers() {
        userList.clear();
        Cursor cursor = dbHelper.getAllUsers();
        if (cursor != null && cursor.moveToFirst()) {
            do {
                userList.add(new User(
                        cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USERNAME))
                ));
            } while (cursor.moveToNext());
            cursor.close();
        }
        adapter.notifyDataSetChanged();
    }

    private void showMessageDialog(User user) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Message " + user.username);
        
        final EditText input = new EditText(this);
        input.setHint("Type your message here...");
        input.setPadding(40, 40, 40, 40);
        builder.setView(input);

        builder.setPositiveButton("Send", (dialog, which) -> {
            String message = input.getText().toString().trim();
            if (!message.isEmpty()) {
                dbHelper.sendMessage("admin", user.username, message, "Just now");
                dbHelper.addNotification("New Admin Message", "Admin sent you a message: " + message, "Just now");
                Toast.makeText(this, "Message sent to " + user.username, Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void showDeleteConfirmation(User user) {
        new AlertDialog.Builder(this)
                .setTitle("Remove User")
                .setMessage("Delete customer account: " + user.username + "?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    dbHelper.deleteUser(user.id);
                    Toast.makeText(this, "Customer account removed", Toast.LENGTH_SHORT).show();
                    loadUsers();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    public static class User {
        int id;
        String username;
        public User(int id, String username) {
            this.id = id;
            this.username = username;
        }
    }

    public static class UserAdapter extends RecyclerView.Adapter<UserAdapter.ViewHolder> {
        private final List<User> items;
        private final UserActionListener listener;

        public interface UserActionListener {
            void onDelete(User user);
            void onMessage(User user);
        }

        public UserAdapter(List<User> items, UserActionListener listener) {
            this.items = items;
            this.listener = listener;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new ViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_admin_user, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            User user = items.get(position);
            holder.tvUsername.setText(user.username);
            holder.tvId.setText("ID: #" + user.id);
            holder.btnMessage.setOnClickListener(v -> listener.onMessage(user));
            holder.btnDelete.setOnClickListener(v -> listener.onDelete(user));
        }

        @Override
        public int getItemCount() { return items.size(); }

        public static class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvUsername, tvId;
            ImageButton btnDelete, btnMessage;
            public ViewHolder(View v) {
                super(v);
                tvUsername = v.findViewById(R.id.tv_username);
                tvId = v.findViewById(R.id.tv_user_id);
                btnMessage = v.findViewById(R.id.btn_message_user);
                btnDelete = v.findViewById(R.id.btn_delete_user);
            }
        }
    }
}
