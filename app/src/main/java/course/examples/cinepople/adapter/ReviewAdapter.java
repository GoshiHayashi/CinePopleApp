package course.examples.cinepople.adapter;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

import course.examples.cinepople.R;
import course.examples.cinepople.domain.Review;

public class ReviewAdapter extends RecyclerView.Adapter<ReviewAdapter.ReviewViewHolder> {

    private static final String TAG = "ReviewAdapter";

    private Context context;
    private List<Review> reviewList;

    public ReviewAdapter() {
        this.reviewList = new ArrayList<>();
    }

    public void setReviewList(List<Review> list) {
        this.reviewList = list;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ReviewViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context = parent.getContext();
        View view = LayoutInflater.from(context).inflate(R.layout.item_review, parent, false);
        return new ReviewViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReviewViewHolder holder, int position) {
        Review review = reviewList.get(position);

        // 1. Bind dữ liệu
        holder.tvName.setText(review.getUserName() != null ? review.getUserName() : "Anonymous");
        holder.tvComment.setText(review.getComment());
        holder.ratingBar.setRating(review.getRating());

        // 2. Format và Bind ngày giờ
        holder.tvDate.setText(formatDate(review.getCreatedAt()));

        // 3. Load Avatar
        Glide.with(context)
                .load(review.getUserAvatar())
                .placeholder(R.drawable.default_avatar)
                .circleCrop()
                .into(holder.imgAvatar);
    }

    @Override
    public int getItemCount() {
        return reviewList != null ? reviewList.size() : 0;
    }

    private String formatDate(String isoDate) {
        if (isoDate == null || isoDate.isEmpty()) return "N/A";

        SimpleDateFormat outputFormat = new SimpleDateFormat("HH:mm • dd/MM/yyyy", Locale.getDefault());

        // 🟢 BƯỚC 1: XỬ LÝ TIMESTAMP (Kiểm tra nếu chuỗi chỉ chứa số)
        if (isoDate.matches("\\d+")) {
            try {
                long timestampSeconds = Long.parseLong(isoDate);
                // Unix timestamp là giây, cần * 1000 để chuyển sang milliseconds
                Date date = new Date(timestampSeconds * 1000);
                return outputFormat.format(date);
            } catch (NumberFormatException e) {
                // Trường hợp lỗi ép kiểu (rất hiếm nếu đã qua regex check)
                Log.e(TAG, "Format Error: Invalid Unix timestamp format.");
                return "Lỗi thời gian";
            }
        }

        // 🟢 BƯỚC 2: XỬ LÝ CHUỖI ISO (Logic cũ)
        // Nếu không phải timestamp, chạy logic ISO cũ
        Locale parseLocale = Locale.US;
        TimeZone utcTimezone = TimeZone.getTimeZone("UTC");

        // Pattern chính xác nhất (có milliseconds)
        SimpleDateFormat inputFormatMs = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", parseLocale);
        inputFormatMs.setTimeZone(utcTimezone);

        // Pattern dự phòng (KHÔNG có milliseconds)
        SimpleDateFormat inputFormatSec = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", parseLocale);
        inputFormatSec.setTimeZone(utcTimezone);

        try {
            Date date = inputFormatMs.parse(isoDate);
            return outputFormat.format(date);

        } catch (ParseException e1) {
            try {
                Date date = inputFormatSec.parse(isoDate);
                return outputFormat.format(date);

            } catch (ParseException e2) {
                Log.e(TAG, "formatDate: Failed all patterns for input: " + isoDate + " - " + e2.getMessage());
                return "Lỗi định dạng ngày";
            }
        } catch (Exception e) {
            Log.e(TAG, "formatDate: General exception.", e);
            return "Lỗi định dạng ngày";
        }
    }

    static class ReviewViewHolder extends RecyclerView.ViewHolder {
        ImageView imgAvatar;
        TextView tvName, tvDate, tvComment;
        RatingBar ratingBar;

        public ReviewViewHolder(@NonNull View itemView) {
            super(itemView);
            // Ánh xạ ID
            imgAvatar = itemView.findViewById(R.id.img_avatar);
            tvName = itemView.findViewById(R.id.tv_username);
            tvDate = itemView.findViewById(R.id.tv_date);
            tvComment = itemView.findViewById(R.id.tv_comment);
            ratingBar = itemView.findViewById(R.id.rating_bar_item);
        }
    }
}