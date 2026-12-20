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
    private static final int DATABASE_VERSION = 7;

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
                        "new_price INTEGER NOT NULL, " +
                        "stock INTEGER NOT NULL DEFAULT 10)"
        );

        db.execSQL(
                "CREATE TABLE orders (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "customer_name TEXT NOT NULL, " +
                        "phone TEXT NOT NULL, " +
                        "offer_text TEXT NOT NULL, " +
                        "client_email TEXT, " +
                        "quantity INTEGER NOT NULL, " +
                        "created_at TEXT DEFAULT CURRENT_TIMESTAMP, " +
                        "offer_id INTEGER, " +
                        "status TEXT NOT NULL DEFAULT 'EN_ATTENTE')"
        );

        creerTableClients(db);
        creerTableRestaurants(db);

        ajouterOffre(db, "Restaurant Atlas", "Couscous", 35, 18);
        ajouterOffre(db, "Snack Medina", "Sandwich", 30, 15);
        ajouterOffre(db, "Pizzeria Amal", "Pizza", 50, 25);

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

    public boolean authentifierClient(String email, String password) {

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT id FROM clients WHERE email = ? AND password = ? AND role = ?",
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
            return db.insertOrThrow(TABLE_RESTAURANTS, null, values);
        } catch (SQLiteConstraintException e) {
            return -1;
        }
    }

    public boolean authentifierRestaurant(String email, String password) {

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT id FROM restaurants WHERE email = ? AND password = ?",
                new String[]{email, password}
        );

        try {
            return cursor.moveToFirst();
        } finally {
            cursor.close();
        }
    }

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
        values.put("stock", 10);

        db.insert(TABLE_OFFERS, null, values);
    }

    public long ajouterOffreRestaurant(
            int restaurantId,
            String restaurantName,
            String meal,
            int oldPrice,
            int newPrice
    ) {
        return ajouterOffreRestaurant(
                restaurantId,
                restaurantName,
                meal,
                oldPrice,
                newPrice,
                10
        );
    }

    public long ajouterOffreRestaurant(
            int restaurantId,
            String restaurantName,
            String meal,
            int oldPrice,
            int newPrice,
            int stock
    ) {

        if (restaurantId <= 0 ||
                restaurantName == null ||
                meal == null ||
                restaurantName.trim().isEmpty() ||
                meal.trim().isEmpty() ||
                oldPrice <= 0 ||
                newPrice <= 0 ||
                newPrice >= oldPrice ||
                stock < 0) {
            return -1;
        }

        ContentValues values = new ContentValues();

        values.put("restaurant", restaurantName);
        values.put("meal", meal.trim());
        values.put("restaurant_id", restaurantId);
        values.put("old_price", oldPrice);
        values.put("new_price", newPrice);
        values.put("stock", stock);

        return getWritableDatabase().insert(TABLE_OFFERS, null, values);
    }

    public ArrayList<String> getAllOffers() {

        ArrayList<String> offers = new ArrayList<>();

        Cursor cursor = getReadableDatabase().query(
                TABLE_OFFERS,
                new String[]{
                        "restaurant",
                        "meal",
                        "old_price",
                        "new_price",
                        "stock"
                },
                "stock > 0",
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
                int stock = cursor.getInt(4);

                offers.add(
                        restaurant + " — " + meal + " — " +
                                oldPrice + " DH → " + newPrice + " DH" +
                                "\nStock disponible : " + stock
                );
            }
        } finally {
            cursor.close();
        }

        return offers;
    }

    public ArrayList<String> getOffersForRestaurant(int restaurantId) {

        ArrayList<String> offers = new ArrayList<>();

        Cursor cursor = getReadableDatabase().query(
                TABLE_OFFERS,
                new String[]{
                        "id",
                        "restaurant",
                        "meal",
                        "old_price",
                        "new_price",
                        "stock"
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
                int stock = cursor.getInt(5);

                offers.add(
                        "Offre #" + id + "\n" +
                                restaurant + " — " + meal + "\n" +
                                oldPrice + " DH → " + newPrice + " DH\n" +
                                "Stock disponible : " + stock
                );
            }
        } finally {
            cursor.close();
        }

        return offers;
    }

    // ==========================================
    // 5. GESTION DU STOCK
    // ==========================================

    public int getOfferStock(int offerId) {

        Cursor cursor = getReadableDatabase().query(
                TABLE_OFFERS,
                new String[]{"stock"},
                "id = ?",
                new String[]{String.valueOf(offerId)},
                null,
                null,
                null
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

    public boolean updateOfferStock(int offerId, int stock) {

        if (offerId <= 0 || stock < 0) {
            return false;
        }

        ContentValues values = new ContentValues();
        values.put("stock", stock);

        int result = getWritableDatabase().update(
                TABLE_OFFERS,
                values,
                "id = ?",
                new String[]{String.valueOf(offerId)}
        );

        return result > 0;
    }
    // ==========================================
    // 6. GESTION DES COMMANDES
    // ==========================================

    public long insertOrder(
            String customerName,
            String phone,
            String offerText,
            String clientEmail,
            int quantity
    ) {

        return insertOrder(
                customerName,
                phone,
                offerText,
                clientEmail,
                quantity,
                -1
        );
    }

    public long insertOrder(
            String customerName,
            String phone,
            String offerText,
            String clientEmail,
            int quantity,
            int offerId
    ) {

        if (customerName == null ||
                phone == null ||
                offerText == null ||
                quantity <= 0) {
            return -1;
        }

        SQLiteDatabase db = getWritableDatabase();

        db.beginTransaction();

        try {

            // Vérifier et diminuer le stock
            if (offerId > 0) {

                int stock = getOfferStock(offerId);

                if (stock < quantity || stock < 0) {
                    return -1;
                }

                ContentValues stockValues = new ContentValues();
                stockValues.put("stock", stock - quantity);

                int updated = db.update(
                        TABLE_OFFERS,
                        stockValues,
                        "id = ? AND stock >= ?",
                        new String[]{
                                String.valueOf(offerId),
                                String.valueOf(quantity)
                        }
                );

                if (updated == 0) {
                    return -1;
                }
            }

            ContentValues values = new ContentValues();

            values.put("customer_name", customerName);
            values.put("phone", phone);
            values.put("offer_text", offerText);
            values.put("client_email", clientEmail);
            values.put("quantity", quantity);
            values.put("status", "EN_ATTENTE");

            if (offerId > 0) {
                values.put("offer_id", offerId);
            }

            long result = db.insert(TABLE_ORDERS, null, values);

            if (result == -1) {
                return -1;
            }

            db.setTransactionSuccessful();

            return result;

        } finally {
            db.endTransaction();
        }
    }

    public ArrayList<String> getOrdersForClient(String email) {

        ArrayList<String> orders = new ArrayList<>();

        if (email == null) {
            return orders;
        }

        Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT id, offer_text, quantity, created_at, status " +
                        "FROM orders WHERE client_email = ? ORDER BY id DESC",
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

                String status = cursor.getString(4);

                orders.add(
                        "Commande #" + id +
                                "\n" + offer +
                                "\nQuantité : " + quantity +
                                "\nStatut : " + status +
                                "\nDate : " + date
                );
            }
        } finally {
            cursor.close();
        }

        return orders;
    }

    public ArrayList<String> getOrdersForRestaurant(int restaurantId) {

        ArrayList<String> orders = new ArrayList<>();

        Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT o.id, o.customer_name, o.phone, " +
                        "o.offer_text, o.quantity, o.created_at, o.status " +
                        "FROM orders o " +
                        "INNER JOIN offers f ON o.offer_id = f.id " +
                        "WHERE f.restaurant_id = ? " +
                        "ORDER BY o.id DESC",
                new String[]{String.valueOf(restaurantId)}
        );

        try {
            while (cursor.moveToNext()) {

                int id = cursor.getInt(0);
                String customer = cursor.getString(1);
                String phone = cursor.getString(2);
                String offer = cursor.getString(3);
                int quantity = cursor.getInt(4);
                String date = cursor.getString(5);
                String status = cursor.getString(6);

                orders.add(
                        "Commande #" + id +
                                "\nClient : " + customer +
                                "\nTéléphone : " + phone +
                                "\nOffre : " + offer +
                                "\nQuantité : " + quantity +
                                "\nStatut : " + status +
                                "\nDate : " + date
                );
            }
        } finally {
            cursor.close();
        }

        return orders;
    }

    // ==========================================
    // MODIFIER LE STATUT D'UNE COMMANDE
    // ==========================================

    public boolean updateOrderStatus(int orderId, String status) {

        if (orderId <= 0 || status == null) {
            return false;
        }

        if (!status.equals("EN_ATTENTE") &&
                !status.equals("ACCEPTEE") &&
                !status.equals("REFUSEE") &&
                !status.equals("RECUPEREE")) {
            return false;
        }

        // Refus : restaurer le stock automatiquement
        if (status.equals("REFUSEE")) {
            return refuserCommande(orderId);
        }

        ContentValues values = new ContentValues();
        values.put("status", status);

        int result = getWritableDatabase().update(
                TABLE_ORDERS,
                values,
                "id = ? AND status = 'EN_ATTENTE'",
                new String[]{String.valueOf(orderId)}
        );

        return result > 0;
    }

    // ==========================================
    // REFUSER COMMANDE ET RESTAURER LE STOCK
    // ==========================================

    private boolean refuserCommande(int orderId) {

        SQLiteDatabase db = getWritableDatabase();

        db.beginTransaction();

        try {

            int offerId;
            int quantity;

            Cursor cursor = db.rawQuery(
                    "SELECT offer_id, quantity, status " +
                            "FROM orders WHERE id = ?",
                    new String[]{String.valueOf(orderId)}
            );

            try {

                if (!cursor.moveToFirst()) {
                    return false;
                }

                String currentStatus = cursor.getString(2);

                // Eviter la restauration multiple
                if (!"EN_ATTENTE".equals(currentStatus)) {
                    return false;
                }

                offerId = cursor.isNull(0)
                        ? -1
                        : cursor.getInt(0);

                quantity = cursor.getInt(1);

            } finally {
                cursor.close();
            }

            // Restaurer le stock si l'offre existe
            if (offerId > 0) {

                Cursor offerCursor = db.rawQuery(
                        "SELECT id FROM offers WHERE id = ?",
                        new String[]{String.valueOf(offerId)}
                );

                try {
                    if (!offerCursor.moveToFirst()) {
                        return false;
                    }
                } finally {
                    offerCursor.close();
                }

                db.execSQL(
                        "UPDATE offers SET stock = stock + ? WHERE id = ?",
                        new Object[]{quantity, offerId}
                );
            }

            // Changer le statut de la commande
            ContentValues orderValues = new ContentValues();
            orderValues.put("status", "REFUSEE");

            int updatedOrder = db.update(
                    TABLE_ORDERS,
                    orderValues,
                    "id = ? AND status = 'EN_ATTENTE'",
                    new String[]{String.valueOf(orderId)}
            );

            if (updatedOrder == 0) {
                return false;
            }

            db.setTransactionSuccessful();

            return true;

        } finally {
            db.endTransaction();
        }
    }
    // ==========================================
    // 7. MODIFIER ET SUPPRIMER UNE OFFRE
    // ==========================================

    public String[] getOfferDetails(int offerId, int restaurantId) {

        Cursor cursor = getReadableDatabase().query(
                TABLE_OFFERS,
                new String[]{
                        "meal",
                        "old_price",
                        "new_price",
                        "stock"
                },
                "id = ? AND restaurant_id = ?",
                new String[]{
                        String.valueOf(offerId),
                        String.valueOf(restaurantId)
                },
                null,
                null,
                null
        );

        try {
            if (cursor.moveToFirst()) {
                return new String[]{
                        cursor.getString(0),
                        String.valueOf(cursor.getInt(1)),
                        String.valueOf(cursor.getInt(2)),
                        String.valueOf(cursor.getInt(3))
                };
            }

            return null;

        } finally {
            cursor.close();
        }
    }

    public boolean updateOffer(
            int offerId,
            int restaurantId,
            String meal,
            int oldPrice,
            int newPrice
    ) {

        String[] details = getOfferDetails(offerId, restaurantId);

        if (details == null) {
            return false;
        }

        return updateOffer(
                offerId,
                restaurantId,
                meal,
                oldPrice,
                newPrice,
                Integer.parseInt(details[3])
        );
    }

    public boolean updateOffer(
            int offerId,
            int restaurantId,
            String meal,
            int oldPrice,
            int newPrice,
            int stock
    ) {

        if (offerId <= 0 ||
                restaurantId <= 0 ||
                meal == null ||
                meal.trim().isEmpty() ||
                oldPrice <= 0 ||
                newPrice <= 0 ||
                newPrice >= oldPrice ||
                stock < 0) {
            return false;
        }

        ContentValues values = new ContentValues();

        values.put("meal", meal.trim());
        values.put("old_price", oldPrice);
        values.put("new_price", newPrice);
        values.put("stock", stock);

        int result = getWritableDatabase().update(
                TABLE_OFFERS,
                values,
                "id = ? AND restaurant_id = ?",
                new String[]{
                        String.valueOf(offerId),
                        String.valueOf(restaurantId)
                }
        );

        return result > 0;
    }

    public boolean deleteOffer(int offerId, int restaurantId) {

        if (offerId <= 0 || restaurantId <= 0) {
            return false;
        }

        SQLiteDatabase db = getWritableDatabase();

        Cursor cursor = db.query(
                TABLE_ORDERS,
                new String[]{"id"},
                "offer_id = ?",
                new String[]{String.valueOf(offerId)},
                null,
                null,
                null,
                "1"
        );

        try {
            if (cursor.moveToFirst()) {
                return false;
            }
        } finally {
            cursor.close();
        }

        int result = db.delete(
                TABLE_OFFERS,
                "id = ? AND restaurant_id = ?",
                new String[]{
                        String.valueOf(offerId),
                        String.valueOf(restaurantId)
                }
        );

        return result > 0;
    }

    // ==========================================
    // 8. MIGRATION DE LA BASE DE DONNEES
    // ==========================================

    private boolean columnExists(
            SQLiteDatabase db,
            String tableName,
            String columnName
    ) {

        Cursor cursor = db.rawQuery(
                "PRAGMA table_info(" + tableName + ")",
                null
        );

        try {
            while (cursor.moveToNext()) {

                String name = cursor.getString(
                        cursor.getColumnIndexOrThrow("name")
                );

                if (name.equals(columnName)) {
                    return true;
                }
            }

            return false;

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
            if (!columnExists(db, TABLE_ORDERS, "client_email")) {
                db.execSQL(
                        "ALTER TABLE orders ADD COLUMN client_email TEXT"
                );
            }
        }

        if (oldVersion < 4) {

            creerTableRestaurants(db);

            if (!columnExists(db, TABLE_OFFERS, "restaurant_id")) {
                db.execSQL(
                        "ALTER TABLE offers ADD COLUMN restaurant_id INTEGER"
                );
            }
        }

        if (oldVersion < 6) {

            if (!columnExists(db, TABLE_ORDERS, "offer_id")) {
                db.execSQL(
                        "ALTER TABLE orders ADD COLUMN offer_id INTEGER"
                );
            }

            if (!columnExists(db, TABLE_ORDERS, "status")) {
                db.execSQL(
                        "ALTER TABLE orders ADD COLUMN status TEXT NOT NULL DEFAULT 'EN_ATTENTE'"
                );
            }
        }

        if (oldVersion < 7) {

            if (!columnExists(db, TABLE_OFFERS, "stock")) {
                db.execSQL(
                        "ALTER TABLE offers ADD COLUMN stock INTEGER NOT NULL DEFAULT 10"
                );
            }
        }
    }

    // ==========================================
    // 9. OFFRES AVEC IDS
    // ==========================================

    public ArrayList<Offer> getAllOffersWithIds() {

        ArrayList<Offer> offers = new ArrayList<>();

        Cursor cursor = getReadableDatabase().query(
                TABLE_OFFERS,
                new String[]{
                        "id",
                        "restaurant",
                        "meal",
                        "old_price",
                        "new_price",
                        "stock"
                },
                "stock > 0",
                null,
                null,
                null,
                "id ASC"
        );

        try {
            while (cursor.moveToNext()) {

                int id = cursor.getInt(0);
                String restaurant = cursor.getString(1);
                String meal = cursor.getString(2);
                int oldPrice = cursor.getInt(3);
                int newPrice = cursor.getInt(4);
                int stock = cursor.getInt(5);

                String description =
                        restaurant + " — " + meal + " — " +
                                oldPrice + " DH → " + newPrice + " DH" +
                                "\nStock disponible : " + stock;

                offers.add(new Offer(id, description));
            }
        } finally {
            cursor.close();
        }

        return offers;
    }
}