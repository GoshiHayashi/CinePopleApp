package course.examples.cinepople.data.remote.api;

import java.util.List;
import java.util.Map;

import course.examples.cinepople.data.remote.request.BookingRequest;
import course.examples.cinepople.data.remote.request.ChatRequest;
import course.examples.cinepople.data.remote.request.PaymentRequest;
import course.examples.cinepople.data.remote.request.LoginRequest;
import course.examples.cinepople.data.remote.request.ReviewRequest;
import course.examples.cinepople.data.remote.request.UserUpdateRequest;
import course.examples.cinepople.data.remote.request.VoucherApplyRequest;
import course.examples.cinepople.data.remote.response.ApiResponse;
import course.examples.cinepople.data.remote.response.ChatResponse;
import course.examples.cinepople.data.remote.response.LoginResponse;
import course.examples.cinepople.data.remote.response.PaymentResponse;
import course.examples.cinepople.data.remote.response.VoucherResponseData;
import course.examples.cinepople.domain.Booking;
import course.examples.cinepople.domain.Movie;
import course.examples.cinepople.domain.Review;
import course.examples.cinepople.domain.Showtime;
import course.examples.cinepople.domain.Region;
import course.examples.cinepople.domain.User;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {

    // --- AUTH ---
    @POST("/api/auth/login")
    Call<ApiResponse<LoginResponse>> loginUser(@Body LoginRequest request);

    // --- USER ---
    @GET("api/users/{id}")
    Call<ApiResponse<User>> getUserProfile(@Path("id") String userId);
    @PUT("api/users/{id}")
    Call<Object> updateUserProfile(@Path("id") String userId, @Body UserUpdateRequest request);

    // --- MOVIES ---
    @GET("api/movies")
    Call<List<Movie>> getAllMovies();
    @GET("api/movies/{id}")
    Call<Movie> getMovieById(@Path("id") String id);

    // --- REGIONS ---
    @GET("api/regions")
    Call<ApiResponse<List<Region>>> getAllRegions();

    @GET("api/showtimes")
    Call<ApiResponse<List<Showtime>>> getShowtimes(
            @Query("movieId") String movieId,
            @Query("regionId") String regionId,
            @Query("date") String date
    );
    @GET("api/showtimes/{id}")
    Call<ApiResponse<Showtime>> getShowtimeById(@Path("id") String id);


    // --- BOOKING ---
    @POST("api/booking")
    Call<ApiResponse<Booking>> createBooking(@Body BookingRequest request);
    @POST("/api/payment")
    Call<ApiResponse<PaymentResponse>> createPayment(@Body PaymentRequest request);

    @GET("api/booking")
    Call<ApiResponse<List<Booking>>> getBookingHistory();
    // 🟢 SỬA: Đổi từ Call<List<Review>> thành Call<ApiResponse<List<Review>>>
    @GET("api/reviews/{movieId}")
    Call<ApiResponse<List<Review>>> getMovieReviews(@Path("movieId") String movieId);

    @POST("api/reviews")
    Call<Review> postReview(@Body ReviewRequest request);

    @POST("api/chatbot") // Matches your backend router path
    Call<ChatResponse> sendMessageToBot(@Body ChatRequest request);

    @POST("/api/vouchers/apply")
    Call<ApiResponse<VoucherResponseData>> applyVoucher(@Body VoucherApplyRequest request);

}