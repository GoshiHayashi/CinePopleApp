package course.examples.cinepople.domain;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;

public class Booking implements Serializable {

    @SerializedName("id")
    private String id;

    @SerializedName("userId")
    private String userId;

    @SerializedName("showtimeId")
    private String showtimeId;

    @SerializedName("movieTitle")
    private String movieTitle;

    @SerializedName("cinemaName")
    private String cinemaName;

    @SerializedName("roomName")
    private String roomName;

    @SerializedName("showtimeDate")
    private String showtimeDate;

    @SerializedName("seats")
    private List<String> seats; // Danh sách mã ghế đã giữ (A1, A2)

    @SerializedName("totalPrice")
    private double totalPrice; // Tổng giá tiền tạm tính

    @SerializedName("status")
    private String status; // Trạng thái: "Pending"

    @SerializedName("expiresAt")
    private String expiresAt; // Thời gian hết hạn giữ chỗ

    @SerializedName("createdAt")
    private String createdAt;

    @SerializedName("qrCode")
    private String qrCode; // Chuỗi Base64 của ảnh QR

    // --- Constructor ---
    public Booking() {}

    // --- Getters ---
    public String getId() { return id; }
    public String getUserId() { return userId; }
    public String getShowtimeId() { return showtimeId; }
    public String getMovieTitle() { return movieTitle; }
    public String getCinemaName() { return cinemaName; }
    public String getRoomName() { return roomName; }
    public String getShowtimeDate() { return showtimeDate; }
    public List<String> getSeats() { return seats; }
    public double getTotalPrice() { return totalPrice; }
    public String getStatus() { return status; }
    public String getExpiresAt() { return expiresAt; }
    public String getCreatedAt() { return createdAt; }

    public String getQrCode() { return qrCode; }
    // --- Setters (Không bắt buộc) ---
    // public void setStatus(String status) { this.status = status; }
}