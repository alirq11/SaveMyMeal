package ma.emsi.savemymeal;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;
    private ListView listOffers;
    private ArrayList<Offer> offers;
    private String clientEmail;

    private EditText editSearch;
    private Spinner spinnerCategory;
    private Spinner spinnerMaxPrice;
    private CheckBox checkOnlyAvailable;
    private Button btnNotifications;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main),
                (view, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    view.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                }
        );

        clientEmail = getIntent().getStringExtra("client_email");
        databaseHelper = new DatabaseHelper(this);

        demanderPermissionNotification();

        listOffers = findViewById(R.id.listOffers);
        editSearch = findViewById(R.id.editSearch);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        spinnerMaxPrice = findViewById(R.id.spinnerMaxPrice);
        checkOnlyAvailable = findViewById(R.id.checkOnlyAvailable);
        btnNotifications = findViewById(R.id.btnNotifications);

        Button btnFavorites = findViewById(R.id.btnFavorites);
        Button btnRefresh = findViewById(R.id.btnRefresh);
        Button btnMyOrders = findViewById(R.id.btnMyOrders);
        Button btnLogout = findViewById(R.id.btnLogout);

        initialiserFiltres();
        filtrerOffres();
        mettreAJourCompteurNotifications();

        btnNotifications.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, NotificationsActivity.class);
            intent.putExtra("user_email", clientEmail);
            startActivity(intent);
        });

        editSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filtrerOffres();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        spinnerCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                filtrerOffres();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        spinnerMaxPrice.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                filtrerOffres();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        checkOnlyAvailable.setOnCheckedChangeListener((buttonView, isChecked) -> filtrerOffres());

        listOffers.setOnItemClickListener((parent, view, position, id) -> {
            if (offers != null && position < offers.size()) {
                Offer selectedOffer = offers.get(position);

                Intent intent = new Intent(MainActivity.this, OfferDetailsActivity.class);
                intent.putExtra("offre_selectionnee", selectedOffer.toString());
                intent.putExtra("offer_id", selectedOffer.getId());
                intent.putExtra("client_email", clientEmail);
                startActivity(intent);
            }
        });

        btnFavorites.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, FavoritesActivity.class);
            intent.putExtra("client_email", clientEmail);
            startActivity(intent);
        });

        btnRefresh.setOnClickListener(view -> {
            editSearch.setText("");
            spinnerCategory.setSelection(0);
            spinnerMaxPrice.setSelection(0);
            checkOnlyAvailable.setChecked(false);
            filtrerOffres();
            mettreAJourCompteurNotifications();
            Toast.makeText(MainActivity.this, "Offres actualisées", Toast.LENGTH_SHORT).show();
        });

        btnMyOrders.setOnClickListener(view -> {
            Intent intent = new Intent(MainActivity.this, OrdersActivity.class);
            intent.putExtra("client_email", clientEmail);
            startActivity(intent);
        });

        btnLogout.setOnClickListener(view -> {
            new AlertDialog.Builder(MainActivity.this)
                    .setTitle("Déconnexion")
                    .setMessage("Voulez-vous vraiment vous déconnecter ?")
                    .setPositiveButton("Oui", (dialog, which) -> {
                        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    })
                    .setNegativeButton("Annuler", null)
                    .show();
        });
    }

    private void mettreAJourCompteurNotifications() {
        if (btnNotifications == null || clientEmail == null) return;
        int unread = databaseHelper.getUnreadNotificationCount(clientEmail);
        if (unread > 0) {
            btnNotifications.setText("🔔 (" + unread + ")");
        } else {
            btnNotifications.setText("🔔");
        }
    }

    private void demanderPermissionNotification() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(
                        this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        101
                );
            }
        }
    }

    private void initialiserFiltres() {
        ArrayList<String> categories = databaseHelper.getCategories();
        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                categories
        );
        catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(catAdapter);

        ArrayList<String> priceOptions = new ArrayList<>();
        priceOptions.add("Tous les prix");
        priceOptions.add("Moins de 20 DH");
        priceOptions.add("Moins de 30 DH");
        priceOptions.add("Moins de 50 DH");

        ArrayAdapter<String> priceAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                priceOptions
        );
        priceAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMaxPrice.setAdapter(priceAdapter);
    }

    private void filtrerOffres() {
        String query = editSearch.getText().toString().trim();
        String selectedCategory = spinnerCategory.getSelectedItem() != null ?
                spinnerCategory.getSelectedItem().toString() : "Toutes les catégories";

        double maxPrice = 0.0;
        int pricePos = spinnerMaxPrice.getSelectedItemPosition();
        if (pricePos == 1) maxPrice = 20.0;
        else if (pricePos == 2) maxPrice = 30.0;
        else if (pricePos == 3) maxPrice = 50.0;

        boolean onlyAvailable = checkOnlyAvailable.isChecked();

        offers = databaseHelper.searchAndFilterOffers(query, selectedCategory, maxPrice, onlyAvailable);

        ClientOfferAdapter adapter = new ClientOfferAdapter(
                this,
                offers,
                databaseHelper,
                clientEmail
        );
        listOffers.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        filtrerOffres();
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
