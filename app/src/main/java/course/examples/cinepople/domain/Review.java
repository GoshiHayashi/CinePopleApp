package course.examples.cinepople.domain;

import com.google.gson.JsonObject;
import com.google.gson.annotations.SerializedName;
import com.google.gson.JsonElement; // 🟢 Import thư viện này
import java.io.Serializable;

public class Review implements Serializable {
    @SerializedName("id")
    private String id;

    @SerializedName("userName")
    private String userName;

    @SerializedName("userAvatar")
    private String userAvatar;

    @SerializedName("rating")
    private float rating;

    @SerializedName("comment")
    private String comment;

    // 🟢 SỬA: Đổi từ String sang JsonElement để tránh lỗi "Expected String but was Object"
    @SerializedName("createdAt")
    private JsonElement createdAt;

    // Getters
    public String getId() { return id; }
    public String getUserName() { return userName; }
    public String getUserAvatar() { return userAvatar; }
    public float getRating() { return rating; }
    public String getComment() { return comment; }


    public String getCreatedAt() {
        if (createdAt == null) return "";

        // Trường hợp 1: Nếu Server trả về String (chuỗi ISO)
        if (createdAt.isJsonPrimitive()) {
            return createdAt.getAsString();
        }

        // 🟢 Trường hợp 2: Nếu Server trả về Object {"_seconds": 17xxxx}
        if (createdAt.isJsonObject()) {
            JsonObject jsonObject = createdAt.getAsJsonObject();
            if (jsonObject.has("_seconds")) {
                // Lấy giá trị _seconds (Unix timestamp) và trả về dưới dạng chuỗi số
                return String.valueOf(jsonObject.get("_seconds").getAsLong());
            }
        }

        return "";
    }
}