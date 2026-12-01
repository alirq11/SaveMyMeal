
package ma.emsi.savemymeal;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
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
    private ListView listOffers;
    private ArrayAdapter<String> adapter;
    private ArrayList<String> offers;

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
    }

    private void afficherInterface() {

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(30, 40, 30, 20);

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

        TextView title = new TextView(this);
        title.setText("Mes offres");
        title.setTextSize(20);
        title.setTextColor(0xFF333333);
        title.setPadding(0, 25, 0, 10);

        listOffers = new ListView(this);

        offers = new ArrayList<>();
        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                offers
        );

        listOffers.setAdapter(adapter);

        layout.addView(txtWelcome);
        layout.addView(subtitle);
        layout.addView(btnAddOffer);
        layout.addView(title);

        LinearLayout.LayoutParams listParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        0,
                        1
                );

        layout.addView(listOffers, listParams);
        layout.addView(btnLogout);

        setContentView(layout);

        btnAddOffer.setOnClickListener(v -> afficherDialogAjout());

        btnLogout.setOnClickListener(v -> {
            finish();
        });
    }

    private void chargerOffres() {

        offers.clear();

        offers.addAll(
                databaseHelper.getOffersForRestaurant(restaurantId)
        );

        if (offers.isEmpty()) {
            offers.add("Aucune offre pour le moment.");
        }

        adapter.notifyDataSetChanged();
    }

    private void afficherDialogAjout() {

        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(40, 20, 40, 10);

        EditText editMeal = new EditText(this);
        editMeal.setHint("Nom du repas");

        EditText editOldPrice = new EditText(this);
        editOldPrice.setHint("Ancien prix (DH)");
        editOldPrice.setInputType(2);

        EditText editNewPrice = new EditText(this);
        editNewPrice.setHint("Nouveau prix (DH)");
        editNewPrice.setInputType(2);

        form.addView(editMeal);
        form.addView(editOldPrice);
        form.addView(editNewPrice);

        new AlertDialog.Builder(this)
                .setTitle("Ajouter une offre")
                .setView(form)
                .setPositiveButton("Ajouter", (dialog, which) -> {

                    String meal = editMeal.getText().toString().trim();
                    String oldText = editOldPrice.getText().toString().trim();
                    String newText = editNewPrice.getText().toString().trim();

                    if (meal.isEmpty() || oldText.isEmpty() || newText.isEmpty()) {
                        Toast.makeText(this,
                                "Remplissez tous les champs",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    try {
                        int oldPrice = Integer.parseInt(oldText);
                        int newPrice = Integer.parseInt(newText);

                        long result = databaseHelper.ajouterOffreRestaurant(
                                restaurantId,
                                restaurantName,
                                meal,
                                oldPrice,
                                newPrice
                        );

                        if (result != -1) {
                            Toast.makeText(this,
                                    "Offre ajoutée avec succès !",
                                    Toast.LENGTH_SHORT).show();

                            chargerOffres();

                        } else {
                            Toast.makeText(this,
                                    "Vérifiez les prix : le nouveau prix doit être inférieur à l'ancien",
                                    Toast.LENGTH_LONG).show();
                        }

                    } catch (NumberFormatException e) {
                        Toast.makeText(this,
                                "Prix invalide",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}
