package ma.emsi.savemymeal;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class NotificationsActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;
    private String userEmail;
    private ListView listNotifications;
    private TextView txtNoNotifications;
    private ArrayList<NotificationItem> notifications;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifications);

        userEmail = getIntent().getStringExtra("user_email");
        databaseHelper = new DatabaseHelper(this);

        listNotifications = findViewById(R.id.listNotifications);
        txtNoNotifications = findViewById(R.id.txtNoNotifications);
        Button btnMarkRead = findViewById(R.id.btnMarkRead);
        Button btnBack = findViewById(R.id.btnNotificationsBack);

        chargerNotifications();

        btnMarkRead.setOnClickListener(v -> {
            if (userEmail != null && !userEmail.isEmpty()) {
                databaseHelper.markNotificationsAsRead(userEmail);
                Toast.makeText(this, "Notifications marquées comme lues", Toast.LENGTH_SHORT).show();
                chargerNotifications();
            }
        });

        btnBack.setOnClickListener(v -> finish());
    }

    private void chargerNotifications() {
        if (userEmail == null || userEmail.isEmpty()) return;

        notifications = databaseHelper.getNotificationsForUser(userEmail);

        if (notifications.isEmpty()) {
            listNotifications.setVisibility(View.GONE);
            txtNoNotifications.setVisibility(View.VISIBLE);
        } else {
            listNotifications.setVisibility(View.VISIBLE);
            txtNoNotifications.setVisibility(View.GONE);

            ArrayAdapter<NotificationItem> adapter = new ArrayAdapter<>(
                    this,
                    android.R.layout.simple_list_item_1,
                    notifications
            );
            listNotifications.setAdapter(adapter);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        chargerNotifications();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}
