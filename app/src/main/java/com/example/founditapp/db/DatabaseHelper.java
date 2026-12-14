package com.example.founditapp.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import com.example.founditapp.util.PasswordUtils;
import java.util.Locale;
import com.example.founditapp.models.Item;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "foundit.db";
    private static final int DB_VERSION = 5;
    public static final String TABLE_ITEMS = "items";
    public static final String COL_ID = "id";
    public static final String COL_NAME = "name";
    public static final String COL_DESCRIPTION = "description";
    public static final String COL_CATEGORY = "category";
    public static final String COL_DATE = "date";
    public static final String COL_LOCATION = "location";
    public static final String COL_LATITUDE = "latitude";
    public static final String COL_LONGITUDE = "longitude";
    public static final String COL_TYPE = "type";
    public static final String COL_PHOTO = "photo";
    public static final String COL_RETURNED = "returned";
    public static final String COL_OWNER = "owner";
    public static final String TABLE_USERS = "users";
    public static final String COL_USER_ID = "id";
    public static final String COL_USER_NAME = "name";
    public static final String COL_USER_EMAIL = "email";
    public static final String COL_USER_SALT = "salt";
    public static final String COL_USER_HASH = "password_hash";
    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }
    private DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_ITEMS + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_NAME + " TEXT NOT NULL, "
                + COL_DESCRIPTION + " TEXT, "
                + COL_CATEGORY + " TEXT, "
                + COL_DATE + " TEXT, "
                + COL_LOCATION + " TEXT, "
                + COL_LATITUDE + " REAL, "
                + COL_LONGITUDE + " REAL, "
                + COL_TYPE + " TEXT NOT NULL, "
                + COL_PHOTO + " TEXT, "
                + COL_RETURNED + " INTEGER DEFAULT 0, "
                + COL_OWNER + " TEXT)");
        seedData(db);
        createUsersTable(db);
    }

    private void seedData(SQLiteDatabase db) {
        insertSeed(db, "Black wallet", "Leather wallet with cards", "Wallet",
                "2026-11-20", "Skopje, City Park", 42.0000, 21.4160, "lost");
        insertSeed(db, "House keys", "Three keys on a red keychain", "Keys",
                "2026-11-19", "Skopje, Debar Maalo", 41.9950, 21.4100, "lost");
        insertSeed(db, "iPhone 13", "Blue case, cracked corner", "Phone",
                "2026-11-18", "Skopje, Ramstore Mall", 41.9880, 21.4700, "lost");
        insertSeed(db, "Backpack", "Grey backpack with laptop", "Bag",
                "2026-11-17", "Skopje, FINKI", 42.0045, 21.4073, "lost");
        insertSeed(db, "Glasses", "Black frame glasses", "Accessories",
                "2026-11-16", "Skopje, Bus stop Centar", 41.9965, 21.4280, "lost");
        insertSeed(db, "ID card", "Personal ID card", "Documents",
                "2026-11-15", "Skopje, Vero", 41.9920, 21.4370, "lost");

        insertSeed(db, "Umbrella", "Black umbrella", "Accessories",
                "2026-11-20", "Skopje, Bus stop Karpos", 42.0020, 21.4000, "found");
        insertSeed(db, "Wallet", "Brown wallet, no cash", "Wallet",
                "2026-11-19", "Skopje, Old Bazaar", 41.9975, 21.4360, "found");
        insertSeed(db, "Car key", "Toyota key with remote", "Keys",
                "2026-11-18", "Skopje, GTC", 41.9930, 21.4240, "found");
        insertSeed(db, "Headphones", "White wireless headphones", "Electronics",
                "2026-11-17", "Skopje, Kale", 42.0000, 21.4390, "found");
        insertSeed(db, "Notebook", "Blue notebook with notes", "Documents",
                "2026-11-16", "Skopje, University campus", 42.0040, 21.4080, "found");
        insertSeed(db, "Scarf", "Red wool scarf", "Clothing",
                "2026-11-15", "Skopje, Kvadrat", 41.9900, 21.4330, "found");
    }

    private void insertSeed(SQLiteDatabase db, String name, String description,
                            String category, String date, String location,
                            double latitude, double longitude, String type) {
        ContentValues values = new ContentValues();
        values.put(COL_NAME, name);
        values.put(COL_DESCRIPTION, description);
        values.put(COL_CATEGORY, category);
        values.put(COL_DATE, date);
        values.put(COL_LOCATION, location);
        values.put(COL_LATITUDE, latitude);
        values.put(COL_LONGITUDE, longitude);
        values.put(COL_TYPE, type);
        values.put(COL_RETURNED, 0);
        values.put(COL_OWNER, "demo@foundit.com");
        db.insert(TABLE_ITEMS, null, values);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        createUsersTable(db);
    }


    public long insertItem(Item item) {
        return getWritableDatabase().insert(TABLE_ITEMS, null, toValues(item));
    }

    public List<Item> getLatestItemsByType(String type, int limit) {
        return queryItems(COL_TYPE + " = ?", new String[]{type}, String.valueOf(limit));
    }

    public Item getItemById(int id) {
        List<Item> result = queryItems(COL_ID + " = ?", new String[]{String.valueOf(id)}, "1");
        return result.isEmpty() ? null : result.get(0);
    }
    public List<Item> getAllItems() {
        return queryItems(null, null, null);
    }
    public List<Item> getItemsByOwner(String ownerEmail) {
        return queryItems(COL_OWNER + " = ?", new String[]{ownerEmail}, null);
    }
    public List<Item> searchItems(String type, String query, String category,
                                  String location, String dateFrom, String dateTo) {
        StringBuilder where = new StringBuilder(COL_TYPE + " = ?");
        List<String> args = new ArrayList<>();
        args.add(type);

        if (query != null && !query.isEmpty()) {
            where.append(" AND (" + COL_NAME + " LIKE ? OR " + COL_DESCRIPTION + " LIKE ? OR "
                    + COL_CATEGORY + " LIKE ? OR " + COL_LOCATION + " LIKE ?)");
            String like = "%" + query + "%";
            for (int i = 0; i < 4; i++) {
                args.add(like);
            }
        }
        if (category != null && !category.isEmpty()) {
            where.append(" AND " + COL_CATEGORY + " = ?");
            args.add(category);
        }
        if (location != null && !location.isEmpty()) {
            where.append(" AND " + COL_LOCATION + " LIKE ?");
            args.add("%" + location + "%");
        }
        if (dateFrom != null && !dateFrom.isEmpty()) {
            where.append(" AND " + COL_DATE + " >= ?");
            args.add(dateFrom);
        }
        if (dateTo != null && !dateTo.isEmpty()) {
            where.append(" AND " + COL_DATE + " <= ?");
            args.add(dateTo);
        }

        return queryItems(where.toString(), args.toArray(new String[0]), null);
    }

    public int updateItem(Item item, String ownerEmail) {
        return getWritableDatabase().update(TABLE_ITEMS, toValues(item),
                COL_ID + " = ? AND " + COL_OWNER + " = ?",
                new String[]{String.valueOf(item.getId()), ownerEmail});
    }

    public int deleteItem(int id, String ownerEmail) {
        return getWritableDatabase().delete(TABLE_ITEMS,
                COL_ID + " = ? AND " + COL_OWNER + " = ?",
                new String[]{String.valueOf(id), ownerEmail});
    }

    private List<Item> queryItems(String selection, String[] args, String limit) {
        List<Item> items = new ArrayList<>();
        try (Cursor cursor = getReadableDatabase().query(
                TABLE_ITEMS, null, selection, args, null, null, COL_ID + " DESC", limit)) {
            while (cursor.moveToNext()) {
                items.add(cursorToItem(cursor));
            }
        }
        return items;
    }

    private ContentValues toValues(Item item) {
        ContentValues values = new ContentValues();
        values.put(COL_NAME, item.getName());
        values.put(COL_DESCRIPTION, item.getDescription());
        values.put(COL_CATEGORY, item.getCategory());
        values.put(COL_DATE, item.getDate());
        values.put(COL_LOCATION, item.getLocation());
        values.put(COL_LATITUDE, item.getLatitude());
        values.put(COL_LONGITUDE, item.getLongitude());
        values.put(COL_TYPE, item.getType());
        values.put(COL_PHOTO, item.getPhoto());
        values.put(COL_RETURNED, item.isReturned() ? 1 : 0);
        values.put(COL_OWNER, item.getOwner());
        return values;
    }

    private Item cursorToItem(Cursor c) {
        return new Item(
                c.getInt(c.getColumnIndexOrThrow(COL_ID)),
                c.getString(c.getColumnIndexOrThrow(COL_NAME)),
                c.getString(c.getColumnIndexOrThrow(COL_DESCRIPTION)),
                c.getString(c.getColumnIndexOrThrow(COL_CATEGORY)),
                c.getString(c.getColumnIndexOrThrow(COL_DATE)),
                c.getString(c.getColumnIndexOrThrow(COL_LOCATION)),
                c.getDouble(c.getColumnIndexOrThrow(COL_LATITUDE)),
                c.getDouble(c.getColumnIndexOrThrow(COL_LONGITUDE)),
                c.getString(c.getColumnIndexOrThrow(COL_TYPE)),
                c.getString(c.getColumnIndexOrThrow(COL_PHOTO)),
                c.getInt(c.getColumnIndexOrThrow(COL_RETURNED)) == 1,
                c.getString(c.getColumnIndexOrThrow(COL_OWNER)));
    }
    private void createUsersTable(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_USERS + " ("
                + COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_USER_NAME + " TEXT NOT NULL, "
                + COL_USER_EMAIL + " TEXT NOT NULL UNIQUE, "
                + COL_USER_SALT + " TEXT NOT NULL, "
                + COL_USER_HASH + " TEXT NOT NULL)");
    }

    private String normalize(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }

    public boolean emailExists(String email) {
        try (Cursor cursor = getReadableDatabase().query(TABLE_USERS,
                new String[]{COL_USER_ID}, COL_USER_EMAIL + " = ?",
                new String[]{normalize(email)}, null, null, null, "1")) {
            return cursor.moveToFirst();
        }
    }

    public boolean registerUser(String name, String email, String password) {
        String normalized = normalize(email);
        if (emailExists(normalized)) {
            return false;
        }
        String salt = PasswordUtils.generateSalt();

        ContentValues values = new ContentValues();
        values.put(COL_USER_NAME, name.trim());
        values.put(COL_USER_EMAIL, normalized);
        values.put(COL_USER_SALT, salt);
        values.put(COL_USER_HASH, PasswordUtils.hash(password, salt));

        return getWritableDatabase().insert(TABLE_USERS, null, values) != -1;
    }

    public String authenticate(String email, String password) {
        try (Cursor cursor = getReadableDatabase().query(TABLE_USERS,
                new String[]{COL_USER_NAME, COL_USER_SALT, COL_USER_HASH},
                COL_USER_EMAIL + " = ?", new String[]{normalize(email)},
                null, null, null, "1")) {
            if (!cursor.moveToFirst()) {
                return null;
            }
            String name = cursor.getString(0);
            String salt = cursor.getString(1);
            String hash = cursor.getString(2);
            return PasswordUtils.verify(password, salt, hash) ? name : null;
        }
    }
}