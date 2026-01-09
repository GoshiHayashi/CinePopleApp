package course.examples.cinepople.data.remote.request;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;

public class BookingRequest implements Serializable {

    @SerializedName("showtimeId")
    private String showtimeId;

    @SerializedName("seats")
    private List<String> seats;

    // 🟢 SỬA QUAN TRỌNG: Đổi tên key JSON gửi đi thành "code"
    // Server backend thường thống nhất tên này với API check voucher
    @SerializedName("code")
    private String voucherCode;

    public BookingRequest(String showtimeId, List<String> seats, String voucherCode) {
        this.showtimeId = showtimeId;
        this.seats = seats;
        this.voucherCode = voucherCode;
    }

    public String getVoucherCode() {
        return voucherCode;
    }

    public String getShowtimeId() {
        return showtimeId;
    }

    public List<String> getSeats() {
        return seats;
    }
}