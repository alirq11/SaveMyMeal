package ma.emsi.savemymeal;

import android.content.Context;
import android.content.Intent;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.List;

public class ClientOfferAdapter extends ArrayAdapter<Offer> {

    private DatabaseHelper db;
    private String clientEmail;

    public ClientOfferAdapter(@NonNull Context context, @NonNull List<Offer> offers, DatabaseHelper db, String clientEmail) {
        super(context, 0, offers);
        this.db = db;
        this.clientEmail = clientEmail;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_offer_client, parent, false);
        }

        Offer offer = getItem(position);
        if (offer != null) {
            TextView txtRestaurant = convertView.findViewById(R.id.itemOfferRestaurant);
            TextView txtMeal = convertView.findViewById(R.id.itemOfferMeal);
            TextView txtOldPrice = convertView.findViewById(R.id.itemOfferOldPrice);
            TextView txtNewPrice = convertView.findViewById(R.id.itemOfferNewPrice);
            TextView txtBadge = convertView.findViewById(R.id.itemOfferBadgeDiscount);
            TextView txtCategory = convertView.findViewById(R.id.itemOfferCategory);
            TextView txtStock = convertView.findViewById(R.id.itemOfferStock);
            TextView txtFavorite = convertView.findViewById(R.id.itemOfferFavorite);
            TextView txtDetailsBtn = convertView.findViewById(R.id.itemOfferDetailsBtn);

            String restoName = offer.getRestaurant();
            String mealName = offer.getMeal();

            if ((restoName == null || restoName.isEmpty()) && offer.toString() != null) {
                String full = offer.toString();
                String[] parts = full.split("—");
                if (parts.length >= 2) {
                    restoName = parts[0].trim();
                    mealName = parts[1].trim();
                } else {
                    mealName = full;
                }
            }

            txtRestaurant.setText(restoName != null && !restoName.isEmpty() ? restoName : "SaveMyMeal Resto");
            txtMeal.setText(mealName != null && !mealName.isEmpty() ? mealName : "Repas gourmand");

            int oldP = offer.getOldPrice();
            int newP = offer.getNewPrice();

            if (oldP > 0 && newP > 0) {
                txtOldPrice.setText(oldP + " DH");
                txtOldPrice.setPaintFlags(txtOldPrice.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                txtOldPrice.setVisibility(View.VISIBLE);
                txtNewPrice.setText(newP + " DH");

                if (oldP > newP) {
                    int discountPercent = (int) Math.round((1.0 - ((double) newP / oldP)) * 100);
                    txtBadge.setText("-" + discountPercent + "%");
                    txtBadge.setVisibility(View.VISIBLE);
                } else {
                    txtBadge.setVisibility(View.GONE);
                }
            } else {
                txtOldPrice.setVisibility(View.GONE);
                txtNewPrice.setText("Prix spécial");
                txtBadge.setVisibility(View.GONE);
            }

            String catStr = offer.getCategory();
            txtCategory.setText("🏷️ " + (catStr != null && !catStr.isEmpty() ? catStr : "Général"));
            txtStock.setText("⚡ " + offer.getStock() + " dispo");

            if (db != null && clientEmail != null && !clientEmail.isEmpty()) {
                boolean isFav = db.isFavorite(clientEmail, offer.getId());
                txtFavorite.setText(isFav ? "❤️" : "🤍");

                txtFavorite.setOnClickListener(v -> {
                    boolean nowFav = db.toggleFavorite(clientEmail, offer.getId());
                    txtFavorite.setText(nowFav ? "❤️" : "🤍");
                    if (nowFav) {
                        Toast.makeText(getContext(), "Ajouté aux favoris ❤️", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(getContext(), "Retiré des favoris", Toast.LENGTH_SHORT).show();
                    }
                });
            } else {
                txtFavorite.setVisibility(View.GONE);
            }

            View.OnClickListener openDetails = v -> {
                Intent intent = new Intent(getContext(), OfferDetailsActivity.class);
                intent.putExtra("offre_selectionnee", offer.toString());
                intent.putExtra("offer_id", offer.getId());
                intent.putExtra("client_email", clientEmail);
                getContext().startActivity(intent);
            };

            if (txtDetailsBtn != null) {
                txtDetailsBtn.setOnClickListener(openDetails);
            }
            convertView.setOnClickListener(openDetails);
        }

        return convertView;
    }
}
