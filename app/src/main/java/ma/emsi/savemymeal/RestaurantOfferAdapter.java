package ma.emsi.savemymeal;

import android.content.Context;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.List;

public class RestaurantOfferAdapter extends ArrayAdapter<String> {

    public RestaurantOfferAdapter(@NonNull Context context, @NonNull List<String> offers) {
        super(context, 0, offers);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_offer_restaurant, parent, false);
        }

        String offerText = getItem(position);
        if (offerText != null) {
            TextView txtId = convertView.findViewById(R.id.itemRestoOfferId);
            TextView txtMeal = convertView.findViewById(R.id.itemRestoOfferMeal);
            TextView txtOldPrice = convertView.findViewById(R.id.itemRestoOfferOldPrice);
            TextView txtNewPrice = convertView.findViewById(R.id.itemRestoOfferNewPrice);
            TextView txtStock = convertView.findViewById(R.id.itemRestoOfferStock);

            if (offerText.startsWith("Aucune offre")) {
                txtId.setText("Information");
                txtMeal.setText(offerText);
                txtOldPrice.setVisibility(View.GONE);
                txtNewPrice.setVisibility(View.GONE);
                txtStock.setVisibility(View.GONE);
            } else {
                txtOldPrice.setVisibility(View.VISIBLE);
                txtNewPrice.setVisibility(View.VISIBLE);
                txtStock.setVisibility(View.VISIBLE);

                String[] lines = offerText.split("\n");
                if (lines.length > 0) txtId.setText(lines[0]);
                if (lines.length > 1) txtMeal.setText(lines[1]);
                if (lines.length > 2) {
                    String[] prices = lines[2].split("→");
                    if (prices.length == 2) {
                        txtOldPrice.setText(prices[0].trim());
                        txtOldPrice.setPaintFlags(txtOldPrice.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                        txtNewPrice.setText(prices[1].trim());
                    } else {
                        txtNewPrice.setText(lines[2]);
                        txtOldPrice.setVisibility(View.GONE);
                    }
                }
                if (lines.length > 3) txtStock.setText("📦 " + lines[3]);
            }
        }

        return convertView;
    }
}
