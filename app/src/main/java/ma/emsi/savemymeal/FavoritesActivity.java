package ma.emsi.savemymeal;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class FavoritesActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;
    private String clientEmail;
    private ListView listFavorites;
    private TextView txtNoFavorites;
    private ArrayList<Offer> favoriteOffers;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorites);

        clientEmail = getIntent().getStringExtra("client_email");
        databaseHelper = new DatabaseHelper(this);

        listFavorites = findViewById(R.id.listFavorites);
        txtNoFavorites = findViewById(R.id.txtNoFavorites);
        Button btnBack = findViewById(R.id.btnFavoritesBack);

        chargerFavoris();

        listFavorites.setOnItemClickListener((parent, view, position, id) -> {
            if (favoriteOffers != null && position < favoriteOffers.size()) {
                Offer selected = favoriteOffers.get(position);
                Intent intent = new Intent(FavoritesActivity.this, OfferDetailsActivity.class);
                intent.putExtra("offre_selectionnee", selected.toString());
                intent.putExtra("offer_id", selected.getId());
                intent.putExtra("client_email", clientEmail);
                startActivity(intent);
            }
        });

        btnBack.setOnClickListener(v -> finish());
    }

    private void chargerFavoris() {
        favoriteOffers = databaseHelper.getFavoriteOffers(clientEmail);

        if (favoriteOffers.isEmpty()) {
            listFavorites.setVisibility(View.GONE);
            txtNoFavorites.setVisibility(View.VISIBLE);
        } else {
            listFavorites.setVisibility(View.VISIBLE);
            txtNoFavorites.setVisibility(View.GONE);

            ClientOfferAdapter adapter = new ClientOfferAdapter(
                    this,
                    favoriteOffers,
                    databaseHelper,
                    clientEmail
            );
            listFavorites.setAdapter(adapter);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        chargerFavoris();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}
