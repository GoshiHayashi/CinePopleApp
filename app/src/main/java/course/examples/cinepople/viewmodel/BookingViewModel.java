package course.examples.cinepople.viewmodel;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.google.firebase.auth.FirebaseAuth;

import java.util.List;

import course.examples.cinepople.data.repository.BookingRepository;
import course.examples.cinepople.domain.Booking;

public class BookingViewModel extends ViewModel {

    private static final String TAG = "BookingViewModel";
    private final BookingRepository repository;

    // LiveData kết quả đặt vé thành công
    private final MutableLiveData<Booking> bookingResult = new MutableLiveData<>();

    // 🟢 2. LiveData cho việc LẤY LỊCH SỬ (Kết quả trả về là List Booking)
    private final MutableLiveData<List<Booking>> bookingList = new MutableLiveData<>();

    // Trạng thái chung
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>();
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();

    public BookingViewModel() {
        this.repository = new BookingRepository();
        Log.d(TAG, "BookingViewModel initialized.");
    }

    // --- Getters ---
    public LiveData<Booking> getBookingResult() { return bookingResult; }
    public LiveData<List<Booking>> getBookings() { return bookingList; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<String> getErrorMessage() { return errorMessage; }

    // =========================================================
    // 🟢 CHỨC NĂNG 1: TẠO BOOKING MỚI (POST)
    // =========================================================
    public void createBooking(String showtimeId, List<String> seats, String voucherCode) {
        isLoading.setValue(true);
        errorMessage.setValue(null);
        bookingResult.setValue(null);

        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            Log.e(TAG, "createBooking: User is null.");
            errorMessage.setValue("Vui lòng đăng nhập để thực hiện đặt vé!");
            isLoading.setValue(false);
            return;
        }

        // Xử lý chuỗi Voucher (tránh null)
        String finalVoucher = (voucherCode == null || voucherCode.trim().isEmpty()) ? "" : voucherCode.trim();

        Log.d(TAG, "createBooking: Requesting for ShowID=" + showtimeId +
                ", Seats=" + seats.size() + ", Voucher=" + finalVoucher);

        // 🟢 Proxy hứng dữ liệu THÀNH CÔNG từ Repository
        MutableLiveData<Booking> successProxy = new MutableLiveData<Booking>() {
            @Override
            public void postValue(Booking value) {
                super.postValue(value);
                Log.d(TAG, "createBooking: Success via Proxy.");
                bookingResult.postValue(value); // Cập nhật LiveData chính
                isLoading.postValue(false);
            }
        };

        // 🟢 Proxy hứng dữ liệu LỖI từ Repository
        MutableLiveData<String> errorProxy = new MutableLiveData<String>() {
            @Override
            public void postValue(String value) {
                super.postValue(value);
                Log.e(TAG, "createBooking: Error via Proxy -> " + value);
                errorMessage.postValue(value); // Cập nhật LiveData lỗi
                isLoading.postValue(false);
            }
        };

        // 🟢 GỌI REPOSITORY (Truyền tham số rời, KHÔNG truyền BookingRequest)
        repository.createBooking(showtimeId, seats, finalVoucher, successProxy, errorProxy);
    }

    // =========================================================
    // 🟢 CHỨC NĂNG 2: LẤY LỊCH SỬ ĐẶT VÉ (GET)
    // =========================================================
    public void loadBookingHistory() {
        isLoading.setValue(true);
        errorMessage.setValue(null);

        Log.d(TAG, "loadBookingHistory: Fetching data...");

        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            errorMessage.setValue("Vui lòng đăng nhập để xem lịch sử!");
            isLoading.setValue(false);
            return;
        }

        // Proxy hứng List<Booking>
        MutableLiveData<List<Booking>> successProxy = new MutableLiveData<List<Booking>>() {
            @Override
            public void postValue(List<Booking> value) {
                super.postValue(value);
                Log.d(TAG, "loadBookingHistory: Success. Count=" + (value != null ? value.size() : 0));
                bookingList.postValue(value);
                isLoading.postValue(false);
            }
        };

        MutableLiveData<String> errorProxy = new MutableLiveData<String>() {
            @Override
            public void postValue(String value) {
                super.postValue(value);
                Log.e(TAG, "loadBookingHistory: Error -> " + value);
                errorMessage.postValue(value);
                isLoading.postValue(false);
            }
        };

        repository.getBookingHistory(successProxy, errorProxy);
    }
}