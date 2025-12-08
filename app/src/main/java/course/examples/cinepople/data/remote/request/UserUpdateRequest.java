package course.examples.cinepople.data.remote.request;
import com.google.gson.annotations.SerializedName;

public class UserUpdateRequest {
    @SerializedName("displayName")
    private String name;

    @SerializedName("phone")
    private String phone;

    @SerializedName("dob")
    private String birthday;

    @SerializedName("gender")
    private String gender;

    @SerializedName("photoURL")
    private String photoURL;

    public UserUpdateRequest(String name, String phone, String birthday, String gender, String photoURL) {
        this.name = name;
        this.phone = phone;
        this.birthday = birthday;
        this.gender = gender;
        this.photoURL = photoURL;
    }
}