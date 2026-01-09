package course.examples.cinepople.domain;

public class ChatMessage {
    private String message;
    private boolean isUser;

    // 🟢 THÊM: Trường mới để lưu thời gian
    private long timestamp;

    // Constructor cũ (chỉ 2 tham số)
    public ChatMessage(String message, boolean isUser) {
        this.message = message;
        this.isUser = isUser;
        // Gán thời gian hiện tại
        this.timestamp = System.currentTimeMillis();
    }

    // 🟢 THÊM: Constructor mới (3 tham số) - FIX LỖI CỦA BẠN
    public ChatMessage(String message, boolean isUser, long timestamp) {
        this.message = message;
        this.isUser = isUser;
        this.timestamp = timestamp;
    }

    // 🟢 THÊM: Getter cho timestamp
    public long getTimestamp() { return timestamp; }

    public String getMessage() { return message; }
    public boolean isUser() { return isUser; }
}