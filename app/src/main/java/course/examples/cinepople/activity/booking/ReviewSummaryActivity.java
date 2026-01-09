package course.examples.cinepople.activity.booking;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat; // 🟢 Dùng thư viện này để lấy màu an toàn
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.CenterCrop;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.bumptech.glide.request.RequestOptions;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

import course.examples.cinepople.R;
import course.examples.cinepople.databinding.ActivityReviewSummaryBinding;
import course.examples.cinepople.domain.Movie;
import course.examples.cinepople.viewmodel.BookingViewModel;
import course.examples.cinepople.viewmodel.ReviewSummaryViewModel;

public class ReviewSummaryActivity extends AppCompatActivity {

    private static final String TAG = "ReviewSummaryActivity";
    private ActivityReviewSummaryBinding binding;
    private ReviewSummaryViewModel viewModel;
    private BookingViewModel bookingViewModel;

    private String showtimeId;
    private String movieId;
    private String sessionTime;
    private String cinemaName;
    private ArrayList<String> selectedSeats;

    private double packagePrice;
    private double discountAmount = 0.0;
    private String appliedVoucherCode = ""; // Mã voucher đã được xác thực

    private Observer<Double> voucherObserver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityReviewSummaryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        Log.d(TAG, "onCreate: Activity started.");

        viewModel = new ViewModelProvider(this).get(ReviewSummaryViewModel.class);
        bookingViewModel = new ViewModelProvider(this).get(BookingViewModel.class);

        setupToolbar();
        getDataFromIntent();
        setupBookingDetails();
        setupPriceDetails();

        if (movieId != null) {
            viewModel.loadMovieInfo(movieId);
        }

        setupVoucherInputListener(); // 🟢 Thêm logic lắng nghe nhập liệu
        observeViewModel();
        observeBookingViewModel();

