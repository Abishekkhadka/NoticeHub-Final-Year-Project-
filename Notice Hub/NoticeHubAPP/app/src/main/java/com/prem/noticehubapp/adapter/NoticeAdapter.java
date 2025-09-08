package com.prem.noticehubapp.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.prem.noticehubapp.R;
import com.prem.noticehubapp.dto.NoticeDto;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class NoticeAdapter extends RecyclerView.Adapter<NoticeAdapter.NoticeViewHolder> {

    private List<NoticeDto> notices;
    private final OnNoticeClickListener listener;
    private final SimpleDateFormat apiDateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US);
    private final SimpleDateFormat displayDateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.US);

    public NoticeAdapter(List<NoticeDto> notices, OnNoticeClickListener listener) {
        this.notices = notices;
        this.listener = listener;
    }

    public void setNotices(List<NoticeDto> newNotices) {
        this.notices = newNotices;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public NoticeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_notice_card, parent, false);
        return new NoticeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NoticeViewHolder holder, int position) {
        holder.bind(notices.get(position));
    }

    @Override
    public int getItemCount() {
        return notices.size();
    }

    class NoticeViewHolder extends RecyclerView.ViewHolder {
        TextView title, date, viewButton, newIndicator;

        NoticeViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.tv_notice_title);
            date = itemView.findViewById(R.id.tv_notice_date);
            viewButton = itemView.findViewById(R.id.tv_view);
            newIndicator = itemView.findViewById(R.id.tv_new_indicator);
        }

        void bind(final NoticeDto notice) {
            title.setText(notice.getTitle());
            try {
                String dt = notice.getDatetime();
                if (dt != null && dt.contains(".")) dt = dt.substring(0, dt.indexOf("."));
                Date parsedDate = apiDateFormat.parse(dt);
                date.setText(displayDateFormat.format(parsedDate));
            } catch (Exception e) {
                date.setText("Date unavailable");
            }

            newIndicator.setVisibility(notice.isRead() ? View.GONE : View.VISIBLE);

            viewButton.setOnClickListener(v -> {
                if (listener != null) listener.onNoticeClick(notice, getAdapterPosition());
            });
        }
    }

    public interface OnNoticeClickListener {
        void onNoticeClick(NoticeDto notice, int position);
    }
}
