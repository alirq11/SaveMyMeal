package ma.emsi.savemymeal;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.List;

public class RestaurantOrderAdapter extends ArrayAdapter<String> {

    public RestaurantOrderAdapter(@NonNull Context context, @NonNull List<String> orders) {
        super(context, 0, orders);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_order_restaurant, parent, false);
        }

        String orderText = getItem(position);
        if (orderText != null) {
            TextView txtId = convertView.findViewById(R.id.itemRestoOrderId);
            TextView txtStatus = convertView.findViewById(R.id.itemRestoOrderStatus);
            TextView txtCustomer = convertView.findViewById(R.id.itemRestoOrderCustomer);
            TextView txtOffer = convertView.findViewById(R.id.itemRestoOrderOffer);
            TextView txtQuantity = convertView.findViewById(R.id.itemRestoOrderQuantity);
            TextView txtDate = convertView.findViewById(R.id.itemRestoOrderDate);

            if (orderText.startsWith("Aucune commande")) {
                txtId.setText("Information");
                txtStatus.setVisibility(View.GONE);
                txtCustomer.setText(orderText);
                txtOffer.setVisibility(View.GONE);
                txtQuantity.setVisibility(View.GONE);
                txtDate.setVisibility(View.GONE);
            } else {
                txtStatus.setVisibility(View.VISIBLE);
                txtOffer.setVisibility(View.VISIBLE);
                txtQuantity.setVisibility(View.VISIBLE);
                txtDate.setVisibility(View.VISIBLE);

                String[] lines = orderText.split("\n");
                String customerName = "", phone = "", offer = "", quantity = "", status = "EN_ATTENTE", date = "";

                for (String line : lines) {
                    if (line.startsWith("Commande #")) {
                        txtId.setText(line);
                    } else if (line.startsWith("Client : ")) {
                        customerName = line.replace("Client : ", "").trim();
                    } else if (line.startsWith("Téléphone : ")) {
                        phone = line.replace("Téléphone : ", "").trim();
                    } else if (line.startsWith("Offre : ")) {
                        offer = line.replace("Offre : ", "").trim();
                    } else if (line.startsWith("Quantité : ")) {
                        quantity = line.replace("Quantité : ", "").trim();
                    } else if (line.startsWith("Statut : ")) {
                        status = line.replace("Statut : ", "").trim();
                    } else if (line.startsWith("Date : ")) {
                        date = line.replace("Date : ", "").trim();
                    }
                }

                txtCustomer.setText("👤 " + customerName + (phone.isEmpty() ? "" : " | 📞 " + phone));
                txtOffer.setText("🍲 " + offer);
                txtQuantity.setText("🔢 Quantité : " + quantity);
                txtDate.setText("📅 " + date);

                txtStatus.setText(status);
                if ("ACCEPTEE".equalsIgnoreCase(status)) {
                    txtStatus.setTextColor(Color.parseColor("#2E7D32"));
                    txtStatus.setBackgroundColor(Color.parseColor("#E8F5E9"));
                } else if ("REFUSEE".equalsIgnoreCase(status)) {
                    txtStatus.setTextColor(Color.parseColor("#C62828"));
                    txtStatus.setBackgroundColor(Color.parseColor("#FFEBEE"));
                } else if ("RECUPEREE".equalsIgnoreCase(status)) {
                    txtStatus.setTextColor(Color.parseColor("#1565C0"));
                    txtStatus.setBackgroundColor(Color.parseColor("#E3F2FD"));
                } else {
                    txtStatus.setTextColor(Color.parseColor("#EF6C00"));
                    txtStatus.setBackgroundColor(Color.parseColor("#FFF3E0"));
                }
            }
        }

        return convertView;
    }
}
