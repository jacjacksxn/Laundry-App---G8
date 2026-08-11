package com.example.myapplication;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "LaundryDB";
    private static final int DATABASE_VERSION = 13; // Added created_at to Users and Orders

    // Table: Messages
    public static final String TABLE_MESSAGES = "messages";
    public static final String COLUMN_MSG_ID = "msg_id";
    public static final String COLUMN_MSG_SENDER = "sender";
    public static final String COLUMN_MSG_RECEIVER = "receiver";
    public static final String COLUMN_MSG_TEXT = "message_text";
    public static final String COLUMN_MSG_TIME = "timestamp";
    public static final String COLUMN_MSG_READ = "is_read";

    // Table: Orders
    public static final String TABLE_ORDERS = "orders";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_SERVICE = "service_name";
    public static final String COLUMN_PRICE = "price";
    public static final String COLUMN_STATUS = "status";
    public static final String COLUMN_ORDER_USER = "username";
    public static final String COLUMN_ORDER_DATE = "created_at";

    // Table: Users
    public static final String TABLE_USERS = "users";
    public static final String COLUMN_USER_ID = "user_id";
    public static final String COLUMN_USERNAME = "username";
    public static final String COLUMN_PASSWORD = "password";
    public static final String COLUMN_ROLE = "role"; 
    public static final String COLUMN_EMAIL = "email";
    public static final String COLUMN_PHONE = "phone";
    public static final String COLUMN_LOCATION = "location";
    public static final String COLUMN_USER_DATE = "created_at";

    // Table: Basket
    public static final String TABLE_BASKET = "basket";
    public static final String COLUMN_BASKET_ID = "basket_id";
    public static final String COLUMN_ITEM_NAME = "item_name";
    public static final String COLUMN_ITEM_PRICE = "item_price";
    public static final String COLUMN_ITEM_QUANTITY = "quantity";

    // Table: Notifications
    public static final String TABLE_NOTIFICATIONS = "notifications";
    public static final String COLUMN_NOTIF_ID = "notif_id";
    public static final String COLUMN_NOTIF_TITLE = "title";
    public static final String COLUMN_NOTIF_MESSAGE = "message";
    public static final String COLUMN_NOTIF_TIME = "time";
    public static final String COLUMN_NOTIF_READ = "is_read";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }
