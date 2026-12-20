/*
 * Projet : SaveMyMeal
 * Fichier : OrdersActivity.java
 * Description : Affichage de l'historique des commandes et évaluation des repas récupérés
 */

package ma.emsi.savemymeal;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class OrdersActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;
    private String clientEmail;
    private ListView listOrders;
    private TextView txtNoOrders;
    private ArrayList<String> orders;
    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_orders);

        listOrders = findViewById(R.id.listClientOrders);
        txtNoOrders = findViewById(R.id.txtNoOrders);
        Button btnBack = findViewById(R.id.btnOrdersBack);

        clientEmail = getIntent().getStringExtra("client_email");
        databaseHelper = new DatabaseHelper(this);

        chargerCommandes();

        listOrders.setOnItemClickListener((parent, view, position, id) -> {
            if (orders != null && position < orders.size()) {
                String selectedOrder = orders.get(position);
                traiterClicCommande(selectedOrder);
            }
        });

        btnBack.setOnClickListener(view -> finish());
    }

    private void chargerCommandes() {
        orders = databaseHelper.getOrdersForClient(clientEmail);

        if (orders.isEmpty()) {
            listOrders.setVisibility(View.GONE);
            txtNoOrders.setVisibility(View.VISIBLE);
        } else {
            listOrders.setVisibility(View.VISIBLE);
            txtNoOrders.setVisibility(View.GONE);

            adapter = new ArrayAdapter<>(
                    this,
                    android.R.layout.simple_list_item_1,
                    orders
            );
            listOrders.setAdapter(adapter);
        }
    }

    private void traiterClicCommande(String orderText) {
        int orderId = -1;
        String status = "";

        for (String line : orderText.split("\n")) {
            if (line.startsWith("Commande #")) {
                try {
                    orderId = Integer.parseInt(line.replace("Commande #", "").trim());
                } catch (NumberFormatException ignored) {}
            } else if (line.startsWith("Statut : ")) {
                status = line.replace("Statut : ", "").trim();
            }
        }

        if (orderId <= 0) return;

        if ("RECUPEREE".equalsIgnoreCase(status)) {
            if (databaseHelper.hasReviewedOrder(orderId)) {
                Toast.makeText(this, "Vous avez déjà laissé un avis sur cette commande.", Toast.LENGTH_SHORT).show();
            } else {
                afficherDialogAvis(orderId);
            }
        } else {
            Toast.makeText(this, "Statut actuel : " + status + "\nVous pourrez laisser un avis une fois la commande récupérée.", Toast.LENGTH_LONG).show();
        }
    }

    private void afficherDialogAvis(int orderId) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Laisser un avis");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 20);

        TextView labelRating = new TextView(this);
        labelRating.setText("Note (1 à 5 étoiles) :");
        layout.addView(labelRating);

        RatingBar ratingBar = new RatingBar(this);
        ratingBar.setNumStars(5);
        ratingBar.setStepSize(1.0f);
        ratingBar.setRating(5.0f);
        layout.addView(ratingBar);

        TextView labelComment = new TextView(this);
        labelComment.setText("Votre commentaire :");
        labelComment.setPadding(0, 20, 0, 5);
        layout.addView(labelComment);

        EditText editComment = new EditText(this);
        editComment.setHint("Expliquez votre expérience...");
        layout.addView(editComment);

        builder.setView(layout);

        builder.setPositiveButton("Envoyer", (dialog, which) -> {
            float rating = ratingBar.getRating();
            String comment = editComment.getText().toString().trim();

            if (rating < 1.0f) {
                Toast.makeText(this, "Veuillez sélectionner au moins 1 étoile", Toast.LENGTH_SHORT).show();
                return;
            }

            // Récupérer offer_id de cette commande
            int offerId = databaseHelper.getOfferIdForOrder(orderId);

            if (offerId <= 0) {
                offerId = 1; // ID fallback par défaut
            }

            long res = databaseHelper.addReview(offerId, clientEmail, orderId, rating, comment);
            if (res != -1) {
                Toast.makeText(this, "Merci pour votre avis !", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Erreur lors de l'enregistrement de l'avis", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Annuler", null);
        builder.show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        chargerCommandes();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}
