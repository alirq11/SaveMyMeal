
/*
 * Projet : SaveMyMeal
 * Fichier : DatabaseHelper.java
 * Description : Création et gestion de la base SQLite
 * Responsables :
 * - Abdelali Raqioui
 * - Salah Eddine Toubi
 */

package ma.emsi.savemymeal;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteConstraintException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "savemymeal.db";
    private static final int DATABASE_VERSION = 4;

    private static final String TABLE_OFFERS = "offers";
    private static final String TABLE_ORDERS = "orders";
    private static final String TABLE_CLIENTS = "clients";
    private static final String TABLE_RESTAURANTS = "restaurants";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // ==========================================
    // 1. CREATION DE LA BASE DE DONNEES
    // ==========================================

    @Override
    public void onCreate(SQLiteDatabase db) {

        db.execSQL(
                "CREATE TABLE offers (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "restaurant TEXT NOT NULL, " +
                        "meal TEXT NOT NULL, " +
                        "restaurant_id INTEGER, " +
                        "old_price INTEGER NOT NULL, " +
                        "new_price INTEGER NOT NULL)"
        );

        db.execSQL(
                "CREATE TABLE orders (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "customer_name TEXT NOT NULL, " +
                        "phone TEXT NOT NULL, " +
                        "offer_text TEXT NOT NULL, " +
                        "client_email TEXT, " +
                        "quantity INTEGER NOT NULL, " +
                        "created_at TEXT DEFAULT CURRENT_TIMESTAMP)"
        );

        creerTableClients(db);
        creerTableRestaurants(db);

        // Offres de demonstration
        ajouterOffre(db, "Restaurant Atlas", "Couscous", 35, 18);
        ajouterOffre(db, "Snack Medina", "Sandwich", 30, 15);
        ajouterOffre(db, "Pizzeria Amal", "Pizza", 50, 25);

        // Compte client de demonstration
        ajouterClientDemo(db);
    }

    // ==========================================
    // 2. TABLE CLIENTS
    // ==========================================

    private void creerTableClients(SQLiteDatabase db) {

        db.execSQL(
                "CREATE TABLE IF NOT EXISTS clients (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "full_name TEXT NOT NULL, " +
                        "email TEXT NOT NULL UNIQUE, " +
                        "password TEXT NOT NULL, " +
                        "role TEXT NOT NULL)"
        );
    }

    private void ajouterClientDemo(SQLiteDatabase db) {

        ContentValues values = new ContentValues();

        values.put("full_name", "Client SaveMyMeal");
        values.put("email", "client@savemymeal.ma");
        values.put("password", "Client123!");
        values.put("role", "CLIENT");

        db.insertWithOnConflict(
                TABLE_CLIENTS,
                null,
                values,
                SQLiteDatabase.CONFLICT_IGNORE
        );
    }

    public long creerCompteClient(
            String fullName,
            String email,
            String password
    ) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("full_name", fullName);
        values.put("email", email);
        values.put("password", password);
        values.put("role", "CLIENT");

        try {
            return db.insertOrThrow(TABLE_CLIENTS, null, values);
        } catch (SQLiteConstraintException e) {
            return -1;
        }
    }

    public boolean authentifierClient(
            String email,
            String password
    ) {

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT id FROM " + TABLE_CLIENTS +
                        " WHERE email = ? AND password = ? AND role = ?",
                new String[]{email, password, "CLIENT"}
        );

        try {
            return cursor.moveToFirst();
        } finally {
            cursor.close();
        }
    }

    // ==========================================
    // 3. TABLE RESTAURANTS
    // ==========================================

    private void creerTableRestaurants(SQLiteDatabase db) {

        db.execSQL(
                "CREATE TABLE IF NOT EXISTS restaurants (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "name TEXT NOT NULL, " +
                        "email TEXT NOT NULL UNIQUE, " +
                        "password TEXT NOT NULL)"
        );
    }

    public long creerCompteRestaurant(
            String name,
            String email,
            String password
    ) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("name", name);
        values.put("email", email);
        values.put("password", password);

        try {
            return db.insertOrThrow(
                    TABLE_RESTAURANTS,
                    null,
                    values
            );
        } catch (SQLiteConstraintException e) {
            return -1;
        }
    }

    public boolean authentifierRestaurant(
            String email,
            String password
    ) {

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT id FROM " + TABLE_RESTAURANTS +
                        " WHERE email = ? AND password = ?",
                new String[]{email, password}
        );

        try {
            return cursor.moveToFirst();
        } finally {
            cursor.close();
        }
    }

    // ==========================================
    // 4. GESTION DES OFFRES
    // ==========================================

    private void ajouterOffre(
            SQLiteDatabase db,
            String restaurant,
            String meal,
            int oldPrice,
            int newPrice
    ) {

        ContentValues values = new ContentValues();

        values.put("restaurant", restaurant);
        values.put("meal", meal);
        values.put("old_price", oldPrice);
        values.put("new_price", newPrice);

        db.insert(TABLE_OFFERS, null, values);
    }

    public long ajouterOffreRestaurant(
            int restaurantId,
            String restaurantName,
            String meal,
            int oldPrice,
            int newPrice
    ) {

        if (restaurantId <= 0 ||
                restaurantName == null ||
                meal == null ||
                restaurantName.trim().isEmpty() ||
                meal.trim().isEmpty() ||
                oldPrice <= 0 ||
                newPrice <= 0 ||
                newPrice >= oldPrice) {

            return -1;
        }

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("restaurant", restaurantName);
        values.put("meal", meal);
        values.put("restaurant_id", restaurantId);
        values.put("old_price", oldPrice);
        values.put("new_price", newPrice);

        return db.insert(TABLE_OFFERS, null, values);
    }

    public ArrayList<String> getAllOffers() {

        ArrayList<String> offers = new ArrayList<>();

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.query(
                TABLE_OFFERS,
                new String[]{
                        "restaurant",
                        "meal",
                        "old_price",
                        "new_price"
                },
                null,
                null,
                null,
                null,
                "id ASC"
        );

        try {
            while (cursor.moveToNext()) {

                String restaurant = cursor.getString(0);
                String meal = cursor.getString(1);
                int oldPrice = cursor.getInt(2);
                int newPrice = cursor.getInt(3);

                offers.add(
                        restaurant + " — " + meal + " — " +
                                oldPrice + " DH → " + newPrice + " DH"
                );
            }
        } finally {
            cursor.close();
        }

        return offers;
    }

    public ArrayList<String> getOffersForRestaurant(int restaurantId) {

        ArrayList<String> offers = new ArrayList<>();

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.query(
                TABLE_OFFERS,
                new String[]{
                        "id",
                        "restaurant",
                        "meal",
                        "old_price",
                        "new_price"
                },
                "restaurant_id = ?",
                new String[]{String.valueOf(restaurantId)},
                null,
                null,
                "id DESC"
        );

        try {
            while (cursor.moveToNext()) {

                int id = cursor.getInt(0);
                String restaurant = cursor.getString(1);
                String meal = cursor.getString(2);
                int oldPrice = cursor.getInt(3);
                int newPrice = cursor.getInt(4);

                offers.add(
                        "Offre #" + id + "\n" +
                                restaurant + " — " + meal + "\n" +
                                oldPrice + " DH → " + newPrice + " DH"
                );
            }
        } finally {
            cursor.close();
        }

        return offers;
    }

    // ==========================================
    // 5. GESTION DES COMMANDES
    // ==========================================

    public long insertOrder(
            String customerName,
            String phone,
            String offerText,
            String clientEmail,
            int quantity
    ) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("customer_name", customerName);
        values.put("phone", phone);
        values.put("offer_text", offerText);
        values.put("client_email", clientEmail);
        values.put("quantity", quantity);

        return db.insert(TABLE_ORDERS, null, values);
    }

    public ArrayList<String> getOrdersForClient(String email) {

        ArrayList<String> orders = new ArrayList<>();

        if (email == null) {
            return orders;
        }

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT id, offer_text, quantity, created_at " +
                        "FROM " + TABLE_ORDERS +
                        " WHERE client_email = ? ORDER BY id DESC",
                new String[]{email}
        );

        try {
            while (cursor.moveToNext()) {

                int id = cursor.getInt(0);
                String offer = cursor.getString(1);
                int quantity = cursor.getInt(2);

                String date = cursor.isNull(3)
                        ? "Date inconnue"
                        : cursor.getString(3);

                orders.add(
                        "Commande #" + id +
                                "\n" + offer +
                                "\nQuantité : " + quantity +
                                "\nDate : " + date
                );
            }
        } finally {
            cursor.close();
        }

        return orders;
    }

    // ==========================================
    // 6. MIGRATION DE LA BASE DE DONNEES
    // ==========================================


    public int getRestaurantIdByEmail(String email) {

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT id FROM restaurants WHERE email = ?",
                new String[]{email}
        );

        try {
            if (cursor.moveToFirst()) {
                return cursor.getInt(0);
            }

            return -1;

        } finally {
            cursor.close();
        }
    }

    public String getRestaurantNameByEmail(String email) {

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT name FROM restaurants WHERE email = ?",
                new String[]{email}
        );

        try {
            if (cursor.moveToFirst()) {
                return cursor.getString(0);
            }

            return null;

        } finally {
            cursor.close();
        }
    }


    @Override
    public void onUpgrade(
            SQLiteDatabase db,
            int oldVersion,
            int newVersion
    ) {

        if (oldVersion < 2) {
            creerTableClients(db);
            ajouterClientDemo(db);
        }

        if (oldVersion < 3) {
            db.execSQL(
                    "ALTER TABLE orders ADD COLUMN client_email TEXT"
            );
        }

        if (oldVersion < 4) {

            creerTableRestaurants(db);

            db.execSQL(
                    "ALTER TABLE offers ADD COLUMN restaurant_id INTEGER"
            );
        }
    }
}
