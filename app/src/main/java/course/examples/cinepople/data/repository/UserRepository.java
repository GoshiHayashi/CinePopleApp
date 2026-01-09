package course.examples.cinepople.data.repository;

import android.util.Log;

import androidx.lifecycle.MutableLiveData;
import course.examples.cinepople.data.remote.api.ApiClient;
import course.examples.cinepople.data.remote.api.ApiService;
import course.examples.cinepople.data.remote.response.ApiResponse;
import course.examples.cinepople.domain.User;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class UserRepository {

    // 🟢 Khai báo TAG để lọc log dễ dàng trong Logcat
    private static final String TAG = "UserRepository";

    private final ApiService apiService;

    public UserRepository() {
        apiService = ApiClient.getClient().create(ApiService.class);
    }

    public void getUserProfile(String userId, MutableLiveData<User> userLiveData, MutableLiveData<String> errorLiveData) {

        Log.d(TAG, "getUserProfile: START fetching for UserID: " + userId);

        apiService.getUserProfile(userId).enqueue(new Callback<ApiResponse<User>>() {
            @Override
            public void onResponse(Call<ApiResponse<User>> call, Response<ApiResponse<User>> response) {
                // 🟢 Log 2: Server đã phản hồi, kiểm tra HTTP Code
                Log.d(TAG, "onResponse: Server responded. HTTP Code: " + response.code());

                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<User> apiResponse = response.body();

                    // 🟢 Log 3: Kiểm tra nội dung body trả về
                    Log.d(TAG, "onResponse: Body received. API Status Success: " + apiResponse.isSuccess());

                    if (apiResponse.isSuccess() && apiResponse.getData() != null) {
                        User user = apiResponse.getData();

                        Log.i(TAG, "onResponse: SUCCESS! User data: " + user.getName() + " - " + user.getEmail());

                        userLiveData.postValue(user);
                    } else {
                        String msg = apiResponse.getMessage();
                        Log.w(TAG, "onResponse: API Logic Error: " + msg);
                        errorLiveData.postValue(msg);
                    }
                } else {
                    // 🟢 Log 6: Lỗi HTTP (404, 500, 401...) hoặc Body null
                    Log.e(TAG, "onResponse: HTTP Error. Message: " + response.message());

                    // Nếu có errorBody, thử đọc nó (tùy chọn)
                    try {
                        if (response.errorBody() != null) {
                            Log.e(TAG, "onResponse: Error Body: " + response.errorBody().string());
                        }
                    } catch (Exception e) { e.printStackTrace(); }

                    errorLiveData.postValue("Lỗi tải thông tin: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<User>> call, Throwable t) {
                // 🟢 Log 7: Lỗi kết nối mạng (Mất mạng, Timeout, DNS...)
                Log.e(TAG, "onFailure: NETWORK ERROR", t); // Truyền t vào để in stack trace
                errorLiveData.postValue("Lỗi kết nối: " + t.getMessage());
            }
        });
    }
}