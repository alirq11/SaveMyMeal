package ma.emsi.savemymeal;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;

public class NotificationHelper {

    private static final String CHANNEL_ID = "savemymeal_notifications";
    private static final String CHANNEL_NAME = "SaveMyMeal Notifications";
    private static final String CHANNEL_DESC = "Notifications de commandes et offres";

    public static void createNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            channel.setDescription(CHANNEL_DESC);

            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    public static void sendNotification(Context context, String title, String message, int notificationId) {
        createNotificationChannel(context);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                return;
            }
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true);

        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager != null) {
            manager.notify(notificationId, builder.build());
        }
    }

    public static void notifyClientOrderStatus(Context context, DatabaseHelper db, String clientEmail, String offerName, String status) {
        String title = "Mise à jour de votre commande";
        String message;
        if ("ACCEPTEE".equalsIgnoreCase(status)) {
            message = "Votre commande pour \"" + offerName + "\" a été ACCEPTÉE par le restaurant !";
        } else if ("REFUSEE".equalsIgnoreCase(status)) {
            message = "Votre commande pour \"" + offerName + "\" a été REFUSÉE par le restaurant.";
        } else if ("RECUPEREE".equalsIgnoreCase(status)) {
            message = "Votre commande pour \"" + offerName + "\" a été marquée comme RÉCUPÉRÉE. N'oubliez pas de laisser votre avis !";
        } else {
            message = "Le statut de votre commande pour \"" + offerName + "\" est maintenant : " + status;
        }

        if (db != null && clientEmail != null && !clientEmail.isEmpty()) {
            db.addNotification(clientEmail, title, message);
        }

        sendNotification(context, title, message, (int) System.currentTimeMillis());
    }

    public static void notifyRestaurantNewOrder(Context context, DatabaseHelper db, String restaurantEmail, String customerName, String offerName) {
        String title = "Nouvelle commande reçue !";
        String message = customerName + " a passé une commande pour \"" + offerName + "\".";

        if (db != null && restaurantEmail != null && !restaurantEmail.isEmpty()) {
            db.addNotification(restaurantEmail, title, message);
        }

        sendNotification(context, title, message, (int) System.currentTimeMillis());
    }
}
