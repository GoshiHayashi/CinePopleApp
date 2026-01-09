package course.examples.cinepople.domain;
import com.google.gson.annotations.SerializedName;

public class User {
    @SerializedName("id")
    private String id;
    @SerializedName("displayName")
    private String name;
    @SerializedName("email")
    private String email;
    @SerializedName("phone")
    private String phone;
    @SerializedName("dob")
    private String dob;
    @SerializedName("gender")
    private String gender;
    @SerializedName("photoURL")
    private String photoUrl;
    @SerializedName("rank")
    private String rank;
    @SerializedName("totalPending")
    private int totalPending;
    @SerializedName("currentPoint")
    private int currentPoint;

    public User() {}
    public User(String name, String email, String phone, String dob, String gender, String photoUrl) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.dob = dob;
        this.gender = gender;
        this.photoUrl = photoUrl;
    }

    public String getId() { return id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getDob() { return dob; }
    public void setDob(String dob) { this.dob = dob; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getPhotoUrl() { return photoUrl; }
    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }
    public void getPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }

    public String getRank() { return rank; }
    public void setRank(String rank) { this.rank = rank; }
    public int getTotalPending() { return this.totalPending; }
    public int getCurrentPoint() { return this.currentPoint; }
}
