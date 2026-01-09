package course.examples.cinepople.data.repository;

import android.util.Log;
import androidx.lifecycle.MutableLiveData;

import course.examples.cinepople.data.remote.api.ApiClient;
import course.examples.cinepople.data.remote.api.ApiService;
import course.examples.cinepople.data.remote.request.PaymentRequest;
import course.examples.cinepople.data.remote.response.ApiResponse;
import course.examples.cinepople.data.remote.response.PaymentResponse; // 🟢
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PaymentRepository {
    private static final String TAG = "PaymentRepository";
    private final ApiService apiService;

    public PaymentRepository() {
        this.apiService = ApiClient.getClient().create(ApiService.class);
    }

    // 🟢 SỬA: Tham số LiveData dùng PaymentResponse
    public void processPayment(String bookingId, String method,
                               MutableLiveData<PaymentResponse> success,
                               MutableLiveData<String> error) {

        Log.d(TAG, "Processing Payment: ID=" + bookingId);

        PaymentRequest request = new PaymentRequest(bookingId, method);

        apiService.createPayment(request).enqueue(new Callback<ApiResponse<PaymentResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<PaymentResponse>> call, Response<ApiResponse<PaymentResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<PaymentResponse> apiResponse = response.body();

                    if (apiResponse.isSuccess() && apiResponse.getData() != null) {
                        // 🟢 Thành công: postValue PaymentResponse
                        success.postValue(apiResponse.getData());
                    } else {
                        String msg = apiResponse.getMessage() != null ? apiResponse.getMessage() : "Thanh toán thất bại.";
                        error.postValue(msg);
                    }
                } else {
                    error.postValue("Lỗi thanh toán: " + response.message());
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<PaymentResponse>> call, Throwable t) {
                error.postValue("Lỗi kết nối: " + t.getMessage());
            }
        });
    }
}