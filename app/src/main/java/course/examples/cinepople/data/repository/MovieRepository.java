package course.examples.cinepople.data.repository;

import android.util.Log;
import androidx.lifecycle.MutableLiveData;

import com.google.firebase.auth.FirebaseAuth;

import java.util.List;
import java.util.ArrayList; // Nhớ import ArrayList

import course.examples.cinepople.data.remote.api.ApiClient;
import course.examples.cinepople.data.remote.api.ApiService;
import course.examples.cinepople.data.remote.request.ReviewRequest;
import course.examples.cinepople.data.remote.response.ApiResponse;
import course.examples.cinepople.domain.Movie;
import course.examples.cinepople.domain.Review;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MovieRepository {

    private static final String TAG = "MovieRepository";
    private final ApiService apiService;

    public MovieRepository() {
        this.apiService = ApiClient.getClient().create(ApiService.class);
        Log.d(TAG, "MovieRepository initialized.");
    }

    // ----------------------------------------------------------------
    // 1. LẤY DANH SÁCH PHIM
    // ----------------------------------------------------------------
    public void getAllMovies(MutableLiveData<List<Movie>> moviesLiveData, MutableLiveData<String> errorLiveData) {
        apiService.getAllMovies().enqueue(new Callback<List<Movie>>() {
            @Override
            public void onResponse(Call<List<Movie>> call, Response<List<Movie>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    moviesLiveData.postValue(response.body());
                } else {
                    errorLiveData.postValue("Lỗi tải phim: " + response.message());
                }
            }

            @Override
            public void onFailure(Call<List<Movie>> call, Throwable t) {
                errorLiveData.postValue("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    // ----------------------------------------------------------------
    // 2. LẤY CHI TIẾT PHIM
    // ----------------------------------------------------------------
    public void getMovieDetail(String movieId, MutableLiveData<Movie> movieLiveData, MutableLiveData<String> errorLiveData) {
        Log.d(TAG, "getMovieDetail: Requesting ID: " + movieId);

        apiService.getMovieById(movieId).enqueue(new Callback<Movie>() {
            @Override
            public void onResponse(Call<Movie> call, Response<Movie> response) {
                if (response.isSuccessful() && response.body() != null) {
                    movieLiveData.postValue(response.body());
                } else {
                    errorLiveData.postValue("Lỗi tải chi tiết: " + response.message());
                }
            }

            @Override
            public void onFailure(Call<Movie> call, Throwable t) {
                errorLiveData.postValue("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    // ----------------------------------------------------------------
    // 3. LẤY DANH SÁCH REVIEW
    // ----------------------------------------------------------------
    // 🟢 SỬA TÊN HÀM: getReviews -> getMovieReviews (để khớp với ViewModel)
    // Trong MovieRepository.java

    public void getMovieReviews(String movieId, MutableLiveData<List<Review>> success, MutableLiveData<String> error) {
        Log.d(TAG, "getMovieReviews: Fetching reviews for movie: " + movieId);

        // 🟢 SỬA: Call<ApiResponse<List<Review>>>
        apiService.getMovieReviews(movieId).enqueue(new Callback<ApiResponse<List<Review>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<Review>>> call, Response<ApiResponse<List<Review>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    // 🟢 SỬA: Lấy data từ ApiResponse
                    ApiResponse<List<Review>> apiResponse = response.body();

                    if (apiResponse.isSuccess() && apiResponse.getData() != null) {
                        List<Review> list = apiResponse.getData();
                        Log.d(TAG, "getMovieReviews: Success. Found " + list.size() + " reviews.");
                        success.postValue(list);
                    } else {
                        // Nếu success = false hoặc data null, coi như list rỗng hoặc lỗi
                        Log.w(TAG, "getMovieReviews: Data is null or success=false");
                        success.postValue(new ArrayList<>());
                    }
                } else {
                    // Xử lý lỗi 404 hoặc lỗi khác
                    if (response.code() == 404) {
                        Log.w(TAG, "getMovieReviews: 404 Not Found -> Returning empty list.");
                        success.postValue(new ArrayList<>());
                    } else {
                        Log.e(TAG, "getMovieReviews Error: " + response.code());
                        error.postValue("Lỗi tải đánh giá: " + response.code());
                    }
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<Review>>> call, Throwable t) {
                Log.e(TAG, "getMovieReviews Failure: " + t.getMessage());
                error.postValue("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    // ----------------------------------------------------------------
    // 4. GỬI ĐÁNH GIÁ (POST)
    // ----------------------------------------------------------------
    public void postReview(String movieId, int rating, String comment, MutableLiveData<Boolean> isSuccess, MutableLiveData<String> error) {
        String userId = FirebaseAuth.getInstance().getUid();

        // Truyền thêm userId vào request
        ReviewRequest request = new ReviewRequest( movieId, rating, comment);

        apiService.postReview(request).enqueue(new Callback<Review>() {
            @Override
            public void onResponse(Call<Review> call, Response<Review> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Log.d(TAG, "postReview: Thành công.");
                    isSuccess.postValue(true);
                } else {
                    try {
                        String errorBody = response.errorBody() != null ? response.errorBody().string() : "Unknown error";
                        Log.e(TAG, "postReview Error: " + response.code() + " - " + errorBody);
                        error.postValue("Gửi đánh giá thất bại: " + response.message());
                    } catch (Exception e) {
                        error.postValue("Lỗi server.");
                    }
                    isSuccess.postValue(false);
                }
            }

            @Override
            public void onFailure(Call<Review> call, Throwable t) {
                Log.e(TAG, "postReview Failure: " + t.getMessage());
                error.postValue("Lỗi kết nối: " + t.getMessage());
                isSuccess.postValue(false);
            }
        });
    }
}