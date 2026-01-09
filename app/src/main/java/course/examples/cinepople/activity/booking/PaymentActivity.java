package course.examples.cinepople.activity.booking;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import course.examples.cinepople.activity.main.MainActivity;
import course.examples.cinepople.R;
import course.examples.cinepople.databinding.ActivityPaymentBinding;
import course.examples.cinepople.viewmodel.PaymentViewModel;

public class PaymentActivity extends AppCompatActivity {

    private static final String TAG = "PaymentActivity";
    public static final String BOOKING_ID_KEY = "KEY_BOOKING_ID";
    public static final String TOTAL_PAYMENT_KEY = "KEY_TOTAL_PAYMENT";
    public static final String NAV_TARGET_TAB_KEY = "NAV_TAB";
    public static final int TAB_HOME = 0;
    public static final int TAB_TICKETS = 2;

    private ActivityPaymentBinding binding;
    private PaymentViewModel paymentViewModel;
    private String bookingId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityPaymentBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        paymentViewModel = new ViewModelProvider(this).get(PaymentViewModel.class);
        bookingId = getIntent().getStringExtra(BOOKING_ID_KEY);

        // Setup Toolbar
        binding.toolbar.setNavigationOnClickListener(v -> onBackPressed());

        // Lắng nghe sự kiện click thanh toán
        binding.btnPaymentMomo.setOnClickListener(v -> handlePaymentClick("momo"));

        // Quan sát kết quả API lấy link thanh toán
        observePaymentViewModel();

        // 🟢 Kiểm tra DeepLink ngay khi mở (phòng trường hợp Activity bị kill và tạo lại)
        handleDeepLink(getIntent());
    }

    // =================================================================================
    // 🟢 HÀM QUAN TRỌNG NHẤT: Xử lý khi quay lại từ MoMo
    // =================================================================================
    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent); // Cập nhật Intent mới nhất cho Activity
        Log.d(TAG, "onNewIntent: Người dùng đã quay lại App.");

        // Gọi hàm xử lý kết quả
        handleDeepLink(intent);
    }

    private void handleDeepLink(Intent intent) {
        Uri data = intent.getData();
        // Kiểm tra xem có dữ liệu DeepLink không
        if (data != null && "cinepople".equals(data.getScheme())) {
            Log.d(TAG, "DeepLink Data: " + data.toString());

            String resultCode = data.getQueryParameter("resultCode");
            String message = data.getQueryParameter("message");

            // MoMo: resultCode = 0 là Thành công
            if ("0".equals(resultCode)) {
                Log.i(TAG, "Thanh toán MoMo thành công!");

                // 🟢 HIỂN THỊ DIALOG THÀNH CÔNG NGAY LẬP TỨC
                showSuccessDialog();

            } else if (resultCode != null) {
                // Thanh toán thất bại hoặc hủy
                Log.e(TAG, "Thanh toán thất bại: " + message);
                Toast.makeText(this, "Giao dịch thất bại: " + message, Toast.LENGTH_LONG).show();
            }
        }
    }
    // =================================================================================

    private void handlePaymentClick(String method) {
        if (bookingId == null) return;
        // Gọi API lấy link thanh toán
        paymentViewModel.confirmPayment(bookingId, method);
    }

    private void observePaymentViewModel() {
        paymentViewModel.getPaymentSuccess().observe(this, response -> {
            if (response != null && response.getPaymentUrl() != null) {
                // Mở MoMo qua Intent
                try {
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(response.getPaymentUrl()));
                    startActivity(intent);
                } catch (Exception e) {
                    Toast.makeText(this, "Không tìm thấy ứng dụng thanh toán.", Toast.LENGTH_SHORT).show();
                }
            }
        });

    }

    // 🟢 Hàm hiển thị Dialog Thành công
    private void showSuccessDialog() {
        if (isFinishing()) return;

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        // Inflate layout XML đã tạo ở Bước 1
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_payment_success, null);
        builder.setView(dialogView);

        AlertDialog dialog = builder.create();

        // Xử lý nút "Xem Vé" -> Chuyển sang Tab Vé
        dialogView.findViewById(R.id.btn_view_ticket).setOnClickListener(v -> {
            dialog.dismiss();
            navigateToMainTab(TAB_TICKETS);
        });

        // Xử lý nút "Về Trang Chủ" -> Chuyển sang Tab Home
        dialogView.findViewById(R.id.btn_go_home).setOnClickListener(v -> {
            dialog.dismiss();
            navigateToMainTab(TAB_HOME);
        });

        // Làm nền dialog trong suốt (để bo góc đẹp hơn)
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        dialog.setCancelable(false); // Bắt buộc người dùng chọn nút
        dialog.show();
    }

    private void navigateToMainTab(int tabIndex) {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        intent.putExtra(NAV_TARGET_TAB_KEY, tabIndex);
        startActivity(intent);
        finish();
    }
}