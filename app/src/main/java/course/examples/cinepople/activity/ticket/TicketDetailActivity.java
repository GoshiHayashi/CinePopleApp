package course.examples.cinepople.activity.ticket;

import android.Manifest;
import android.content.ContentValues;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.util.Base64;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.io.OutputStream;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

import course.examples.cinepople.R;
import course.examples.cinepople.databinding.ActivityTicketDetailBinding;
import course.examples.cinepople.databinding.ItemTicketRowBinding;
import course.examples.cinepople.domain.Booking;

public class TicketDetailActivity extends AppCompatActivity {

    private static final String TAG = "TicketDetailActivity";
    public static final String BOOKING_OBJECT_KEY = "BOOKING_OBJECT";
    private static final int REQUEST_WRITE_STORAGE = 1;

    private ActivityTicketDetailBinding binding;
    private Booking currentBooking;

    private ImageView btnReturn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityTicketDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        Log.d(TAG, "onCreate: TicketDetailActivity started.");

        currentBooking = (Booking) getIntent().getSerializableExtra(BOOKING_OBJECT_KEY);

        if (currentBooking == null) {
            Log.e(TAG, "onCreate: Error - Booking object is NULL.");
            Toast.makeText(this, "Không tìm thấy thông tin vé.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        setupReturnButton();
        setupTicketUI(currentBooking);
    }


    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_WRITE_STORAGE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                saveQrCodeImage();
            } else {
                Toast.makeText(this, "Không có quyền lưu trữ. Không thể tải ảnh.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    // --- UI SETUP & BINDING ---

    private void setupToolbar() {
        setSupportActionBar(binding.toolbarTicketDetail);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }
        binding.toolbarTicketDetail.setNavigationOnClickListener(v -> onBackPressed());
    }

    private void setupTicketUI(Booking booking) {
        binding.ticketTitle.setText("TICKET\n" + booking.getMovieTitle());
        binding.tvMovieTitle.setText(booking.getMovieTitle());

        // Decode và hiển thị QR Code
        if (booking.getQrCode() != null && !booking.getQrCode().isEmpty()) {
            decodeAndDisplayQrCode(booking.getQrCode(), binding.imgQrCode);
        } else {
            Log.w(TAG, "QR Code data is missing in Booking object. Hiding QR view.");
            binding.imgQrCode.setVisibility(View.GONE);
        }

        // Bind các hàng thông tin chi tiết
        String dateAndTime = formatDate(booking.getShowtimeDate());
        String seatsString = TextUtils.join(", ", booking.getSeats());
        String hall = booking.getRoomName() != null ? booking.getRoomName() : "N/A";

        setRowData(binding.rowCinema, "Cinema", booking.getCinemaName());
        setRowData(binding.rowDate, "Date & Time", dateAndTime);
        setRowData(binding.rowHall, "Hall", hall);
        setRowData(binding.rowSeats, "Seats", seatsString);
        setRowData(binding.rowCost, "Cost", String.format(Locale.US, "%,.0f VNĐ (PAID)", booking.getTotalPrice()));

        // Gán Listener
        binding.btnDownload.setOnClickListener(v -> handleDownload());
    }

    private void setupReturnButton() {
        binding.btnReturn.setOnClickListener(v -> onBackPressed());
    }

    private void setRowData(ItemTicketRowBinding rowBinding, String label, String value) {
        rowBinding.tvRowLabel.setText(label);
        rowBinding.tvRowValue.setText(value);
    }


    private void handleDownload() {
        // Kiểm tra quyền (sử dụng ContextCompat cho tính tương thích)
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, REQUEST_WRITE_STORAGE);
            return;
        }

