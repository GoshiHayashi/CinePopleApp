package course.examples.cinepople.viewmodel;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import course.examples.cinepople.data.remote.api.ApiClient;
import course.examples.cinepople.data.remote.api.ApiService;
import course.examples.cinepople.data.remote.request.UserUpdateRequest;
import course.examples.cinepople.data.repository.UserRepository;
import course.examples.cinepople.domain.User;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PersonalInfoViewModel extends ViewModel {

    private static final String TAG = "PersonalInfoViewModel";

    private final UserRepository repository;
    private final ApiService apiService;

    private final MutableLiveData<User> userLiveData = new MutableLiveData<>();
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();

    public PersonalInfoViewModel() {
        repository = new UserRepository();
        apiService = ApiClient.getClient().create(ApiService.class);
    }

    public LiveData<User> getUser() { return userLiveData; }
    public LiveData<String> getErrorMessage() { return errorMessage; }

    public void loadUserProfile(String userId) {
        if (userId == null || userId.isEmpty()) {
            errorMessage.setValue("ID người dùng không hợp lệ.");
            return;
        }
        repository.getUserProfile(userId, userLiveData, errorMessage);
    }

    // 🟢 HÀM GỌI API (Đã sửa lại đúng logic ViewModel)
    // Hàm này nhận userId và object Request đã đóng gói từ Activity
    public void updateUserProfile(String userId, UserUpdateRequest request) {

        Log.d(TAG, "updateUserProfile: Sending PUT request to API...");

        apiService.updateUserProfile(userId, request).enqueue(new Callback<Object>() {
            @Override
            public void onResponse(Call<Object> call, Response<Object> response) {
                if (response.isSuccessful()) {
                    Log.i(TAG, "Update Success.");
                    // Load lại data mới nhất để cập nhật UI
                    loadUserProfile(userId);
                } else {
                    try {
                        String errorBody = response.errorBody() != null ? response.errorBody().string() : "Unknown error";
                        Log.e(TAG, "Update Failed: " + response.code() + " | Body: " + errorBody);
                        errorMessage.setValue("Lỗi server: " + response.code());
                    } catch (Exception e) {
                        errorMessage.setValue("Lỗi cập nhật: " + response.message());
                    }
                }
            }

            @Override
            public void onFailure(Call<Object> call, Throwable t) {
                Log.e(TAG, "API Error: " + t.getMessage());
                errorMessage.setValue("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    // Cập nhật Avatar (Gọi sau khi upload ảnh lên Cloudinary)
    public void updateAvatar(String userId, String imageUrl) {
        User currentUser = userLiveData.getValue();
        if (currentUser == null) return;

        // Tạo request giữ nguyên thông tin cũ, chỉ thay đổi PhotoURL
        UserUpdateRequest request = new UserUpdateRequest(
                currentUser.getName(),
                currentUser.getPhone(),
                currentUser.getDob(),
                currentUser.getGender(),
                imageUrl // URL ảnh mới
        );

        updateUserProfile(userId, request);
    }
}