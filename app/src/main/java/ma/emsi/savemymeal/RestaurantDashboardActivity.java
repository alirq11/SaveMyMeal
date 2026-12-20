package ma.emsi.savemymeal;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Locale;

public class RestaurantDashboardActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;

    private int restaurantId;
    private String restaurantName;
    private String restaurantEmail;

    private TextView txtWelcome;
    private TextView txtStats;
    private TextView txtOrdersCount;
    private Button btnNotifications;

    private ListView listOffers;
    private ListView listOrders;

    private ArrayAdapter<String> offersAdapter;
    private ArrayAdapter<String> ordersAdapter;

    private ArrayList<String> offers;
    private ArrayList<String> orders;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        databaseHelper = new DatabaseHelper(this);

        restaurantEmail = getIntent().getStringExtra("restaurant_email");

        if (restaurantEmail == null || restaurantEmail.trim().isEmpty()) {
            Toast.makeText(this, "Session invalide", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        restaurantId = databaseHelper.getRestaurantIdByEmail(restaurantEmail);
        restaurantName = databaseHelper.getRestaurantNameByEmail(restaurantEmail);

        if (restaurantId == -1 || restaurantName == null) {
            Toast.makeText(this, "Restaurant introuvable", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        afficherInterface();
        chargerOffres();
        chargerCommandes();
    }

    // ==========================================
    // 1. INTERFACE DASHBOARD MODERNE
    // ==========================================

    private void afficherInterface() {

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(30, 30, 30, 20);
        layout.setBackgroundColor(0xFFFFF9F2);

        LinearLayout headerLayout = new LinearLayout(this);
        headerLayout.setOrientation(LinearLayout.HORIZONTAL);

        LinearLayout titleLayout = new LinearLayout(this);
        titleLayout.setOrientation(LinearLayout.VERTICAL);

        txtWelcome = new TextView(this);
        txtWelcome.setText("👨‍🍳 Bienvenue, " + restaurantName);
        txtWelcome.setTextSize(22);
        txtWelcome.setTextColor(0xFF23823B);
        txtWelcome.setPadding(0, 5, 0, 2);

        TextView subtitle = new TextView(this);
        subtitle.setText("Dashboard Restaurant - SaveMyMeal");
        subtitle.setTextSize(13);
        subtitle.setTextColor(0xFF555555);

        titleLayout.addView(txtWelcome);
        titleLayout.addView(subtitle);

        btnNotifications = new Button(this);
        btnNotifications.setText("🔔");
        btnNotifications.setTextSize(13);
        btnNotifications.setBackgroundResource(R.drawable.bg_button_secondary);
        btnNotifications.setTextColor(0xFF23823B);

        headerLayout.addView(
                titleLayout,
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1
                )
        );
        headerLayout.addView(btnNotifications);

        txtStats = new TextView(this);
        txtStats.setPadding(24, 20, 24, 20);
        txtStats.setTextSize(13);
        txtStats.setTextColor(0xFF1A1A1A);
        txtStats.setBackgroundResource(R.drawable.bg_stats_card);

        Button btnAddOffer = new Button(this);
        btnAddOffer.setText("➕ Ajouter une offre");
        btnAddOffer.setBackgroundResource(R.drawable.bg_button_primary);
        btnAddOffer.setTextColor(0xFFFFFFFF);

        Button btnLogout = new Button(this);
        btnLogout.setText("🚪 Déconnexion");
        btnLogout.setBackgroundResource(R.drawable.bg_button_secondary);
        btnLogout.setTextColor(0xFFD32F2F);

        // Section offres
        TextView titleOffers = new TextView(this);
        titleOffers.setText("🔥 Mes offres en ligne");
        titleOffers.setTextSize(17);
        titleOffers.setTextColor(0xFF1A1A1A);
        titleOffers.setPadding(0, 12, 0, 4);

        listOffers = new ListView(this);
        listOffers.setDivider(null);
        listOffers.setDividerHeight(10);
        offers = new ArrayList<>();
        offersAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                offers
        );
        listOffers.setAdapter(offersAdapter);

        // Section commandes
        TextView titleOrders = new TextView(this);
        titleOrders.setText("📦 Commandes reçues");
        titleOrders.setTextSize(17);
        titleOrders.setTextColor(0xFF23823B);
        titleOrders.setPadding(0, 12, 0, 4);

        txtOrdersCount = new TextView(this);
        txtOrdersCount.setText("Nombre de commandes : 0");
        txtOrdersCount.setTextSize(13);
        txtOrdersCount.setTextColor(0xFF555555);

        Button btnRefreshOrders = new Button(this);
        btnRefreshOrders.setText("🔄 Actualiser les commandes");
        btnRefreshOrders.setBackgroundResource(R.drawable.bg_button_secondary);
        btnRefreshOrders.setTextColor(0xFF23823B);

        listOrders = new ListView(this);
        listOrders.setDivider(null);
        listOrders.setDividerHeight(10);
        orders = new ArrayList<>();
        ordersAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                orders
        );
        listOrders.setAdapter(ordersAdapter);

        // Assemblage
        layout.addView(headerLayout);
        layout.addView(txtStats);

        LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        btnParams.setMargins(0, 12, 0, 6);
        layout.addView(btnAddOffer, btnParams);

        layout.addView(titleOffers);

        layout.addView(
                listOffers,
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        0,
                        1
                )
        );

        layout.addView(titleOrders);
        layout.addView(txtOrdersCount);
        layout.addView(btnRefreshOrders, btnParams);

        layout.addView(
                listOrders,
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        0,
                        1
                )
        );

        layout.addView(btnLogout, btnParams);

        setContentView(layout);

        // Events
        btnNotifications.setOnClickListener(v -> {
            Intent intent = new Intent(RestaurantDashboardActivity.this, NotificationsActivity.class);
            intent.putExtra("user_email", restaurantEmail);
            startActivity(intent);
        });

        btnAddOffer.setOnClickListener(view -> afficherDialogAjout());

        listOffers.setOnItemClickListener((parent, view, position, id) -> {
            String selectedOffer = offers.get(position);
            if (selectedOffer.startsWith("Aucune offre")) return;
            afficherActionsOffre(selectedOffer);
        });

        btnRefreshOrders.setOnClickListener(view -> chargerCommandes());

        listOrders.setOnItemClickListener((parent, view, position, id) -> {
            String selectedOrder = orders.get(position);
            if (selectedOrder.startsWith("Aucune commande")) return;
            afficherActionsCommande(selectedOrder);
        });

        btnLogout.setOnClickListener(view -> {
            new AlertDialog.Builder(this)
                    .setTitle("Déconnexion")
                    .setMessage("Voulez-vous vraiment vous déconnecter ?")
                    .setPositiveButton("Oui", (dialog, which) -> finish())
                    .setNegativeButton("Annuler", null)
                    .show();
        });

        mettreAJourCompteurNotifications();
    }

    private void mettreAJourCompteurNotifications() {
        if (btnNotifications == null || restaurantEmail == null) return;
        int unread = databaseHelper.getUnreadNotificationCount(restaurantEmail);
        if (unread > 0) {
            btnNotifications.setText("🔔 (" + unread + ")");
        } else {
            btnNotifications.setText("🔔");
        }
    }

    // ==========================================
    // 2. CHARGER LES STATISTIQUES ET COMMANDES
    // ==========================================

    private void chargerStats() {
        RestaurantStats stats = databaseHelper.getRestaurantStats(restaurantId);
        String text = String.format(
                Locale.getDefault(),
                "📊 Statistiques Restaurant :\n" +
                        "• Total commandes : %d\n" +
                        "• En attente : %d | Acceptées : %d\n" +
                        "• Refusées : %d | Récupérées : %d\n" +
                        "💰 Chiffre d'affaires estimé : %.2f DH",
                stats.getTotalOrders(),
                stats.getPendingCount(),
                stats.getAcceptedCount(),
                stats.getRefusedCount(),
                stats.getRecoveredCount(),
                stats.getEstimatedRevenue()
        );
        txtStats.setText(text);
    }

    private void chargerOffres() {
        offers.clear();
        offers.addAll(databaseHelper.getOffersForRestaurant(restaurantId));

        if (offers.isEmpty()) {
            offers.add("Aucune offre pour le moment.");
        }

        offersAdapter.notifyDataSetChanged();
    }

    private void chargerCommandes() {
        orders.clear();
        orders.addAll(databaseHelper.getOrdersForRestaurant(restaurantId));

        if (orders.isEmpty()) {
            orders.add("Aucune commande reçue pour le moment.");
        }

        int count = orders.size();
        if (count == 1 && orders.get(0).startsWith("Aucune commande")) {
            count = 0;
        }

        txtOrdersCount.setText("Nombre de commandes : " + count);
        ordersAdapter.notifyDataSetChanged();

        chargerStats();
        mettreAJourCompteurNotifications();
    }

    // ==========================================
    // 3. AJOUTER UNE OFFRE AVEC STOCK ET CATEGORIE
    // ==========================================

    private void afficherDialogAjout() {

        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(40, 20, 40, 10);

        EditText editMeal = new EditText(this);
        editMeal.setHint("Nom du repas");

        EditText editCategory = new EditText(this);
        editCategory.setHint("Catégorie (ex: Marocain, Fast Food, Italien)");

        EditText editOldPrice = new EditText(this);
        editOldPrice.setHint("Ancien prix (DH)");
        editOldPrice.setInputType(InputType.TYPE_CLASS_NUMBER);

        EditText editNewPrice = new EditText(this);
        editNewPrice.setHint("Nouveau prix (DH)");
        editNewPrice.setInputType(InputType.TYPE_CLASS_NUMBER);

        EditText editStock = new EditText(this);
        editStock.setHint("Quantité disponible (Stock)");
        editStock.setInputType(InputType.TYPE_CLASS_NUMBER);

        form.addView(editMeal);
        form.addView(editCategory);
        form.addView(editOldPrice);
        form.addView(editNewPrice);
        form.addView(editStock);

        new AlertDialog.Builder(this)
                .setTitle("Ajouter une offre")
                .setView(form)
                .setPositiveButton("Ajouter", (dialog, which) -> {

                    String meal = editMeal.getText().toString().trim();
                    String category = editCategory.getText().toString().trim();
                    String oldText = editOldPrice.getText().toString().trim();
                    String newText = editNewPrice.getText().toString().trim();
                    String stockText = editStock.getText().toString().trim();

                    if (meal.isEmpty() || oldText.isEmpty() || newText.isEmpty() || stockText.isEmpty()) {
                        Toast.makeText(this, "Remplissez tous les champs obligatoires", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    try {
                        int oldPrice = Integer.parseInt(oldText);
                        int newPrice = Integer.parseInt(newText);
                        int stock = Integer.parseInt(stockText);

                        if (stock < 0) {
                            Toast.makeText(this, "Le stock doit être positif", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        long result = databaseHelper.ajouterOffreRestaurant(
                                restaurantId,
                                restaurantName,
                                meal,
                                oldPrice,
                                newPrice,
                                stock,
                                category.isEmpty() ? "Général" : category
                        );

                        if (result != -1) {
                            Toast.makeText(this, "Offre ajoutée avec succès !", Toast.LENGTH_SHORT).show();
                            chargerOffres();
                        } else {
                            Toast.makeText(this, "Vérifiez les prix et le stock", Toast.LENGTH_LONG).show();
                        }

                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Valeurs numériques invalides", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    // ==========================================
    // 4. GESTION DES OFFRES
    // ==========================================

    private void afficherActionsOffre(String offer) {

        try {
            String firstLine = offer.split("\n")[0];
            int offerId = Integer.parseInt(firstLine.replace("Offre #", "").trim());

            new AlertDialog.Builder(this)
                    .setTitle("Gestion de l'offre")
                    .setItems(
                            new String[]{"Modifier l'offre", "Supprimer l'offre"},
                            (dialog, which) -> {
                                if (which == 0) {
                                    afficherDialogModification(offerId);
                                } else {
                                    confirmerSuppression(offerId);
                                }
                            }
                    )
                    .setNegativeButton("Annuler", null)
                    .show();

        } catch (Exception e) {
            Toast.makeText(this, "Impossible de récupérer cette offre", Toast.LENGTH_SHORT).show();
        }
    }

    private void afficherDialogModification(int offerId) {

        String[] details = databaseHelper.getOfferDetails(offerId, restaurantId);
        if (details == null) {
            Toast.makeText(this, "Offre introuvable", Toast.LENGTH_SHORT).show();
            return;
        }

        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(40, 20, 40, 10);

        EditText editMeal = new EditText(this);
        editMeal.setHint("Nom du repas");
        editMeal.setText(details[0]);

        EditText editOldPrice = new EditText(this);
        editOldPrice.setHint("Ancien prix (DH)");
        editOldPrice.setInputType(InputType.TYPE_CLASS_NUMBER);
        editOldPrice.setText(details[1]);

        EditText editNewPrice = new EditText(this);
        editNewPrice.setHint("Nouveau prix (DH)");
        editNewPrice.setInputType(InputType.TYPE_CLASS_NUMBER);
        editNewPrice.setText(details[2]);

        EditText editStock = new EditText(this);
        editStock.setHint("Quantité disponible (Stock)");
        editStock.setInputType(InputType.TYPE_CLASS_NUMBER);
        editStock.setText(details[3]);

        form.addView(editMeal);
        form.addView(editOldPrice);
        form.addView(editNewPrice);
        form.addView(editStock);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Modifier l'offre")
                .setView(form)
                .setPositiveButton("Enregistrer", null)
                .setNegativeButton("Annuler", null)
                .create();

        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String meal = editMeal.getText().toString().trim();
            String oldText = editOldPrice.getText().toString().trim();
            String newText = editNewPrice.getText().toString().trim();
            String stockText = editStock.getText().toString().trim();

            if (meal.isEmpty() || oldText.isEmpty() || newText.isEmpty() || stockText.isEmpty()) {
                Toast.makeText(this, "Remplissez tous les champs", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                int oldPrice = Integer.parseInt(oldText);
                int newPrice = Integer.parseInt(newText);
                int stock = Integer.parseInt(stockText);

                boolean updated = databaseHelper.updateOffer(
                        offerId,
                        restaurantId,
                        meal,
                        oldPrice,
                        newPrice,
                        stock
                );

                if (updated) {
                    Toast.makeText(this, "Offre modifiée avec succès !", Toast.LENGTH_SHORT).show();
                    chargerOffres();
                    dialog.dismiss();
                } else {
                    Toast.makeText(this, "Erreur : prix invalides ou stock négatif", Toast.LENGTH_LONG).show();
                }

            } catch (NumberFormatException e) {
                Toast.makeText(this, "Valeurs numériques invalides", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void confirmerSuppression(int offerId) {
        new AlertDialog.Builder(this)
                .setTitle("Supprimer l'offre")
                .setMessage("Voulez-vous vraiment supprimer cette offre ?")
                .setPositiveButton("Supprimer", (dialog, which) -> {
                    boolean deleted = databaseHelper.deleteOffer(offerId, restaurantId);
                    if (deleted) {
                        Toast.makeText(this, "Offre supprimée", Toast.LENGTH_SHORT).show();
                        chargerOffres();
                    } else {
                        Toast.makeText(this, "Impossible de supprimer : cette offre est liée à une commande.", Toast.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    // ==========================================
    // 5. ACTIONS SUR UNE COMMANDE
    // ==========================================

    private void afficherActionsCommande(String order) {

        String firstLine = order.split("\n")[0];
        int orderId;

        try {
            orderId = Integer.parseInt(firstLine.replace("Commande #", "").trim());
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Commande invalide", Toast.LENGTH_SHORT).show();
            return;
        }

        String currentStatus = "EN_ATTENTE";

        for (String line : order.split("\n")) {
            if (line.startsWith("Statut : ")) {
                currentStatus = line.replace("Statut : ", "").trim();
                break;
            }
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Commande #" + orderId);
        builder.setMessage(order);

        if (currentStatus.equals("EN_ATTENTE")) {
            builder.setPositiveButton("Accepter", (dialog, which) -> modifierStatut(orderId, "ACCEPTEE"));
            builder.setNeutralButton("Refuser", (dialog, which) -> modifierStatut(orderId, "REFUSEE"));
        } else if (currentStatus.equals("ACCEPTEE")) {
            builder.setPositiveButton("Marquer comme récupérée", (dialog, which) -> modifierStatut(orderId, "RECUPEREE"));
            builder.setNeutralButton("Refuser", (dialog, which) -> modifierStatut(orderId, "REFUSEE"));
        } else {
            builder.setPositiveButton("Fermer", null);
        }

        builder.setNegativeButton("Annuler", null);
        builder.show();
    }

    // ==========================================
    // 6. MODIFIER LE STATUT D'UNE COMMANDE
    // ==========================================

    private void modifierStatut(int orderId, String status) {

        boolean updated = databaseHelper.updateOrderStatus(orderId, status);

        if (updated) {
            String offerName = databaseHelper.getOfferNameForOrder(orderId);
            String clientEmail = databaseHelper.getClientEmailForOrder(orderId);

            NotificationHelper.notifyClientOrderStatus(this, databaseHelper, clientEmail, offerName, status);

            Toast.makeText(this, "Commande mise à jour : " + status, Toast.LENGTH_SHORT).show();
            chargerCommandes();
            chargerOffres();

        } else {
            Toast.makeText(this, "Erreur lors de la modification du statut", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        chargerCommandes();
        mettreAJourCompteurNotifications();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}
