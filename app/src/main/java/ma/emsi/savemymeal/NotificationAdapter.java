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

public class NotificationAdapter extends ArrayAdapter<NotificationItem> {

    public NotificationAdapter(@NonNull Context context, @NonNull List<NotificationItem> notifications) {
        super(context, 0, notifications);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_notification, parent, false);
        }

        NotificationItem item = getItem(position);
        if (item != null) {
            TextView txtIcon = convertView.findViewById(R.id.itemNotifStatusIcon);
            TextView txtTitle = convertView.findViewById(R.id.itemNotifTitle);
            TextView txtDate = convertView.findViewById(R.id.itemNotifDate);
            TextView txtMessage = convertView.findViewById(R.id.itemNotifMessage);

            txtIcon.setText(item.isRead() ? "✓" : "🔵");
            txtTitle.setText(item.getTitle() != null ? item.getTitle() : "Notification");
            txtDate.setText(item.getCreatedAt() != null ? item.getCreatedAt() : "");
            txtMessage.setText(item.getMessage() != null ? item.getMessage() : "");
        }

        return convertView;
    }
}
