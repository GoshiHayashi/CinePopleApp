package course.examples.cinepople.data.remote.response;
import com.google.gson.annotations.SerializedName;

public class LoginResponse {

    @SerializedName("id")
    private String id;

    @SerializedName("email")
    private String email;

    @SerializedName("name")
    private String name;
    @SerializedName("isNewUser")
    private boolean isNewUser;

    public String getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getName() {
        return name;
    }

    public boolean isNewUser() {
        return isNewUser;
    }
}
