package course.examples.cinepople.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import course.examples.cinepople.data.remote.response.PaymentResponse; // 🟢
import course.examples.cinepople.data.repository.PaymentRepository;

public class PaymentViewModel extends ViewModel {

    private final PaymentRepository repository;

    // 🟢 SỬA: LiveData chứa PaymentResponse
    private final MutableLiveData<PaymentResponse> paymentSuccess = new MutableLiveData<>();
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>();

    public PaymentViewModel() {
        this.repository = new PaymentRepository();
    }

    public LiveData<PaymentResponse> getPaymentSuccess() { return paymentSuccess; }
    public LiveData<String> getErrorMessage() { return errorMessage; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }

    public void confirmPayment(String bookingId, String paymentMethod) {
        isLoading.setValue(true);
        errorMessage.setValue(null);

        // Proxy để hứng kết quả PaymentResponse
        MutableLiveData<PaymentResponse> successProxy = new MutableLiveData<PaymentResponse>() {
            @Override
            public void postValue(PaymentResponse value) {
                super.postValue(value);
                paymentSuccess.postValue(value);
                isLoading.postValue(false);
            }
        };

        MutableLiveData<String> errorProxy = new MutableLiveData<String>() {
            @Override
            public void postValue(String value) {
                super.postValue(value);
                errorMessage.postValue(value);
                isLoading.postValue(false);
            }
        };

        repository.processPayment(bookingId, paymentMethod, successProxy, errorProxy);
    }
}