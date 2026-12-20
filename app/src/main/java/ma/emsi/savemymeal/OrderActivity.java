/*
 * Projet : SaveMyMeal
 * Fichier : OrderActivity.java
 * Description : Saisie et enregistrement d'une commande
 */

package ma.emsi.savemymeal;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class OrderActivity extends AppCompatActivity {

    private String offer;
    private String clientEmail;
    private int offerId;

    private DatabaseHelper databaseHelper;

    private TextView txtSelectedOffer;
    private Spinner spinnerQuantity;
    private Button btnConfirmOrder;

    private int availableStock;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order);

        txtSelectedOffer = findViewById(R.id.txtSelectedOffer);

        EditText editCustomerName =
                findViewById(R.id.editCustomerName);

        EditText editCustomerPhone =
                findViewById(R.id.editCustomerPhone);

        spinnerQuantity =
                findViewById(R.id.spinnerQuantity);

        CheckBox checkAccept =
                findViewById(R.id.checkAccept);

        btnConfirmOrder =
                findViewById(R.id.btnConfirmOrder);

        Button btnOrderBack =
                findViewById(R.id.btnOrderBack);

        offer = getIntent().getStringExtra("offre_selectionnee");
        clientEmail = getIntent().getStringExtra("client_email");
        offerId = getIntent().getIntExtra("offer_id", -1);

        databaseHelper = new DatabaseHelper(this);

        if (offer == null) {
            offer = "Offre non disponible";
        }

        txtSelectedOffer.setText("Offre : " + offer);

        // Vérifier l'identifiant de l'offre
        if (offerId <= 0) {

            Toast.makeText(
                    this,
                    "Identifiant de l'offre invalide",
                    Toast.LENGTH_LONG
            ).show();

            btnConfirmOrder.setEnabled(false);
            return;
        }

        // Récupérer le stock disponible
        chargerStock();

        btnConfirmOrder.setOnClickListener(view -> {

            String name =
                    editCustomerName.getText().toString().trim();

            String phone =
                    editCustomerPhone.getText().toString().trim();

            if (name.isEmpty() || phone.isEmpty()) {

                Toast.makeText(
                        this,
                        "Remplissez votre nom et votre téléphone",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            if (!checkAccept.isChecked()) {

                Toast.makeText(
                        this,
                        "Veuillez confirmer les informations",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            if (clientEmail == null ||
                    clientEmail.trim().isEmpty()) {

                Toast.makeText(
                        this,
                        "Session client introuvable. Reconnectez-vous.",
                        Toast.LENGTH_LONG
                ).show();

                return;
            }

            if (availableStock <= 0) {

                Toast.makeText(
                        this,
                        "Cette offre est épuisée",
                        Toast.LENGTH_LONG
                ).show();

                return;
            }

            String selectedQuantity =
                    spinnerQuantity.getSelectedItem().toString();

            int quantity = Integer.parseInt(
                    selectedQuantity.split(" ")[0]
            );

            // Vérification du stock actuel
            int currentStock =
                    databaseHelper.getOfferStock(offerId);

            if (currentStock < quantity || currentStock < 0) {

                Toast.makeText(
                        this,
                        "Stock insuffisant. Quantité disponible : "
                                + Math.max(currentStock, 0),
                        Toast.LENGTH_LONG
                ).show();

                chargerStock();
                return;
            }

            long orderId = databaseHelper.insertOrder(
                    name,
                    phone,
                    offer,
                    clientEmail,
                    quantity,
                    offerId
            );

            if (orderId != -1) {

                availableStock -= quantity;

                String restaurantEmail = databaseHelper.getRestaurantEmailForOffer(offerId);
                NotificationHelper.notifyRestaurantNewOrder(this, databaseHelper, restaurantEmail, name, offer);

                new AlertDialog.Builder(this)
                        .setTitle("Commande enregistrée")
                        .setMessage(
                                "Client : " + name +
                                        "\nTéléphone : " + phone +
                                        "\nQuantité : " + selectedQuantity +
                                        "\nStock restant : " + availableStock
                        )
                        .setPositiveButton(
                                "OK",
                                (dialog, which) -> finish()
                        )
                        .show();

            } else {

                Toast.makeText(
                        this,
                        "Commande impossible : stock insuffisant ou erreur d'enregistrement.",
                        Toast.LENGTH_LONG
                ).show();

                chargerStock();
            }
        });

        btnOrderBack.setOnClickListener(view -> finish());
    }

    // ==========================================
    // CHARGER LE STOCK DISPONIBLE
    // ==========================================

    private void chargerStock() {

        availableStock =
                databaseHelper.getOfferStock(offerId);

        if (availableStock < 0) {

            Toast.makeText(
                    this,
                    "Impossible de récupérer le stock",
                    Toast.LENGTH_LONG
            ).show();

            btnConfirmOrder.setEnabled(false);
            return;
        }

        txtSelectedOffer.setText(
                "Offre : " + offer +
                        "\n\nStock disponible : " + availableStock
        );

        remplirSpinnerQuantite();

    }

    // ==========================================
    // REMPLIR LE SPINNER SELON LE STOCK
    // ==========================================

    private void remplirSpinnerQuantite() {

        ArrayList<String> quantities = new ArrayList<>();

        int maxQuantity = Math.min(availableStock, 4);

        for (int i = 1; i <= maxQuantity; i++) {
            quantities.add(i + " repas");
        }

        if (quantities.isEmpty()) {

            quantities.add("Aucune quantité disponible");

            btnConfirmOrder.setEnabled(false);

            Toast.makeText(
                    this,
                    "Cette offre est actuellement épuisée",
                    Toast.LENGTH_LONG
            ).show();

        } else {

            btnConfirmOrder.setEnabled(true);
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                quantities
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerQuantity.setAdapter(adapter);
    }

    @Override
    protected void onDestroy() {

        super.onDestroy();

        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}
