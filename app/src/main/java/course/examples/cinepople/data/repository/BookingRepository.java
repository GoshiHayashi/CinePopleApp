package course.examples.cinepople.data.repository;

import android.util.Log;

import androidx.lifecycle.MutableLiveData;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.gson.Gson;

import java.util.List;

import course.examples.cinepople.data.remote.api.ApiClient;
import course.examples.cinepople.data.remote.api.ApiService;
import course.examples.cinepople.data.remote.request.BookingRequest;
import course.examples.cinepople.data.remote.response.ApiResponse;
import course.examples.cinepople.domain.Booking;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BookingRepository {

    private static final String TAG = "BookingRepository";
    private final ApiService apiService;
    private final Gson gson; // Dùng để log JSON body

    public BookingRepository() {
        this.apiService = ApiClient.getClient().create(ApiService.class);
        this.gson = new Gson();
    }

    // ========================================================================
    // 🟢 1. TẠO BOOKING MỚI (POST)
    // ========================================================================
    public void createBooking(String showtimeId, List<String> seats, String voucherCode,
                              MutableLiveData<Booking> success, MutableLiveData<String> error) {

        // 1. Kiểm tra đăng nhập
        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            error.postValue("Vui lòng đăng nhập để thực hiện chức năng này.");
            return;
        }

        // 🟢 2. Xử lý Voucher: Nếu rỗng -> Gán NULL (để GSON không gửi trường này đi)
        String codeToSend = null;
        if (voucherCode != null && !voucherCode.trim().isEmpty()) {
            codeToSend = voucherCode.trim();
        }

        // 3. Tạo Request Object
        BookingRequest request = new BookingRequest(showtimeId, seats, codeToSend);

        // 🟢 4. Log JSON để kiểm tra (Quan trọng để debug lỗi 400)
        String jsonBody = gson.toJson(request);
        Log.d(TAG, "createBooking JSON Payload: " + jsonBody);

        // 5. Gọi API
        apiService.createBooking(request).enqueue(new Callback<ApiResponse<Booking>>() {
            @Override
            public void onResponse(Call<ApiResponse<Booking>> call, Response<ApiResponse<Booking>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<Booking> apiResponse = response.body();
                    if (apiResponse.isSuccess()) {
                        Log.d(TAG, "Booking Success: ID=" + apiResponse.getData().getId());
                        success.postValue(apiResponse.getData());
                    } else {
                        String msg = apiResponse.getMessage() != null ? apiResponse.getMessage() : "Đặt vé thất bại.";
                        Log.e(TAG, "Logic Error: " + msg);
                        error.postValue(msg);
                    }
                } else {
                    handleHttpError(response, error);
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Booking>> call, Throwable t) {
                Log.e(TAG, "Network Failure: " + t.getMessage());
                error.postValue("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    // ========================================================================
    // 🟢 2. LẤY LỊCH SỬ ĐẶT VÉ (GET)
    // ========================================================================
    public void getBookingHistory(MutableLiveData<List<Booking>> success, MutableLiveData<String> error) {

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();

        if (currentUser == null) {
            error.postValue("Vui lòng đăng nhập để xem lịch sử.");
            return;
        }

        String userId = currentUser.getUid();
        Log.d(TAG, "getBookingHistory: Fetching list for UserID: " + userId);

        apiService.getBookingHistory().enqueue(new Callback<ApiResponse<List<Booking>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<Booking>>> call, Response<ApiResponse<List<Booking>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<List<Booking>> apiResponse = response.body();

                    if (apiResponse.isSuccess()) {
                        List<Booking> list = apiResponse.getData();
                        Log.d(TAG, "Get History Success. Count: " + (list != null ? list.size() : 0));
                        success.postValue(list);
                    } else {
                        String msg = apiResponse.getMessage();
                        Log.e(TAG, "Logic Error: " + msg);
                        error.postValue(msg);
                    }
                } else {
                    handleHttpError(response, error);
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<Booking>>> call, Throwable t) {
                Log.e(TAG, "Network Failure: " + t.getMessage());
                error.postValue("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    // ========================================================================
    // 🟢 HÀM XỬ LÝ LỖI HTTP CHUNG
    // ========================================================================
    private void handleHttpError(Response<?> response, MutableLiveData<String> errorData) {
        String errorMessage = "Lỗi không xác định (" + response.code() + ")";

        try {
            if (response.errorBody() != null) {
                String errorJson = response.errorBody().string();
                Log.e(TAG, "Raw Error Body: " + errorJson);

                // Thử parse lỗi JSON từ server
                try {
                    ApiResponse<?> errorResponse = gson.fromJson(errorJson, ApiResponse.class);
                    if (errorResponse != null && errorResponse.getMessage() != null) {
                        errorMessage = errorResponse.getMessage();
                    }
                } catch (Exception jsonEx) {
                    // Nếu không phải JSON (ví dụ HTML lỗi), bỏ qua và dùng mã lỗi mặc định
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error reading error body: " + e.getMessage());
        }

        if (response.code() == 400) {
            if (errorMessage.contains("Lỗi không xác định")) {
                errorMessage = "Dữ liệu không hợp lệ. Vui lòng kiểm tra lại thông tin vé/voucher.";
            }
        } else if (response.code() == 401) {
            errorMessage = "Phiên đăng nhập hết hạn.";
        } else if (response.code() == 500) {
            errorMessage = "Lỗi máy chủ nội bộ.";
        }

        Log.e(TAG, "Final Error Message: " + errorMessage);
        errorData.postValue(errorMessage);
    }
}