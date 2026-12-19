package ma.emsi.savemymeal;

import android.app.AlertDialog;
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

public class RestaurantDashboardActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;

    private int restaurantId;
    private String restaurantName;
    private String restaurantEmail;

    private TextView txtWelcome;
    private TextView txtOrdersCount;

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

        restaurantEmail =
                getIntent().getStringExtra("restaurant_email");

        if (restaurantEmail == null ||
                restaurantEmail.trim().isEmpty()) {

            Toast.makeText(
                    this,
                    "Session invalide",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
            return;
        }

        restaurantId =
                databaseHelper.getRestaurantIdByEmail(restaurantEmail);

        restaurantName =
                databaseHelper.getRestaurantNameByEmail(restaurantEmail);

        if (restaurantId == -1 || restaurantName == null) {

            Toast.makeText(
                    this,
                    "Restaurant introuvable",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
            return;
        }

        afficherInterface();

        chargerOffres();
        chargerCommandes();
    }

    // ==========================================
    // 1. INTERFACE DASHBOARD
    // ==========================================

    private void afficherInterface() {

        LinearLayout layout = new LinearLayout(this);

        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(30, 30, 30, 15);
        layout.setBackgroundColor(0xFFFFF9F2);

        txtWelcome = new TextView(this);

        txtWelcome.setText("Bienvenue, " + restaurantName);
        txtWelcome.setTextSize(23);
        txtWelcome.setTextColor(0xFF23823B);
        txtWelcome.setPadding(0, 10, 0, 10);

        TextView subtitle = new TextView(this);

        subtitle.setText("Espace Restaurant - SaveMyMeal");
        subtitle.setTextSize(15);
        subtitle.setTextColor(0xFF555555);

        Button btnAddOffer = new Button(this);
        btnAddOffer.setText("Ajouter une offre");

        Button btnLogout = new Button(this);
        btnLogout.setText("Déconnexion");

        // Section offres

        TextView titleOffers = new TextView(this);

        titleOffers.setText("Mes offres");
        titleOffers.setTextSize(20);
        titleOffers.setTextColor(0xFF333333);
        titleOffers.setPadding(0, 15, 0, 5);

        listOffers = new ListView(this);

        offers = new ArrayList<>();

        offersAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                offers
        );

        listOffers.setAdapter(offersAdapter);

        // Section commandes

        TextView titleOrders = new TextView(this);

        titleOrders.setText("Mes commandes reçues");
        titleOrders.setTextSize(20);
        titleOrders.setTextColor(0xFF23823B);
        titleOrders.setPadding(0, 15, 0, 5);

        txtOrdersCount = new TextView(this);

        txtOrdersCount.setText("Nombre de commandes : 0");
        txtOrdersCount.setTextSize(14);
        txtOrdersCount.setTextColor(0xFF555555);

        Button btnRefreshOrders = new Button(this);

        btnRefreshOrders.setText("Actualiser les commandes");

        listOrders = new ListView(this);

        orders = new ArrayList<>();

        ordersAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                orders
        );

        listOrders.setAdapter(ordersAdapter);

        // Ajouter les composants

        layout.addView(txtWelcome);
        layout.addView(subtitle);

        layout.addView(btnAddOffer);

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
        layout.addView(btnRefreshOrders);

        layout.addView(
                listOrders,
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        0,
                        1
                )
        );

        layout.addView(btnLogout);

        setContentView(layout);

        // Ajouter une offre

        btnAddOffer.setOnClickListener(
                view -> afficherDialogAjout()
        );

        // Cliquer sur une offre

        listOffers.setOnItemClickListener(
                (parent, view, position, id) -> {

                    String selectedOffer = offers.get(position);

                    if (selectedOffer.startsWith("Aucune offre")) {
                        return;
                    }

                    afficherActionsOffre(selectedOffer);
                }
        );

        // Actualiser les commandes

        btnRefreshOrders.setOnClickListener(
                view -> chargerCommandes()
        );

        // Cliquer sur une commande

        listOrders.setOnItemClickListener(
                (parent, view, position, id) -> {

                    String selectedOrder = orders.get(position);

                    if (selectedOrder.startsWith("Aucune commande")) {
                        return;
                    }

                    afficherActionsCommande(selectedOrder);
                }
        );

        // Déconnexion

        btnLogout.setOnClickListener(view -> {

            new AlertDialog.Builder(this)
                    .setTitle("Déconnexion")
                    .setMessage(
                            "Voulez-vous vraiment vous déconnecter ?"
                    )
                    .setPositiveButton("Oui", (dialog, which) -> {
                        finish();
                    })
                    .setNegativeButton("Annuler", null)
                    .show();
        });
    }

    // ==========================================
    // 2. CHARGER LES OFFRES
    // ==========================================

    private void chargerOffres() {

        offers.clear();

        offers.addAll(
                databaseHelper.getOffersForRestaurant(restaurantId)
        );

        if (offers.isEmpty()) {
            offers.add("Aucune offre pour le moment.");
        }

        offersAdapter.notifyDataSetChanged();
    }

    // ==========================================
    // 3. AJOUTER UNE OFFRE AVEC STOCK
    // ==========================================

    private void afficherDialogAjout() {

        LinearLayout form = new LinearLayout(this);

        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(40, 20, 40, 10);

        EditText editMeal = new EditText(this);
        editMeal.setHint("Nom du repas");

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
        form.addView(editOldPrice);
        form.addView(editNewPrice);
        form.addView(editStock);

        new AlertDialog.Builder(this)
                .setTitle("Ajouter une offre")
                .setView(form)
                .setPositiveButton("Ajouter", (dialog, which) -> {

                    String meal =
                            editMeal.getText().toString().trim();

                    String oldText =
                            editOldPrice.getText().toString().trim();

                    String newText =
                            editNewPrice.getText().toString().trim();

                    String stockText =
                            editStock.getText().toString().trim();

                    if (meal.isEmpty() ||
                            oldText.isEmpty() ||
                            newText.isEmpty() ||
                            stockText.isEmpty()) {

                        Toast.makeText(
                                this,
                                "Remplissez tous les champs",
                                Toast.LENGTH_SHORT
                        ).show();

                        return;
                    }

                    try {

                        int oldPrice = Integer.parseInt(oldText);
                        int newPrice = Integer.parseInt(newText);
                        int stock = Integer.parseInt(stockText);

                        if (stock < 0) {
                            Toast.makeText(
                                    this,
                                    "Le stock doit être positif",
                                    Toast.LENGTH_SHORT
                            ).show();
                            return;
                        }

                        long result =
                                databaseHelper.ajouterOffreRestaurant(
                                        restaurantId,
                                        restaurantName,
                                        meal,
                                        oldPrice,
                                        newPrice,
                                        stock
                                );

                        if (result != -1) {

                            Toast.makeText(
                                    this,
                                    "Offre ajoutée avec succès !",
                                    Toast.LENGTH_SHORT
                            ).show();

                            chargerOffres();

                        } else {

                            Toast.makeText(
                                    this,
                                    "Vérifiez les prix et le stock",
                                    Toast.LENGTH_LONG
                            ).show();
                        }

                    } catch (NumberFormatException e) {

                        Toast.makeText(
                                this,
                                "Valeurs numériques invalides",
                                Toast.LENGTH_SHORT
                        ).show();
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

            int offerId = Integer.parseInt(
                    firstLine.replace("Offre #", "").trim()
            );

            new AlertDialog.Builder(this)
                    .setTitle("Gestion de l'offre")
                    .setItems(
                            new String[]{
                                    "Modifier l'offre",
                                    "Supprimer l'offre"
                            },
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

            Toast.makeText(
                    this,
                    "Impossible de récupérer cette offre",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    // ==========================================
    // 5. MODIFIER UNE OFFRE ET SON STOCK
    // ==========================================

    private void afficherDialogModification(int offerId) {

        String[] details = databaseHelper.getOfferDetails(
                offerId,
                restaurantId
        );

        if (details == null) {

            Toast.makeText(
                    this,
                    "Offre introuvable",
                    Toast.LENGTH_SHORT
            ).show();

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

        dialog.setOnShowListener(d -> {

            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setOnClickListener(v -> {

                        String meal =
                                editMeal.getText().toString().trim();

                        String oldText =
                                editOldPrice.getText().toString().trim();

                        String newText =
                                editNewPrice.getText().toString().trim();

                        String stockText =
                                editStock.getText().toString().trim();

                        if (meal.isEmpty() ||
                                oldText.isEmpty() ||
                                newText.isEmpty() ||
                                stockText.isEmpty()) {

                            Toast.makeText(
                                    this,
                                    "Remplissez tous les champs",
                                    Toast.LENGTH_SHORT
                            ).show();

                            return;
                        }

                        try {

                            int oldPrice = Integer.parseInt(oldText);
                            int newPrice = Integer.parseInt(newText);
                            int stock = Integer.parseInt(stockText);

                            if (stock < 0) {

                                Toast.makeText(
                                        this,
                                        "Le stock doit être positif",
                                        Toast.LENGTH_SHORT
                                ).show();

                                return;
                            }

                            boolean updated =
                                    databaseHelper.updateOffer(
                                            offerId,
                                            restaurantId,
                                            meal,
                                            oldPrice,
                                            newPrice,
                                            stock
                                    );

                            if (updated) {

                                Toast.makeText(
                                        this,
                                        "Offre modifiée avec succès",
                                        Toast.LENGTH_SHORT
                                ).show();

                                dialog.dismiss();

                                chargerOffres();

                            } else {

                                Toast.makeText(
                                        this,
                                        "Vérifiez les prix : le nouveau prix doit être inférieur à l'ancien",
                                        Toast.LENGTH_LONG
                                ).show();
                            }

                        } catch (NumberFormatException e) {

                            Toast.makeText(
                                    this,
                                    "Valeurs numériques invalides",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    });
        });

        dialog.show();
    }

    // ==========================================
    // 6. SUPPRIMER UNE OFFRE
    // ==========================================

    private void confirmerSuppression(int offerId) {

        new AlertDialog.Builder(this)
                .setTitle("Supprimer l'offre")
                .setMessage(
                        "Voulez-vous vraiment supprimer cette offre ?"
                )
                .setPositiveButton("Supprimer", (dialog, which) -> {

                    boolean deleted =
                            databaseHelper.deleteOffer(
                                    offerId,
                                    restaurantId
                            );

                    if (deleted) {

                        Toast.makeText(
                                this,
                                "Offre supprimée avec succès",
                                Toast.LENGTH_SHORT
                        ).show();

                    } else {

                        Toast.makeText(
                                this,
                                "Impossible de supprimer cette offre. Elle possède peut-être des commandes.",
                                Toast.LENGTH_LONG
                        ).show();
                    }

                    chargerOffres();
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    // ==========================================
    // 7. CHARGER LES COMMANDES
    // ==========================================

    private void chargerCommandes() {

        orders.clear();

        orders.addAll(
                databaseHelper.getOrdersForRestaurant(restaurantId)
        );

        if (orders.isEmpty()) {

            orders.add(
                    "Aucune commande reçue pour le moment."
            );
        }

        int count = orders.size();

        if (count == 1 &&
                orders.get(0).startsWith("Aucune commande")) {

            count = 0;
        }

        txtOrdersCount.setText(
                "Nombre de commandes : " + count
        );

        ordersAdapter.notifyDataSetChanged();
    }

    // ==========================================
    // 8. ACTIONS SUR UNE COMMANDE
    // ==========================================

    private void afficherActionsCommande(String order) {

        String firstLine = order.split("\n")[0];

        int orderId;

        try {

            orderId = Integer.parseInt(
                    firstLine.replace("Commande #", "").trim()
            );

        } catch (NumberFormatException e) {

            Toast.makeText(
                    this,
                    "Commande invalide",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        String currentStatus = "EN_ATTENTE";

        for (String line : order.split("\n")) {

            if (line.startsWith("Statut : ")) {

                currentStatus = line.replace(
                        "Statut : ", ""
                ).trim();

                break;
            }
        }

        AlertDialog.Builder builder =
                new AlertDialog.Builder(this);

        builder.setTitle("Commande #" + orderId);
        builder.setMessage(order);

        if (currentStatus.equals("EN_ATTENTE")) {

            builder.setPositiveButton(
                    "Accepter",
                    (dialog, which) -> {
                        modifierStatut(orderId, "ACCEPTEE");
                    }
            );

            builder.setNeutralButton(
                    "Refuser",
                    (dialog, which) -> {
                        modifierStatut(orderId, "REFUSEE");
                    }
            );

        } else if (currentStatus.equals("ACCEPTEE")) {

            builder.setPositiveButton(
                    "Marquer comme récupérée",
                    (dialog, which) -> {
                        modifierStatut(orderId, "RECUPEREE");
                    }
            );

        } else {

            builder.setPositiveButton("Fermer", null);
        }

        builder.setNegativeButton("Annuler", null);

        builder.show();
    }

    // ==========================================
    // 9. MODIFIER LE STATUT
    // ==========================================

    private void modifierStatut(
            int orderId,
            String status
    ) {

        boolean updated =
                databaseHelper.updateOrderStatus(
                        orderId,
                        status
                );

        if (updated) {

            Toast.makeText(
                    this,
                    "Commande mise à jour : " + status,
                    Toast.LENGTH_SHORT
            ).show();

            chargerCommandes();

            chargerOffres();

        } else {

            Toast.makeText(
                    this,
                    "Erreur lors de la modification",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    // ==========================================
    // 10. FERMER LA BASE DE DONNEES
    // ==========================================

    @Override
    protected void onDestroy() {

        super.onDestroy();

        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}