//creating db schema
    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_ORDERS_TABLE = "CREATE TABLE " + TABLE_ORDERS + "("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_SERVICE + " TEXT,"
                + COLUMN_PRICE + " REAL,"
                + COLUMN_STATUS + " TEXT,"
                + COLUMN_ORDER_USER + " TEXT,"
                + COLUMN_ORDER_DATE + " TEXT" + ")";
        db.execSQL(CREATE_ORDERS_TABLE);

        String CREATE_USERS_TABLE = "CREATE TABLE " + TABLE_USERS + "("
                + COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_USERNAME + " TEXT,"
                + COLUMN_PASSWORD + " TEXT,"
                + COLUMN_ROLE + " TEXT,"
                + COLUMN_EMAIL + " TEXT,"
                + COLUMN_PHONE + " TEXT,"
                + COLUMN_LOCATION + " TEXT,"
                + COLUMN_USER_DATE + " TEXT" + ")";
        db.execSQL(CREATE_USERS_TABLE);

        // Seed Admin Account
        ContentValues adminValues = new ContentValues();
        adminValues.put(COLUMN_USERNAME, "admin");
        adminValues.put(COLUMN_PASSWORD, "admin123");
        adminValues.put(COLUMN_ROLE, "admin");
        db.insert(TABLE_USERS, null, adminValues);

        String CREATE_BASKET_TABLE = "CREATE TABLE " + TABLE_BASKET + "("
                + COLUMN_BASKET_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_ITEM_NAME + " TEXT,"
                + COLUMN_ITEM_PRICE + " REAL,"
                + COLUMN_ITEM_QUANTITY + " INTEGER" + ")";
        db.execSQL(CREATE_BASKET_TABLE);

        String CREATE_NOTIFICATIONS_TABLE = "CREATE TABLE " + TABLE_NOTIFICATIONS + "("
                + COLUMN_NOTIF_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_NOTIF_TITLE + " TEXT,"
                + COLUMN_NOTIF_MESSAGE + " TEXT,"
                + COLUMN_NOTIF_TIME + " TEXT,"
                + COLUMN_NOTIF_READ + " INTEGER DEFAULT 0" + ")";
        db.execSQL(CREATE_NOTIFICATIONS_TABLE);

        String CREATE_MESSAGES_TABLE = "CREATE TABLE " + TABLE_MESSAGES + "("
                + COLUMN_MSG_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_MSG_SENDER + " TEXT,"
                + COLUMN_MSG_RECEIVER + " TEXT,"
                + COLUMN_MSG_TEXT + " TEXT,"
                + COLUMN_MSG_TIME + " TEXT,"
                + COLUMN_MSG_READ + " INTEGER DEFAULT 0" + ")";
        db.execSQL(CREATE_MESSAGES_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Log versions if needed
        try {
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_ORDERS);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_BASKET);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_NOTIFICATIONS);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_MESSAGES);
            onCreate(db);
        } catch (Exception e) {
            // Failure in upgrade
        }
    }

    // --- USER METHODS ---

    public boolean addUser(String username, String password, String email, String phone, String location) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USERNAME, username);
        values.put(COLUMN_PASSWORD, password);
        values.put(COLUMN_ROLE, "user"); // Default role
        values.put(COLUMN_EMAIL, email);
        values.put(COLUMN_PHONE, phone);
        values.put(COLUMN_LOCATION, location);
        values.put(COLUMN_USER_DATE, getCurrentDate());
        long result = db.insert(TABLE_USERS, null, values);
        return result != -1;
    }

    public boolean checkUser(String identifier, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        // Check either username or phone
        String selection = "(" + COLUMN_USERNAME + " = ? OR " + COLUMN_PHONE + " = ?)" + " AND " + COLUMN_PASSWORD + " = ?";
        String[] selectionArgs = {identifier, identifier, password};
        Cursor cursor = db.query(TABLE_USERS, null, selection, selectionArgs, null, null, null);
        int count = cursor.getCount();
        cursor.close();
        return count > 0;
    }

    // --- BASKET METHODS ---

    public long addToBasket(String name, double price, int qty) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_ITEM_NAME, name);
        values.put(COLUMN_ITEM_PRICE, price);
        values.put(COLUMN_ITEM_QUANTITY, qty);
        return db.insert(TABLE_BASKET, null, values);
    }

    public Cursor getBasketItems() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_BASKET, null);
    }

    public void clearBasket() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_BASKET, null, null);
    }

    public void removeFromBasket(int basketId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_BASKET, COLUMN_BASKET_ID + " = ?", new String[]{String.valueOf(basketId)});
    }

    public int getBasketItemCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT SUM(" + COLUMN_ITEM_QUANTITY + ") FROM " + TABLE_BASKET, null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    // --- ORDER METHODS ---

    public long insertOrder(String service, double price, String status, String username) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_SERVICE, service);
        values.put(COLUMN_PRICE, price);
        values.put(COLUMN_STATUS, status);
        values.put(COLUMN_ORDER_USER, username);
        values.put(COLUMN_ORDER_DATE, getCurrentDate());
        return db.insert(TABLE_ORDERS, null, values);
    }

    public Cursor getAllOrders() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_ORDERS, null);
    }

    public int updateOrder(int id, String service, double price, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_SERVICE, service);
        values.put(COLUMN_PRICE, price);
        values.put(COLUMN_STATUS, status);
        return db.update(TABLE_ORDERS, values, COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
    }

    public void deleteOrder(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_ORDERS, COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
    }

    public void deleteUser(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_USERS, COLUMN_USER_ID + " = ?", new String[]{String.valueOf(id)});
    }

    public boolean updatePassword(String username, String newPassword) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_PASSWORD, newPassword);
        int result = db.update(TABLE_USERS, values, COLUMN_USERNAME + " = ?", new String[]{username});
        return result > 0;
    }

    public boolean updateUserDetails(String oldUsername, String newUsername, String email, String phone, String location) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USERNAME, newUsername);
        values.put(COLUMN_EMAIL, email);
        values.put(COLUMN_PHONE, phone);
        values.put(COLUMN_LOCATION, location);
        int result = db.update(TABLE_USERS, values, COLUMN_USERNAME + " = ?", new String[]{oldUsername});
        return result > 0;
    }

    public Cursor searchOrders(String query) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_ORDERS + " WHERE " + COLUMN_SERVICE + " LIKE ?", new String[]{"%" + query + "%"});
    }

    public String getUserRole(String identifier) {
        SQLiteDatabase db = this.getReadableDatabase();
        String selection = COLUMN_USERNAME + " = ? OR " + COLUMN_PHONE + " = ?";
        String[] selectionArgs = {identifier, identifier};
        Cursor cursor = db.query(TABLE_USERS, new String[]{COLUMN_ROLE}, selection, selectionArgs, null, null, null);
        if (cursor != null && cursor.moveToFirst()) {
            String role = cursor.getString(0);
            cursor.close();
            return role;
        }
        return "user";
    }

    public String getActualUsername(String identifier) {
        SQLiteDatabase db = this.getReadableDatabase();
        String selection = COLUMN_USERNAME + " = ? OR " + COLUMN_PHONE + " = ?";
        String[] selectionArgs = {identifier, identifier};
        Cursor cursor = db.query(TABLE_USERS, new String[]{COLUMN_USERNAME}, selection, selectionArgs, null, null, null);
        if (cursor != null && cursor.moveToFirst()) {
            String username = cursor.getString(0);
            cursor.close();
            return username;
        }
        return identifier;
    }

    public Cursor getAllUsers() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_USERS + " WHERE " + COLUMN_ROLE + " != 'admin'", null);
    }

    public Cursor getUserDetails(String identifier) {
        SQLiteDatabase db = this.getReadableDatabase();
        String selection = COLUMN_USERNAME + " = ? OR " + COLUMN_PHONE + " = ?";
        String[] selectionArgs = {identifier, identifier};
        return db.query(TABLE_USERS, null, selection, selectionArgs, null, null, null);
    }

    public double getTotalRevenue() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT SUM(" + COLUMN_PRICE + ") FROM " + TABLE_ORDERS, null);
        double total = 0;
        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0);
        }
        cursor.close();
        return total;
    }

    public int getOrderCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_ORDERS, null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    public int getActiveOrderCountForUser(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT COUNT(*) FROM " + TABLE_ORDERS + " WHERE " + COLUMN_ORDER_USER + " = ? AND (" + COLUMN_STATUS + " NOT LIKE ? AND " + COLUMN_STATUS + " NOT LIKE ?)";
        Cursor cursor = db.rawQuery(query, new String[]{username, "%Delivered%", "%Rejected%"});
        int count = 0;
        if (cursor.moveToFirst()) count = cursor.getInt(0);
        cursor.close();
        return count;
    }

    public int getCountByStatus(String status) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_ORDERS + " WHERE " + COLUMN_STATUS + " LIKE ?", new String[]{"%" + status + "%"});
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    public int getCustomerCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_USERS + " WHERE " + COLUMN_ROLE + " != 'admin'", null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    // --- NOTIFICATION METHODS ---

    public void addNotification(String title, String message, String time) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NOTIF_TITLE, title);
        values.put(COLUMN_NOTIF_MESSAGE, message);
        values.put(COLUMN_NOTIF_TIME, time);
        db.insert(TABLE_NOTIFICATIONS, null, values);
    }

    public Cursor getAllNotifications() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_NOTIFICATIONS + " ORDER BY " + COLUMN_NOTIF_ID + " DESC", null);
    }

    public int getUnreadNotificationCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_NOTIFICATIONS + " WHERE " + COLUMN_NOTIF_READ + " = 0", null);
        int count = 0;
        if (cursor.moveToFirst()) count = cursor.getInt(0);
        cursor.close();
        return count;
    }

    public void markNotificationsAsRead() {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NOTIF_READ, 1);
        db.update(TABLE_NOTIFICATIONS, values, null, null);
    }

    // --- MESSAGE METHODS ---

    public void sendMessage(String sender, String receiver, String text, String time) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_MSG_SENDER, sender);
        values.put(COLUMN_MSG_RECEIVER, receiver);
        values.put(COLUMN_MSG_TEXT, text);
        values.put(COLUMN_MSG_TIME, time);
        values.put(COLUMN_MSG_READ, 0);
        db.insert(TABLE_MESSAGES, null, values);
    }

    public Cursor getMessagesForUser(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_MESSAGES + " WHERE " + COLUMN_MSG_RECEIVER + " = ? OR " + COLUMN_MSG_SENDER + " = ? ORDER BY " + COLUMN_MSG_ID + " ASC", new String[]{username, username});
    }

    public Cursor getConversation(String user1, String user2) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_MESSAGES + " WHERE " +
                "((" + COLUMN_MSG_SENDER + " = ? AND " + COLUMN_MSG_RECEIVER + " = ?) OR " +
                "(" + COLUMN_MSG_SENDER + " = ? AND " + COLUMN_MSG_RECEIVER + " = ?)) " +
                "ORDER BY " + COLUMN_MSG_ID + " ASC";
        return db.rawQuery(query, new String[]{user1, user2, user2, user1});
    }

    public int getUnreadMessageCount(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_MESSAGES + " WHERE " + COLUMN_MSG_RECEIVER + " = ? AND " + COLUMN_MSG_READ + " = 0", new String[]{username});
        int count = 0;
        if (cursor.moveToFirst()) count = cursor.getInt(0);
        cursor.close();
        return count;
    }

    public void markMessagesAsRead(String username) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_MSG_READ, 1);
        db.update(TABLE_MESSAGES, values, COLUMN_MSG_RECEIVER + " = ?", new String[]{username});
    }

    // --- HELPER METHODS ---

    private String getCurrentDate() {
        return new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(new java.util.Date());
    }

    public double getRevenueForDate(String date) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT SUM(" + COLUMN_PRICE + ") FROM " + TABLE_ORDERS + " WHERE " + COLUMN_ORDER_DATE + " = ?", new String[]{date});
        double total = 0;
        if (cursor.moveToFirst()) total = cursor.getDouble(0);
        cursor.close();
        return total;
    }

    public int getNewCustomersForDate(String date) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_USERS + " WHERE " + COLUMN_USER_DATE + " = ? AND " + COLUMN_ROLE + " = 'user'", new String[]{date});
        int count = 0;
        if (cursor.moveToFirst()) count = cursor.getInt(0);
        cursor.close();
        return count;
    }
}
