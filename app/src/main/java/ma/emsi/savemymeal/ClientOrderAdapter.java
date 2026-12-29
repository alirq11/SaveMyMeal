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

public class ClientOrderAdapter extends ArrayAdapter<String> {

    public ClientOrderAdapter(@NonNull Context context, @NonNull List<String> orders) {
        super(context, 0, orders);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_order_client, parent, false);
        }

        String orderText = getItem(position);
        if (orderText != null) {
            TextView txtId = convertView.findViewById(R.id.itemClientOrderId);
            TextView txtStatus = convertView.findViewById(R.id.itemClientOrderStatus);
            TextView txtOffer = convertView.findViewById(R.id.itemClientOrderOffer);
            TextView txtQuantity = convertView.findViewById(R.id.itemClientOrderQuantity);
            TextView txtDate = convertView.findViewById(R.id.itemClientOrderDate);
            TextView txtReviewHint = convertView.findViewById(R.id.itemClientOrderReviewHint);

            String[] lines = orderText.split("\n");
            String offer = "";
            String quantity = "";
            String status = "EN_ATTENTE";
            String date = "";

            for (String line : lines) {
                if (line.startsWith("Commande #")) {
                    txtId.setText(line);
                } else if (line.startsWith("Quantité : ")) {
                    quantity = line.replace("Quantité : ", "").trim();
                } else if (line.startsWith("Statut : ")) {
                    status = line.replace("Statut : ", "").trim();
                } else if (line.startsWith("Date : ")) {
                    date = line.replace("Date : ", "").trim();
                } else {
                    offer = line;
                }
            }

            txtOffer.setText("🍲 " + offer);
            txtQuantity.setText("🔢 Quantité : " + quantity);
            txtDate.setText("📅 " + date);
            txtStatus.setText(status);

            if ("ACCEPTEE".equalsIgnoreCase(status)) {
                txtStatus.setTextColor(Color.parseColor("#2E7D32"));
                txtStatus.setBackgroundColor(Color.parseColor("#E8F5E9"));
                txtReviewHint.setVisibility(View.GONE);
            } else if ("REFUSEE".equalsIgnoreCase(status)) {
                txtStatus.setTextColor(Color.parseColor("#C62828"));
                txtStatus.setBackgroundColor(Color.parseColor("#FFEBEE"));
                txtReviewHint.setVisibility(View.GONE);
            } else if ("RECUPEREE".equalsIgnoreCase(status)) {
                txtStatus.setTextColor(Color.parseColor("#1565C0"));
                txtStatus.setBackgroundColor(Color.parseColor("#E3F2FD"));
                txtReviewHint.setVisibility(View.VISIBLE);
            } else {
                txtStatus.setTextColor(Color.parseColor("#EF6C00"));
                txtStatus.setBackgroundColor(Color.parseColor("#FFF3E0"));
                txtReviewHint.setVisibility(View.GONE);
            }
        }

        return convertView;
    }
}