        saveQrCodeImage();
    }

    private void saveQrCodeImage() {
        if (currentBooking == null || currentBooking.getQrCode() == null) {
            Toast.makeText(this, "Không có dữ liệu QR để lưu.", Toast.LENGTH_SHORT).show();
            return;
        }

        Bitmap qrBitmap = decodeBase64ToBitmap(currentBooking.getQrCode());

        if (qrBitmap != null) {
            String savedUri = saveBitmapToStorage(qrBitmap, "CinePople_Ticket_" + currentBooking.getId());

            if (savedUri != null) {
                Toast.makeText(this, "Đã lưu vé thành công!", Toast.LENGTH_LONG).show();
                Log.d(TAG, "QR Code saved successfully to: " + savedUri);
            } else {
                Toast.makeText(this, "Lỗi khi lưu ảnh.", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this, "Lỗi giải mã ảnh QR.", Toast.LENGTH_SHORT).show();
        }
    }

    private String saveBitmapToStorage(Bitmap bitmap, String fileName) {
        String mimeType = "image/jpeg";
        String displayName = fileName + "_" + System.currentTimeMillis() + ".jpeg";

        try {
            ContentValues values = new ContentValues();
            values.put(MediaStore.MediaColumns.DISPLAY_NAME, displayName);
            values.put(MediaStore.MediaColumns.MIME_TYPE, mimeType);
            // Lưu vào thư mục Pictures > CinePople Tickets
            values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/CinePople Tickets");

            Uri uri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);

            if (uri != null) {
                try (OutputStream outputStream = getContentResolver().openOutputStream(uri)) {
                    if (outputStream != null) {
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 90, outputStream);
                        return uri.toString();
                    }
                }
            }
            return null;

        } catch (Exception e) {
            Log.e(TAG, "Error saving bitmap to storage.", e);
            return null;
        }
    }

    // --- UTILITY FUNCTIONS ---

    private void decodeAndDisplayQrCode(String base64DataUri, ImageView imageView) {
        try {
            String[] parts = base64DataUri.split(",");
            String base64Image = parts.length > 1 ? parts[1] : base64DataUri;

            byte[] decodedString = Base64.decode(base64Image, Base64.DEFAULT);
            Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);

            imageView.setImageBitmap(decodedByte);

        } catch (Exception e) {
            Log.e(TAG, "Error decoding QR Code Base64.", e);
            imageView.setImageResource(R.drawable.ic_qr);
        }
    }

    private Bitmap decodeBase64ToBitmap(String base64DataUri) {
        try {
            String[] parts = base64DataUri.split(",");
            String base64Image = parts.length > 1 ? parts[1] : base64DataUri;
            byte[] decodedString = Base64.decode(base64Image, Base64.DEFAULT);
            return BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
        } catch (Exception e) {
            Log.e(TAG, "Error decoding QR Code Base64 for saving.", e);
            return null;
        }
    }


    private String formatDate(String isoDate) {
        if (isoDate == null || isoDate.isEmpty()) return "N/A";

        Locale parseLocale = Locale.US;
        TimeZone utcTimezone = TimeZone.getTimeZone("UTC");
        SimpleDateFormat outputFormat = new SimpleDateFormat("HH:mm • dd/MM/yyyy", Locale.getDefault());

        SimpleDateFormat inputFormatMs = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS", parseLocale);
        inputFormatMs.setTimeZone(utcTimezone);

        SimpleDateFormat inputFormatSec = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", parseLocale);
        inputFormatSec.setTimeZone(utcTimezone);

        String cleanIsoDate = isoDate.replace("Z", "");

        try {
            Date date = inputFormatMs.parse(cleanIsoDate);
            return outputFormat.format(date);
        } catch (ParseException e1) {
            try {
                Date date = inputFormatSec.parse(cleanIsoDate);
                return outputFormat.format(date);
            } catch (ParseException e2) {
                Log.e(TAG, "Date Parsing Error for: " + isoDate + ", failed both formats.", e2);
                return "Lỗi thời gian";
            }
        } catch (Exception e) {
            Log.e(TAG, "General Date Parsing Error.", e);
            return "N/A";
        }
    }
}