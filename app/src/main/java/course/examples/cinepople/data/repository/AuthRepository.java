package course.examples.cinepople.data.repository;

import android.util.Log;
import androidx.lifecycle.MutableLiveData;

import course.examples.cinepople.data.remote.api.ApiClient;
import course.examples.cinepople.data.remote.api.ApiService;
import course.examples.cinepople.data.remote.request.LoginRequest;
import course.examples.cinepople.data.remote.response.ApiResponse;
import course.examples.cinepople.data.remote.response.LoginResponse;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AuthRepository {

    private static final String TAG = "AuthRepository";
    private final ApiService apiService;

    public AuthRepository() {
        this.apiService = ApiClient.getClient().create(ApiService.class);
    }

    /**
     * Thực hiện gọi API đăng nhập tùy chỉnh.
     * @param request Object chứa email, password, và firebaseToken.
     * @param success LiveData hứng kết quả thành công (LoginResponseData).
     * @param error LiveData hứng thông báo lỗi (String).
     */
    public void login(LoginRequest request,
                      MutableLiveData<LoginResponse> success,
                      MutableLiveData<String> error) {

        Log.d(TAG, "Attempting custom login via API...");

        apiService.loginUser(request).enqueue(new Callback<ApiResponse<LoginResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<LoginResponse>> call, Response<ApiResponse<LoginResponse>> response) {
                Log.d(TAG, "Login API HTTP Code: " + response.code());

                if (response.isSuccessful() && response.body() != null) {
                    // Xử lý Body (HTTP 2xx)
                    ApiResponse<LoginResponse> apiResponse = response.body();

                    if (apiResponse.isSuccess() && apiResponse.getData() != null) {
                        // Logic nghiệp vụ thành công
                        success.postValue(apiResponse.getData());
                    } else {
                        // Logic nghiệp vụ thất bại (ví dụ: password sai, user not found, isNewUser=true)
                        String msg = apiResponse.getMessage() != null ? apiResponse.getMessage() : "Lỗi server không rõ.";
                        Log.w(TAG, "Business Logic Failed: " + msg);
                        error.postValue(msg);
                    }
                } else {
                    // Xử lý lỗi HTTP (400, 401, 500...)
                    String msg = "Đăng nhập thất bại. Lỗi HTTP: " + response.code();
                    Log.e(TAG, "HTTP Error: " + msg);
                    error.postValue(msg);
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<LoginResponse>> call, Throwable t) {
                // Xử lý lỗi kết nối
                Log.e(TAG, "API Failure: " + t.getMessage());
                error.postValue("Lỗi kết nối: Không thể kết nối tới máy chủ.");
            }
        });
    }
}