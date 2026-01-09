package course.examples.cinepople.data.repository;

import android.util.Log;
import androidx.lifecycle.MutableLiveData;

import java.util.List;

import course.examples.cinepople.data.remote.api.ApiClient;
import course.examples.cinepople.data.remote.api.ApiService;
import course.examples.cinepople.data.remote.response.ApiResponse;
import course.examples.cinepople.domain.Region;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegionRepository {

    private static final String TAG = "RegionRepository";
    private final ApiService apiService;

    public RegionRepository() {
        // Khởi tạo ApiService thay vì Firestore
        this.apiService = ApiClient.getClient().create(ApiService.class);
    }

    public void fetchRegions(MutableLiveData<List<Region>> regions, MutableLiveData<String> errorMessage) {

        Log.d(TAG, "fetchRegions: Bắt đầu gọi API lấy danh sách khu vực...");

        // 🟢 GỌI API VỚI WRAPPER ApiResponse
        apiService.getAllRegions().enqueue(new Callback<ApiResponse<List<Region>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<Region>>> call, Response<ApiResponse<List<Region>>> response) {
                Log.d(TAG, "fetchRegions HTTP Code: " + response.code());

                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<List<Region>> apiResponse = response.body();

                    // 🟢 Kiểm tra logic success từ server
                    if (apiResponse.isSuccess() && apiResponse.getData() != null) {
                        List<Region> result = apiResponse.getData();
                        Log.d(TAG, "fetchRegions Success: Nhận được " + result.size() + " khu vực.");
                        regions.postValue(result);
                    } else {
                        String msg = apiResponse.getMessage() != null ? apiResponse.getMessage() : "Lỗi dữ liệu server.";
                        Log.e(TAG, "fetchRegions Logic Error: " + msg);
                        errorMessage.postValue(msg);
                    }
                } else {
                    String msg = "Lỗi tải khu vực: " + response.message() + " (" + response.code() + ")";
                    Log.e(TAG, "fetchRegions HTTP Error: " + msg);
                    errorMessage.postValue(msg);
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<Region>>> call, Throwable t) {
                Log.e(TAG, "fetchRegions Failure: " + t.getMessage());
                errorMessage.postValue("Lỗi kết nối: " + t.getMessage());
            }
        });
    }
}