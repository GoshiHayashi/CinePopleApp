package course.examples.cinepople.adapter;

import android.content.Context;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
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
import course.examples.cinepople.domain.Booking;

public class BookingAdapter extends RecyclerView.Adapter<BookingAdapter.TicketViewHolder> {

    private static final String TAG = "BookingAdapter";

    private Context context;
    private List<Booking> bookingList;
    private OnTicketClickListener listener;

    public interface OnTicketClickListener {
        void onTicketClick(Booking booking);
    }

    public BookingAdapter(Context context, List<Booking> bookingList, OnTicketClickListener listener) {
        this.context = context;
        this.bookingList = bookingList != null ? bookingList : new ArrayList<>();
        this.listener = listener;
    }

    public BookingAdapter() {
        this.bookingList = new ArrayList<>();
    }

    // Cập nhật dữ liệu mới
    public void setBookingList(List<Booking> newBookingList) {
        this.bookingList = newBookingList != null ? newBookingList : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TicketViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Cập nhật context nếu dùng constructor rỗng
        if (context == null) context = parent.getContext();
        View view = LayoutInflater.from(context).inflate(R.layout.item_ticket, parent, false);
        return new TicketViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TicketViewHolder holder, int position) {
        Booking booking = bookingList.get(position);
        if (booking == null) return;

        // 1. Bind dữ liệu Text
        holder.tvMovieTitle.setText(booking.getMovieTitle());

        // Cinema + Room
        String location = booking.getCinemaName();
        if (booking.getRoomName() != null && !booking.getRoomName().isEmpty()) {
            location += " - " + booking.getRoomName();
        }
        holder.tvCinema.setText(location);

        // Xử lý Ngày & Giờ (Format từ ISO String)
        holder.tvDateTime.setText(formatDate(booking.getShowtimeDate()));

        if (booking.getSeats() != null && !booking.getSeats().isEmpty()) {
            String seatsStr = TextUtils.join(", ", booking.getSeats());
            holder.tvSeats.setText(seatsStr);
        } else {
            holder.tvSeats.setText("--");
        }

        // 2. Xử lý trạng thái (Màu sắc và Text)
        String status = booking.getStatus() != null ? booking.getStatus().toLowerCase() : "";

        if (status.equals("confirmed") || status.equals("paid") || status.equals("success")) {
            holder.tvStatus.setText("ĐÃ THANH TOÁN");
            holder.tvStatus.setTextColor(ContextCompat.getColor(context, android.R.color.holo_green_dark));
        } else {
            holder.tvStatus.setText("CHƯA THANH TOÁN");
            holder.tvStatus.setTextColor(ContextCompat.getColor(context, android.R.color.holo_red_dark));
        }


        // 4. Xử lý sự kiện Click
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onTicketClick(booking);
            }
        });
    }

    @Override
    public int getItemCount() {
        return bookingList != null ? bookingList.size() : 0;
    }

    // --- Helper: Format ngày giờ (Đã tối ưu hóa và thêm Log) ---
    private String formatDate(String isoDate) {
        if (isoDate == null || isoDate.isEmpty()) return "N/A";

        Locale parseLocale = Locale.US;
        TimeZone utcTimezone = TimeZone.getTimeZone("UTC");

        SimpleDateFormat outputFormat = new SimpleDateFormat("HH:mm • dd/MM/yyyy", Locale.getDefault());

        // 1. Pattern chính xác nhất (có milliseconds)
        SimpleDateFormat inputFormatMs = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", parseLocale);
        inputFormatMs.setTimeZone(utcTimezone);

        // 2. Pattern dự phòng (KHÔNG có milliseconds)
        SimpleDateFormat inputFormatSec = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", parseLocale);
        inputFormatSec.setTimeZone(utcTimezone);

        try {
            Log.v(TAG, "formatDate: Attempting with Milliseconds pattern.");
            Date date = inputFormatMs.parse(isoDate);
            return outputFormat.format(date);

        } catch (ParseException e1) {
            Log.d(TAG, "formatDate: Milliseconds failed. Trying seconds pattern.");
            try {
                Date date = inputFormatSec.parse(isoDate);
                return outputFormat.format(date);

            } catch (ParseException e2) {
                // Nếu cả hai đều thất bại, Log lỗi chi tiết
                Log.e(TAG, "formatDate: Failed all patterns for input: " + isoDate + ". Error: " + e2.getMessage());
                return "Lỗi định dạng ngày";
            }
        } catch (Exception e) {
            Log.e(TAG, "formatDate: General exception.", e);
            return "Lỗi định dạng ngày";
        }
    }

    // ViewHolder Class
    public static class TicketViewHolder extends RecyclerView.ViewHolder {

        ImageView imgPoster;
        TextView tvMovieTitle, tvDateTime, tvCinema, tvSeats, tvStatus;

        public TicketViewHolder(@NonNull View itemView) {
            super(itemView);

            // Ánh xạ ID
            tvMovieTitle = itemView.findViewById(R.id.tv_movie_title);
            tvDateTime = itemView.findViewById(R.id.tv_date_time); // ID đã sửa
            tvCinema = itemView.findViewById(R.id.tv_cinema); // ID đã sửa
            tvSeats = itemView.findViewById(R.id.tv_seats);
            tvStatus = itemView.findViewById(R.id.tv_status);
        }
    }
}