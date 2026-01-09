package course.examples.cinepople.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.Map;

import course.examples.cinepople.data.repository.UserRepository;
import course.examples.cinepople.domain.User;

public class ProfileViewModel extends ViewModel {

    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>();
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<User> updateSuccess = new MutableLiveData<>();

    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<String> getErrorMessage() { return errorMessage; }
    public LiveData<User> getUpdateSuccess() { return updateSuccess; }

    public void updateProfile(String userId, Map<String, Object> data) {
        isLoading.setValue(true);

        // Gọi API (Ví dụ dùng RetrofitClient trực tiếp hoặc qua Repository)
        /* RetrofitClient.getInstance().getApiService().updateUserProfile(userId, data)
            .enqueue(new Callback<ApiResponse<User>>() {
                @Override
                public void onResponse(Call<ApiResponse<User>> call, Response<ApiResponse<User>> response) {
                    isLoading.setValue(false);
                    if (response.isSuccessful() && response.body() != null) {
                        updateSuccess.setValue(response.body().getData());
                    } else {
                        errorMessage.setValue("Cập nhật thất bại: " + response.message());
                    }
                }

                @Override
                public void onFailure(Call<ApiResponse<User>> call, Throwable t) {
                    isLoading.setValue(false);
                    errorMessage.setValue("Lỗi kết nối: " + t.getMessage());
                }
            });
        */

        // ⚠️ Lưu ý: Bạn cần implement phần gọi API thực tế ở trên vào đây
    }
}