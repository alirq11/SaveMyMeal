package ma.emsi.savemymeal;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class OfferDetailsActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;

    private int offerId;
    private String clientEmail;
    private String selectedOffer;

    private TextView txtOfferDetails;
    private TextView txtRatingSummary;
    private Button btnFavorite;
    private Button btnOrder;
    private ListView listReviews;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_offer_details);

        txtOfferDetails = findViewById(R.id.txtOfferDetails);
        txtRatingSummary = findViewById(R.id.txtRatingSummary);
        btnFavorite = findViewById(R.id.btnFavorite);
        btnOrder = findViewById(R.id.btnOrder);
        listReviews = findViewById(R.id.listReviews);
        Button btnBack = findViewById(R.id.btnBack);

        databaseHelper = new DatabaseHelper(this);

        selectedOffer = getIntent().getStringExtra("offre_selectionnee");
        clientEmail = getIntent().getStringExtra("client_email");
        offerId = getIntent().getIntExtra("offer_id", -1);

        if (selectedOffer == null) {
            selectedOffer = "Aucune offre sélectionnée.";
        }

        txtOfferDetails.setText(selectedOffer);

        verifierDisponibilite();
        mettreAJourBoutonFavori();
        chargerAvis();

        btnFavorite.setOnClickListener(v -> {
            if (clientEmail == null || clientEmail.trim().isEmpty()) {
                Toast.makeText(this, "Connectez-vous pour ajouter aux favoris", Toast.LENGTH_SHORT).show();
                return;
            }
            boolean isFav = databaseHelper.toggleFavorite(clientEmail, offerId);
            if (isFav) {
                Toast.makeText(this, "Ajouté aux favoris ❤️", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Retiré des favoris", Toast.LENGTH_SHORT).show();
            }
            mettreAJourBoutonFavori();
        });

        btnOrder.setOnClickListener(view -> {
            verifierDisponibilite();

            int stock = databaseHelper.getOfferStock(offerId);

            if (stock <= 0) {
                Toast.makeText(this, "Cette offre est épuisée", Toast.LENGTH_LONG).show();
                return;
            }

            if (clientEmail == null || clientEmail.trim().isEmpty()) {
                Toast.makeText(this, "Session client introuvable", Toast.LENGTH_LONG).show();
                return;
            }

            Intent intent = new Intent(OfferDetailsActivity.this, OrderActivity.class);
            intent.putExtra("offre_selectionnee", selectedOffer);
            intent.putExtra("offer_id", offerId);
            intent.putExtra("client_email", clientEmail);
            startActivity(intent);
        });

        btnBack.setOnClickListener(view -> finish());
    }

    private void mettreAJourBoutonFavori() {
        if (clientEmail != null && offerId > 0) {
            boolean isFav = databaseHelper.isFavorite(clientEmail, offerId);
            if (isFav) {
                btnFavorite.setText("❤️ Favori");
            } else {
                btnFavorite.setText("🤍 Favoris");
            }
        }
    }

    private void chargerAvis() {
        if (offerId <= 0) return;

        float avg = databaseHelper.getOfferAverageRating(offerId);
        ArrayList<Review> reviews = databaseHelper.getReviewsForOffer(offerId);

        if (reviews.isEmpty()) {
            txtRatingSummary.setText("⭐ Aucun avis pour le moment");
        } else {
            String avgFormatted = String.format("%.1f", avg);
            txtRatingSummary.setText("⭐ Note moyenne : " + avgFormatted + " / 5 (" + reviews.size() + " avis)");
        }

        ArrayAdapter<Review> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                reviews
        );
        listReviews.setAdapter(adapter);
    }

    private void verifierDisponibilite() {
        if (offerId <= 0) {
            txtOfferDetails.setText("Offre invalide ou indisponible.");
            btnOrder.setEnabled(false);
            return;
        }

        int stock = databaseHelper.getOfferStock(offerId);

        if (stock < 0) {
            txtOfferDetails.setText("Cette offre n'existe plus.");
            btnOrder.setEnabled(false);
            return;
        }

        txtOfferDetails.setText(selectedOffer + "\n\nStock disponible : " + stock);

        if (stock == 0) {
            btnOrder.setEnabled(false);
            Toast.makeText(this, "Cette offre est épuisée", Toast.LENGTH_SHORT).show();
        } else {
            btnOrder.setEnabled(true);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (databaseHelper != null && btnOrder != null) {
            verifierDisponibilite();
            mettreAJourBoutonFavori();
            chargerAvis();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}
