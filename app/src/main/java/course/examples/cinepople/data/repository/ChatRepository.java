package course.examples.cinepople.data.repository;

import android.util.Log;
import androidx.lifecycle.MutableLiveData;

import course.examples.cinepople.data.remote.api.ApiClient;
import course.examples.cinepople.data.remote.api.ApiService;
import course.examples.cinepople.data.remote.request.ChatRequest;
import course.examples.cinepople.data.remote.response.ChatResponse;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ChatbotRepository {
    private static final String TAG = "ChatbotRepository";
    private final ApiService apiService;

    public ChatbotRepository() {
        this.apiService = ApiClient.getClient().create(ApiService.class);
    }

    public void sendMessage(String message, MutableLiveData<ChatResponse> success, MutableLiveData<String> error) {
        ChatRequest request = new ChatRequest(message);

        // Giả định ApiService có hàm postChatMessage
        apiService.postChatMessage(request).enqueue(new Callback<ChatResponse>() {
            @Override
            public void onResponse(Call<ChatResponse> call, Response<ChatResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Log.d(TAG, "Bot Response Success.");
                    success.postValue(response.body());
                } else {
                    Log.e(TAG, "Bot API Error: " + response.code());
                    error.postValue("Lỗi Chatbot (" + response.code() + ").");
                }
            }

            @Override
            public void onFailure(Call<ChatResponse> call, Throwable t) {
                Log.e(TAG, "Network Failure: " + t.getMessage());
                error.postValue("Lỗi kết nối mạng.");
            }
        });
    }
}