        binding.btnContinue.setOnClickListener(v -> onContinueClicked());
        binding.btnApplyVoucher.setOnClickListener(v -> handleApplyVoucher());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (viewModel != null && viewModel.getVoucherDiscount() != null && voucherObserver != null) {
            viewModel.getVoucherDiscount().removeObserver(voucherObserver);
        }
    }

    private void setupToolbar() {
        setSupportActionBar(binding.appBarLayout);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("");
            binding.appBarLayout.setNavigationOnClickListener(v -> onBackPressed());
        }
    }

    // 🟢 MỚI: Tự động reset voucher nếu người dùng sửa mã mà chưa bấm Apply
    private void setupVoucherInputListener() {
        binding.etVoucherCode.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // Nếu mã đang áp dụng khác với mã đang nhập -> Reset trạng thái về chưa áp dụng
                if (!appliedVoucherCode.isEmpty() && !s.toString().trim().equals(appliedVoucherCode)) {
                    appliedVoucherCode = "";
                    discountAmount = 0.0;
                    binding.layoutVoucherDiscount.setVisibility(View.GONE);
                    binding.etVoucherCode.setTextColor(ContextCompat.getColor(getApplicationContext(), R.color.text_color)); // Hoặc màu text mặc định
                    setupPriceDetails(); // Tính lại giá gốc
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void handleApplyVoucher() {
        String inputCode = binding.etVoucherCode.getText().toString().trim();

        // Ẩn bàn phím
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (getCurrentFocus() != null) {
            imm.hideSoftInputFromWindow(getCurrentFocus().getWindowToken(), 0);
        }

        if (inputCode.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập mã Voucher", Toast.LENGTH_SHORT).show();
            return;
        }

        // UI Loading
        binding.btnApplyVoucher.setEnabled(false);
        binding.btnApplyVoucher.setText("...");

        // Remove old observer
        if (viewModel.getVoucherDiscount() != null && voucherObserver != null) {
            viewModel.getVoucherDiscount().removeObserver(voucherObserver);
        }

        double orderTotal = packagePrice + (packagePrice * 0.1);
        Log.d(TAG, "Checking voucher: " + inputCode);

        voucherObserver = discount -> {
            if (discount == null) return;

            // UI Reset
            binding.btnApplyVoucher.setEnabled(true);
            binding.btnApplyVoucher.setText("APPLY");

            if (discount > 0) {
                // Thành công
                discountAmount = discount;
                appliedVoucherCode = inputCode;
                Toast.makeText(this, "Áp dụng thành công!", Toast.LENGTH_SHORT).show();

                binding.layoutVoucherDiscount.setVisibility(View.VISIBLE);
                // 🟢 Dùng ContextCompat để lấy màu an toàn
                binding.etVoucherCode.setTextColor(ContextCompat.getColor(this, android.R.color.holo_green_dark));
            } else if (discount == 0.0) {
                // Mã sai
                discountAmount = 0;
                appliedVoucherCode = "";
                Toast.makeText(this, "Mã không hợp lệ hoặc hết hạn", Toast.LENGTH_SHORT).show();

                binding.layoutVoucherDiscount.setVisibility(View.GONE);
                binding.etVoucherCode.setTextColor(ContextCompat.getColor(this, android.R.color.holo_red_dark));
            } else {
                // Lỗi mạng (-1.0)
                discountAmount = 0;
                appliedVoucherCode = "";
                Toast.makeText(this, "Lỗi kết nối", Toast.LENGTH_SHORT).show();
                binding.layoutVoucherDiscount.setVisibility(View.GONE);
            }

            setupPriceDetails();

            // Remove observer
            if (viewModel.getVoucherDiscount() != null) {
                viewModel.getVoucherDiscount().removeObserver(voucherObserver);
            }
        };

        viewModel.checkVoucher(inputCode, orderTotal).observe(this, voucherObserver);
    }

    private void setupPriceDetails() {
        int seatCount = selectedSeats != null ? selectedSeats.size() : 0;

        double vat = packagePrice * 0.1;
        double subTotalWithVat = packagePrice + vat;
        double finalPay = subTotalWithVat - discountAmount;

        if (finalPay < 0) finalPay = 0;

        binding.labelPackagePrice.setText("Standard (x" + seatCount + ")");
        binding.tvPackagePrice.setText(formatCurrency(packagePrice));
        binding.tvVat.setText(formatCurrency(vat));

        if (discountAmount > 0) {
            binding.tvVoucherDiscount.setText("- " + formatCurrency(discountAmount));
            binding.layoutVoucherDiscount.setVisibility(View.VISIBLE);
        } else {
            binding.layoutVoucherDiscount.setVisibility(View.GONE);
        }

        binding.tvActualPay.setText(formatCurrency(finalPay));
    }

    private void onContinueClicked() {
        if (selectedSeats == null || selectedSeats.isEmpty()) {
            Toast.makeText(this, "Lỗi: Vui lòng chọn ghế.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Kiểm tra lần cuối: Nếu ô nhập trống mà appliedCode vẫn còn (trường hợp hiếm), thì reset
        if (binding.etVoucherCode.getText().toString().trim().isEmpty()) {
            appliedVoucherCode = "";
        }

        Log.d(TAG, "Initiating Booking. Code used: " + appliedVoucherCode);
        bookingViewModel.createBooking(showtimeId, selectedSeats, appliedVoucherCode);
    }

    private void observeBookingViewModel() {
        bookingViewModel.getBookingResult().observe(this, booking -> {
            if (booking != null) {
                Log.d(TAG, "Booking API Success. ID: " + booking.getId());
                navigateToPaymentScreen(booking.getId(), booking.getTotalPrice());
            }
        });

        bookingViewModel.getErrorMessage().observe(this, error -> {
            if (error != null) {
                Toast.makeText(this, error, Toast.LENGTH_LONG).show();
            }
        });

        bookingViewModel.getIsLoading().observe(this, isLoading -> {
            if (isLoading) {
                binding.btnContinue.setEnabled(false);
                binding.btnContinue.setText("Processing...");
            } else {
                binding.btnContinue.setEnabled(true);
                binding.btnContinue.setText("CONTINUE");
            }
        });
    }

    private void navigateToPaymentScreen(String bookingId, double finalPrice) {
        Intent intent = new Intent(this, PaymentActivity.class);
        intent.putExtra(PaymentActivity.BOOKING_ID_KEY, bookingId);
        intent.putExtra(PaymentActivity.TOTAL_PAYMENT_KEY, finalPrice);
        startActivity(intent);
    }

    private void getDataFromIntent() {
        Intent intent = getIntent();
        showtimeId = intent.getStringExtra("SESSION_ID");
        sessionTime = intent.getStringExtra("SESSION_TIME");
        selectedSeats = intent.getStringArrayListExtra("SELECTED_SEATS");
        packagePrice = intent.getDoubleExtra("FINAL_PRICE", 0.0);
        cinemaName = intent.getStringExtra("CINEMA_NAME");
        movieId = intent.getStringExtra("MOVIE_ID");
    }

    private void setupBookingDetails() {
        setRowData(binding.rowCinema.getRoot(), "Cinema", getSafeString(cinemaName));
        setRowData(binding.rowPackage.getRoot(), "Package", "Standard");
        String seatsStr = (selectedSeats != null && !selectedSeats.isEmpty()) ? String.join(", ", selectedSeats) : "Chưa chọn";
        setRowData(binding.rowSeats.getRoot(), "Seat(s)", seatsStr);
        SimpleDateFormat sdf = new SimpleDateFormat("MMM d, yyyy", Locale.US);
        setRowData(binding.rowDate.getRoot(), "Date", sdf.format(new Date()));
        String endTime = calculateEndTime(sessionTime, 120);
        setRowData(binding.rowHours.getRoot(), "Hours", getSafeString(sessionTime) + " - " + endTime);
    }

    private void observeViewModel() {
        viewModel.getMovieData().observe(this, movie -> {
            if (movie != null) {
                updateMovieHeader(movie);
                try {
                    int durationInt = Integer.parseInt(movie.getDuration());
                    String endTime = calculateEndTime(sessionTime, durationInt);
                    TextView tvValueHours = binding.rowHours.getRoot().findViewById(R.id.tv_value);
                    tvValueHours.setText(sessionTime + " - " + endTime);
                } catch (Exception e) { /* Ignore */ }
            }
        });
    }

    private void updateMovieHeader(Movie movie) {
        RequestOptions requestOptions = new RequestOptions().transform(new CenterCrop(), new RoundedCorners(24));
        Glide.with(this).load(movie.getPosterUrl()).apply(requestOptions).into(binding.layoutMovieInfo.imgPoster);
        binding.layoutMovieInfo.tvMovieTitle.setText(getSafeString(movie.getTitle()));
        String genres = (movie.getGenres() != null) ? String.join(", ", movie.getGenres()) : "N/A";
        binding.layoutMovieInfo.tvGenre.setText("Genre: " + genres);
        binding.layoutMovieInfo.tvDuration.setText("Duration: " + getSafeString(movie.getDuration()) + " minutes");
        binding.layoutMovieInfo.tvAgeRating.setText(getSafeString(movie.getAgeRating()));
    }

    private String getSafeString(String input) { return input != null ? input : ""; }

    private void setRowData(View rootView, String label, String value) {
        TextView tvLabel = rootView.findViewById(R.id.tv_label);
        TextView tvValue = rootView.findViewById(R.id.tv_value);
        if (tvLabel != null) tvLabel.setText(label);
        if (tvValue != null) tvValue.setText(value);
    }

    // 🟢 SỬA: Dùng Locale Việt Nam để format tiền tệ đúng chuẩn (10.000 đ)
    private String formatCurrency(double amount) {
        return String.format(new Locale("vi", "VN"), "%,.0f đ", amount);
    }

    private String calculateEndTime(String startTime, int durationMinutes) {
        if (startTime == null) return "--:--";
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.US);
            Date date = sdf.parse(startTime);
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(date);
            calendar.add(Calendar.MINUTE, durationMinutes);
            return sdf.format(calendar.getTime());
        } catch (Exception e) { return "--:--"; }
    }
}