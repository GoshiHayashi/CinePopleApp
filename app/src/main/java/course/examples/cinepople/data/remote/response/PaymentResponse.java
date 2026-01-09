package course.examples.cinepople.data.remote.response;

import com.google.gson.annotations.SerializedName;

public class PaymentResponse {

    @SerializedName("bookingId")
    private String bookingId;

    @SerializedName("status")
    private String status;      // Ví dụ: "paid"

    @SerializedName("message")
    private String message;     // Ví dụ: "Thanh toán thành công..."

    @SerializedName("qrCode")
    private String qrCode;      // Chuỗi Base64 của ảnh QR

    private String paymentUrl;
    // Getters
    public String getBookingId() { return bookingId; }
    public String getStatus() { return status; }
    public String getMessage() { return message; }
    public String getQrCode() { return qrCode; }
    public String getPaymentUrl() {return paymentUrl;}
}