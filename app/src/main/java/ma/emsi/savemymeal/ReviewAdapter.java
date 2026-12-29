package ma.emsi.savemymeal;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.List;
import java.util.Locale;

public class ReviewAdapter extends ArrayAdapter<Review> {

    public ReviewAdapter(@NonNull Context context, @NonNull List<Review> reviews) {
        super(context, 0, reviews);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_review, parent, false);
        }

        Review review = getItem(position);
        if (review != null) {
            TextView txtRating = convertView.findViewById(R.id.itemReviewRating);
            TextView txtAuthor = convertView.findViewById(R.id.itemReviewAuthor);
            TextView txtDate = convertView.findViewById(R.id.itemReviewDate);
            TextView txtComment = convertView.findViewById(R.id.itemReviewComment);

            txtRating.setText(String.format(Locale.getDefault(), "⭐ %.1f/5", review.getRating()));
            txtAuthor.setText(review.getClientEmail() != null ? review.getClientEmail() : "Client");
            txtDate.setText(review.getDateAvis() != null ? review.getDateAvis() : "");

            if (review.getComment() != null && !review.getComment().trim().isEmpty()) {
                txtComment.setText("\"" + review.getComment() + "\"");
                txtComment.setVisibility(View.VISIBLE);
            } else {
                txtComment.setVisibility(View.GONE);
            }
        }

        return convertView;
    }
}
