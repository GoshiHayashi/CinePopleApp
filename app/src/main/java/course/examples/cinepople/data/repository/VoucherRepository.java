package course.examples.cinepople.data.repository;

import android.util.Log;
import androidx.lifecycle.MutableLiveData;

import course.examples.cinepople.data.remote.api.ApiClient;
import course.examples.cinepople.data.remote.api.ApiService;
import course.examples.cinepople.data.remote.request.VoucherApplyRequest;
import course.examples.cinepople.data.remote.response.ApiResponse;
import course.examples.cinepople.data.remote.response.VoucherResponseData; // Import mới
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class VoucherRepository {
    private static final String TAG = "VoucherRepository";
    private final ApiService apiService;

    public VoucherRepository() {
        this.apiService = ApiClient.getClient().create(ApiService.class);
    }

    public void checkVoucher(String code, double orderTotal, MutableLiveData<Double> liveData) {
        VoucherApplyRequest request = new VoucherApplyRequest(code, orderTotal);

        apiService.applyVoucher(request).enqueue(new Callback<ApiResponse<VoucherResponseData>>() {
            @Override
            public void onResponse(Call<ApiResponse<VoucherResponseData>> call, Response<ApiResponse<VoucherResponseData>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    VoucherResponseData data = response.body().getData();
                    if (data != null && data.isValid()) {
                        Double discount = data.getDiscountAmount();
                        liveData.postValue(discount != null ? discount : 0.0);
                    } else {
                        liveData.postValue(0.0); // Mã không hợp lệ
                    }
                } else {
                    Log.e(TAG, "API Error: " + response.code());
                    liveData.postValue(-1.0); // 🟢 SỬA: Trả về -1.0 khi lỗi Server
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<VoucherResponseData>> call, Throwable t) {
                Log.e(TAG, "Network Error: " + t.getMessage());
                liveData.postValue(-1.0); // 🟢 SỬA: Trả về -1.0 khi lỗi Mạng
            }
        });
    }
}