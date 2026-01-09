package course.examples.cinepople.viewmodel;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import course.examples.cinepople.data.repository.MovieRepository;
import course.examples.cinepople.data.repository.VoucherRepository; // 🟢 Import VoucherRepository
import course.examples.cinepople.domain.Movie;

public class ReviewSummaryViewModel extends ViewModel {

    private static final String TAG = "ReviewSummaryViewModel";

    // Repositories
    private final MovieRepository movieRepository;
    private final VoucherRepository voucherRepository; // 🟢 Khai báo VoucherRepository

    // LiveData Movie
    private final MutableLiveData<Movie> movieData = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>();
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();

    // LiveData Voucher
    private final MutableLiveData<Double> voucherDiscount = new MutableLiveData<>(); // 🟢 LiveData cho Voucher

    public ReviewSummaryViewModel() {
        this.movieRepository = new MovieRepository();
        this.voucherRepository = new VoucherRepository(); // 🟢 Khởi tạo VoucherRepository
    }

    // =========================================================
    // 1. GETTERS (LiveData)
    // =========================================================

    public LiveData<Movie> getMovieData() {
        return movieData;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public LiveData<Double> getVoucherDiscount() { // 🟢 Getter cho Voucher
        return voucherDiscount;
    }

    // =========================================================
    // 2. LOGIC MOVIE
    // =========================================================

    public void loadMovieInfo(String movieId) {
        if (movieId == null || movieId.isEmpty()) {
            Log.e(TAG, "loadMovieInfo: MovieID is null/empty");
            return;
        }

        isLoading.setValue(true);
        Log.d(TAG, "loadMovieInfo: Bắt đầu tải thông tin phim ID: " + movieId);

        // Proxy hứng dữ liệu THÀNH CÔNG
        MutableLiveData<Movie> successProxy = new MutableLiveData<Movie>() {
            @Override
            public void postValue(Movie value) {
                super.postValue(value);
                movieData.postValue(value);
                isLoading.postValue(false);
            }

            @Override
            public void setValue(Movie value) {
                super.setValue(value);
                movieData.setValue(value);
                isLoading.setValue(false);
            }
        };

        // Proxy hứng dữ liệu LỖI
        MutableLiveData<String> errorProxy = new MutableLiveData<String>() {
            @Override
            public void postValue(String value) {
                super.postValue(value);
                errorMessage.postValue(value);
                isLoading.postValue(false);
            }

            @Override
            public void setValue(String value) {
                super.setValue(value);
                errorMessage.setValue(value);
                isLoading.setValue(false);
            }
        };

        // Gọi Repository (Giả định hàm getMovieDetail nhận 3 tham số này)
        movieRepository.getMovieDetail(movieId, successProxy, errorProxy);
    }

    // =========================================================
    // 3. LOGIC VOUCHER (Đã chuyển ra ngoài loadMovieInfo)
    // =========================================================

    /**
     * Gọi API kiểm tra voucher
     * @return LiveData để Activity observe kết quả
     */
    public LiveData<Double> checkVoucher(String code, double orderTotal) {
        // Reset giá trị cũ trước khi gọi mới để tránh trigger observer sai
        voucherDiscount.setValue(null);

        // Gọi Repository để check voucher (kết quả sẽ được post vào voucherDiscount)
        voucherRepository.checkVoucher(code, orderTotal, voucherDiscount);

        return voucherDiscount;
    }
}