package course.examples.cinepople.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.ArrayList;
import java.util.List;

import course.examples.cinepople.data.remote.response.ChatResponse;
import course.examples.cinepople.data.repository.ChatRepository;
import course.examples.cinepople.domain.ChatMessage;

public class ChatbotViewModel extends ViewModel {

    private final ChatRepository repository;
    private final MutableLiveData<List<ChatMessage>> chatHistory = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Boolean> isSending = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();

    public ChatbotViewModel() {
        this.repository = new ChatRepository();
        // Khởi tạo lịch sử chat với tin nhắn chào mừng đầu tiên
        addMessage(new ChatMessage("Chào bạn! Tôi là Chatbot của CinePople. Tôi có thể giúp gì cho bạn?", false));
    }

    public LiveData<List<ChatMessage>> getChatHistory() { return chatHistory; }
    public LiveData<Boolean> getIsSending() { return isSending; }
    public LiveData<String> getErrorMessage() { return errorMessage; }

    public void sendMessage(String message) {
        isSending.setValue(true);
        addMessage(new ChatMessage(message, true)); // Thêm tin nhắn user vào lịch sử

        // Proxy để hứng kết quả Bot trả về
        MutableLiveData<ChatResponse> successProxy = new MutableLiveData<>() {
            @Override
            public void postValue(ChatResponse value) {
                isSending.postValue(false);
                if (value != null && value.getResponseMessage() != null) {
                    addMessage(new ChatMessage(value.getResponseMessage(), false)); // Thêm tin nhắn Bot
                }
            }
        };

        MutableLiveData<String> errorProxy = new MutableLiveData<>() {
            @Override
            public void postValue(String value) {
                isSending.postValue(false);
                errorMessage.postValue(value);
                addMessage(new ChatMessage("Xin lỗi, tôi không thể kết nối tới server. Vui lòng thử lại.", false));
            }
        };

        repository.sendMessage(message, successProxy, errorProxy);
    }

    // Hàm phụ trợ để cập nhật lịch sử chat
    private void addMessage(ChatMessage message) {
        List<ChatMessage> currentList = chatHistory.getValue();
        if (currentList != null) {
            currentList.add(message);
            chatHistory.setValue(currentList); // Dùng setValue vì nó luôn được gọi trên Main Thread
        }
    }
}