package course.examples.cinepople.viewmodel;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.List;

import course.examples.cinepople.data.repository.MovieRepository;
import course.examples.cinepople.domain.Movie;
import course.examples.cinepople.domain.Review; // 🟢 Nhớ import Review

public class MovieDetailsViewModel extends ViewModel {

    private static final String TAG = "MovieDetailsViewModel";
    private MovieRepository movieRepository;

    private MutableLiveData<Movie> movieDetails = new MutableLiveData<>();

    // 🟢 1. Khai báo biến chứa danh sách Review
    private MutableLiveData<List<Review>> reviewsList = new MutableLiveData<>();

    private MutableLiveData<Boolean> isLoading = new MutableLiveData<>();
    private MutableLiveData<String> errorMessage = new MutableLiveData<>();

    public MovieDetailsViewModel() {
        this.movieRepository = new MovieRepository();
    }

    public LiveData<Movie> getMovieDetails() { return movieDetails; }

    // 🟢 2. Thêm Getter cho Review List (Activity cần cái này để Observe)
    public LiveData<List<Review>> getReviewsList() { return reviewsList; }

    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<String> getErrorMessage() { return errorMessage; }

    // --- Hàm lấy chi tiết phim ---
    public void fetchMovieDetail(String movieId) {
        isLoading.setValue(true);
        Log.d(TAG, "fetchMovieDetail: Bắt đầu tải phim ID: " + movieId);

        // Proxy cho Thành công
        MutableLiveData<Movie> successReceiver = new MutableLiveData<Movie>() {
            @Override
            public void postValue(Movie value) {
                Log.d(TAG, "Nhận dữ liệu (Background Thread): " + (value != null ? value.getTitle() : "null"));
                movieDetails.postValue(value);
                isLoading.postValue(false);
            }

            @Override
            public void setValue(Movie value) {
                Log.d(TAG, "Nhận dữ liệu (Main Thread): " + (value != null ? value.getTitle() : "null"));
                movieDetails.setValue(value);
                isLoading.setValue(false);
            }
        };

        // Proxy cho Lỗi
        MutableLiveData<String> errorReceiver = new MutableLiveData<String>() {
            @Override
            public void postValue(String value) {
                Log.e(TAG, "Nhận lỗi (Background Thread): " + value);
                errorMessage.postValue(value);
                isLoading.postValue(false);
            }

            @Override
            public void setValue(String value) {
                Log.e(TAG, "Nhận lỗi (Main Thread): " + value);
                errorMessage.setValue(value);
                isLoading.setValue(false);
            }
        };

        // Gọi Repository lấy chi tiết phim
        movieRepository.getMovieDetail(movieId, successReceiver, errorReceiver);

    } // 🟢 Kết thúc hàm fetchMovieDetail ở đây

    // =========================================================
    // 🟢 3. HÀM loadReviews PHẢI NẰM RA NGOÀI (Ngang hàng)
    // =========================================================
    public void loadReviews(String movieId) {
        Log.d(TAG, "loadReviews: Đang tải đánh giá cho phim ID: " + movieId);
        // Gọi xuống Repository để lấy danh sách đánh giá
        // Lưu ý: Đảm bảo MovieRepository đã có hàm getMovieReviews
        movieRepository.getMovieReviews(movieId, reviewsList, errorMessage);
    }
    // Thêm biến LiveData để báo trạng thái gửi thành công
    private final MutableLiveData<Boolean> postReviewSuccess = new MutableLiveData<>();

    public LiveData<Boolean> getPostReviewSuccess() { return postReviewSuccess; }

    public void sendReview(String movieId, int rating, String comment) {
        // Log ra để kiểm tra xem dữ liệu gửi đi là gì
        Log.d(TAG, "Sending Review -> MovieID: " + movieId +
                " | Rating (Float): " + rating +
                " | Rating (Int): " + Math.round(rating) +
                " | Comment: " + comment);

        if (rating == 0) {
            errorMessage.setValue("Vui lòng chọn số sao đánh giá!");
            return;
        }
        // ...

        // Gọi Repository (Code repository giữ nguyên, vì nó gọi constructor của ReviewRequest đã sửa ở trên)
        movieRepository.postReview(movieId, rating, comment, postReviewSuccess, errorMessage);
    }
}