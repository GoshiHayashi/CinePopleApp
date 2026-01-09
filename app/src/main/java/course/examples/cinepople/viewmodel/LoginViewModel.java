package course.examples.cinepople.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import course.examples.cinepople.data.remote.request.LoginRequest;
import course.examples.cinepople.data.remote.response.LoginResponse;
import course.examples.cinepople.data.repository.AuthRepository;

public class LoginViewModel extends ViewModel {

    private final AuthRepository repository;
    private final MutableLiveData<LoginResponse> loginSuccess = new MutableLiveData<>();
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>();
    public LoginViewModel() {
        this.repository = new AuthRepository();
    }

    public LiveData<LoginResponse> getLoginSuccess() {
        return loginSuccess;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public void setLoadingStatus(boolean isLoading) {
        this.isLoading.setValue(isLoading);
    }

    /**
     * Thực hiện đăng nhập bằng cách gọi Custom API
     * @param request Object chứa email, password, và firebaseToken
     */
    public void login(LoginRequest request) {
        // 1. Reset trạng thái và bắt đầu Loading
        isLoading.setValue(true);
        errorMessage.setValue(null);
        loginSuccess.setValue(null);

        // Proxy LiveData để xử lý loading khi nhận kết quả từ Repository
        MutableLiveData<LoginResponse> successProxy = new MutableLiveData<LoginResponse>() {
            @Override
            public void postValue(LoginResponse value) {
                super.postValue(value);
                loginSuccess.postValue(value);
                isLoading.postValue(false); // 🟢 Tắt loading khi thành công
            }
        };

        MutableLiveData<String> errorProxy = new MutableLiveData<String>() {
            @Override
            public void postValue(String value) {
                super.postValue(value);
                errorMessage.postValue(value);
                isLoading.postValue(false); // 🟢 Tắt loading khi có lỗi
            }
        };

        repository.login(request, successProxy, errorProxy);
    }
}