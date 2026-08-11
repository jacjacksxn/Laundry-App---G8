package com.example.myapplication;

import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class MessagesActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private List<MessageItem> messageList;
    private MessageAdapter adapter;
    private RecyclerView rv;
    private EditText etInput;
    private String currentUser, chatPartner;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_messages);

        dbHelper = new DatabaseHelper(this);
        messageList = new ArrayList<>();
        currentUser = getSharedPreferences("LaundryApp", MODE_PRIVATE).getString("username", "User");
        
        // If partner is passed (Admin side), use it. Otherwise default to "admin" (Customer side)
        chatPartner = getIntent().getStringExtra("CHAT_PARTNER");
        if (chatPartner == null) chatPartner = "admin";

        TextView tvTitle = findViewById(R.id.title);
        tvTitle.setText(chatPartner.equals("admin") ? "Support Chat" : "Chat: " + chatPartner);

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        rv = findViewById(R.id.rv_messages);
        etInput = findViewById(R.id.et_message_input);
        View btnSend = findViewById(R.id.btn_send_chat);

        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MessageAdapter(messageList, currentUser);
        rv.setAdapter(adapter);

        loadMessages();
        dbHelper.markMessagesAsRead(currentUser);

        btnSend.setOnClickListener(v -> {
            String text = etInput.getText().toString().trim();
            if (!text.isEmpty()) {
                dbHelper.sendMessage(currentUser, chatPartner, text, "Just now");
                etInput.setText("");
                loadMessages();
                if (!messageList.isEmpty()) {
                    rv.scrollToPosition(messageList.size() - 1);
                }
            }
        });
    }

    private void loadMessages() {
        messageList.clear();
        // Load specific conversation between currentUser and chatPartner
        Cursor cursor = dbHelper.getConversation(currentUser, chatPartner);
        if (cursor != null && cursor.moveToFirst()) {
            do {
                String sender = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_MSG_SENDER));
                String receiver = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_MSG_RECEIVER));
                String text = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_MSG_TEXT));
                String time = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_MSG_TIME));
                
                messageList.add(new MessageItem(sender, receiver, text, time));
            } while (cursor.moveToNext());
            cursor.close();
        }
        
        if (messageList.isEmpty()) {
            messageList.add(new MessageItem(chatPartner, currentUser, "Start of conversation with " + chatPartner, "System"));
        }
        
        adapter.notifyDataSetChanged();
        if (!messageList.isEmpty()) {
            rv.scrollToPosition(messageList.size() - 1);
        }
    }

    private static class MessageItem {
        String sender, receiver, text, time;
        MessageItem(String sender, String receiver, String text, String time) {
            this.sender = sender;
            this.receiver = receiver;
            this.text = text;
            this.time = time;
        }
    }

    private static class MessageAdapter extends RecyclerView.Adapter<MessageAdapter.ViewHolder> {
        private final List<MessageItem> items;
        private final String currentUser;

        MessageAdapter(List<MessageItem> items, String currentUser) {
            this.items = items;
            this.currentUser = currentUser;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new ViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_message, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            MessageItem item = items.get(position);
            
            if (item.sender.equals(currentUser)) {
                holder.layoutRight.setVisibility(View.VISIBLE);
                holder.layoutLeft.setVisibility(View.GONE);
                holder.tvTextRight.setText(item.text);
                holder.tvTimeRight.setText(item.time);
            } else {
                holder.layoutRight.setVisibility(View.GONE);
                holder.layoutLeft.setVisibility(View.VISIBLE);
                holder.tvTextLeft.setText(item.text);
                holder.tvTimeLeft.setText(item.time);
            }
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            View layoutLeft, layoutRight;
            TextView tvTextLeft, tvTimeLeft, tvTextRight, tvTimeRight;
            ViewHolder(View v) {
                super(v);
                layoutLeft = v.findViewById(R.id.layout_msg_left);
                layoutRight = v.findViewById(R.id.layout_msg_right);
                tvTextLeft = v.findViewById(R.id.tv_text_left);
                tvTimeLeft = v.findViewById(R.id.tv_time_left);
                tvTextRight = v.findViewById(R.id.tv_text_right);
                tvTimeRight = v.findViewById(R.id.tv_time_right);
            }
        }
    }
}
