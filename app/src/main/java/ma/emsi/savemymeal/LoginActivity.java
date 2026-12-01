/*
 * Projet : SaveMyMeal
 * Fichier : LoginActivity.java
 * Description : Connexion Client et Restaurant avec SQLite
 * Responsables :
 * - Abdelali Raqioui
 * - Salah Eddine Toubi
 */

package ma.emsi.savemymeal;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        databaseHelper = new DatabaseHelper(this);

        EditText editEmail = findViewById(R.id.editLoginEmail);
        EditText editPassword = findViewById(R.id.editLoginPassword);

        Button btnLogin = findViewById(R.id.btnLogin);
        Button btnGoSignup = findViewById(R.id.btnGoSignup);

        btnLogin.setOnClickListener(view -> {

            String email = editEmail.getText().toString().trim();
            String password = editPassword.getText().toString();

            if (email.isEmpty() || password.isEmpty()) {

                Toast.makeText(
                        LoginActivity.this,
                        "Saisissez l'e-mail et le mot de passe",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            // Vérification du compte Client
            boolean clientConnected =
                    databaseHelper.authentifierClient(email, password);

            if (clientConnected) {

                Intent intent = new Intent(
                        LoginActivity.this,
                        MainActivity.class
                );

                intent.putExtra("client_email", email);
                intent.putExtra("account_type", "CLIENT");

                startActivity(intent);
                finish();

                return;
            }

            // Vérification du compte Restaurant
            boolean restaurantConnected =
                    databaseHelper.authentifierRestaurant(email, password);

            if (restaurantConnected) {

                Intent intent = new Intent(
                        LoginActivity.this,
                        RestaurantDashboardActivity.class
                );

                intent.putExtra("restaurant_email", email);
                intent.putExtra("account_type", "RESTAURANT");

                startActivity(intent);
                finish();

            } else {

                Toast.makeText(
                        LoginActivity.this,
                        "E-mail ou mot de passe incorrect",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });

        btnGoSignup.setOnClickListener(view -> {

            Intent intent = new Intent(
                    LoginActivity.this,
                    SignupActivity.class
            );

            startActivity(intent);
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}
