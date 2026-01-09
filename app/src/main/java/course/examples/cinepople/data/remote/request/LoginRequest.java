package course.examples.cinepople.data.remote.request;

public class LoginRequest {
    private String email;
    private String password;
    private String firebaseToken; // ID Token từ Firebase

    public LoginRequest(String email, String password, String firebaseToken) {
        this.email = email;
        this.password = password;
        this.firebaseToken = firebaseToken;
    }
}