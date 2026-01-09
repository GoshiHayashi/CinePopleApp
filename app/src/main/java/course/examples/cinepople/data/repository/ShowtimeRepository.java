package course.examples.cinepople.data.repository;

import android.util.Log;
import androidx.lifecycle.MutableLiveData;
import java.util.List;

import course.examples.cinepople.data.remote.api.ApiService;
import course.examples.cinepople.data.remote.api.ApiClient;
import course.examples.cinepople.data.remote.request.BookingRequest;
import course.examples.cinepople.data.remote.response.ApiResponse;
import course.examples.cinepople.domain.Booking;
import course.examples.cinepople.domain.Showtime;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ShowtimeRepository {

    private static final String TAG = "ShowtimeRepository";
    private final ApiService apiService;

    public ShowtimeRepository() {
        apiService = ApiClient.getClient().create(ApiService.class);
    }


    public void fetchShowtimes(String movieId, String regionId, String date,
                               MutableLiveData<List<Showtime>> showtimesLiveData,
                               MutableLiveData<String> errorLiveData) {

        Log.d(TAG, "fetchShowtimes: Requesting for Movie=" + movieId + ", Date=" + date);

        // 🟢 SỬA: Đổi sang Call<ApiResponse<List<Showtime>>>
        apiService.getShowtimes(movieId, regionId, date).enqueue(new Callback<ApiResponse<List<Showtime>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<Showtime>>> call, Response<ApiResponse<List<Showtime>>> response) {
                Log.d(TAG, "fetchShowtimes HTTP Code: " + response.code());

                if (response.isSuccessful() && response.body() != null) {
                    // 🟢 Lấy đối tượng Wrapper ra
                    ApiResponse<List<Showtime>> apiResponse = response.body();

                    // 🟢 Bây giờ mới có thể gọi .isSuccess() và .getData()
                    if (apiResponse.isSuccess() && apiResponse.getData() != null) {
                        List<Showtime> result = apiResponse.getData();
                        Log.d(TAG, "fetchShowtimes Success: Nhận được " + result.size() + " suất.");
                        showtimesLiveData.postValue(result);
                    } else {
                        String msg = apiResponse.getMessage() != null ? apiResponse.getMessage() : "Lỗi dữ liệu server.";
                        Log.e(TAG, "fetchShowtimes Logic Error: " + msg);
                        errorLiveData.postValue(msg);
                    }
                } else {
                    String msg = "Lỗi tải suất chiếu: " + response.message() + " (" + response.code() + ")";
                    Log.e(TAG, "fetchShowtimes HTTP Error: " + msg);
                    errorLiveData.postValue(msg);
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<Showtime>>> call, Throwable t) {
                Log.e(TAG, "fetchShowtimes Failure: " + t.getMessage());
                errorLiveData.postValue("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    public void getShowtimeDetail(String id, MutableLiveData<Showtime> liveData, MutableLiveData<String> errorMsg) {

        Log.d(TAG, "getShowtimeDetail: Requesting ID " + id);

        apiService.getShowtimeById(id).enqueue(new Callback<ApiResponse<Showtime>>() {
            @Override
            public void onResponse(Call<ApiResponse<Showtime>> call, Response<ApiResponse<Showtime>> response) {

                // Log mã phản hồi để debug
                Log.d(TAG, "getShowtimeDetail HTTP Code: " + response.code());

                if (response.isSuccessful() && response.body() != null) {
                    // 🟢 Lấy đối tượng Wrapper ra
                    ApiResponse<Showtime> apiResponse = response.body();

                    // 🟢 Bây giờ mới có thể gọi .isSuccess() và .getData()
                    if (apiResponse.isSuccess() && apiResponse.getData() != null) {
                        // Lấy trực tiếp đối tượng Showtime
                        Showtime showtime = apiResponse.getData();
                        Log.d(TAG, "getShowtimeDetail Success: " + showtime.getId());
                        liveData.postValue(showtime);
                    } else {
                        String msg = apiResponse.getMessage() != null ? apiResponse.getMessage() : "Lỗi dữ liệu server.";
                        Log.e(TAG, "getShowtimeDetail Logic Error: " + msg);
                        errorMsg.postValue(msg);
                    }
                } else {
                    String msg = "Lỗi tải chi tiết: " + response.message() + " (Code: " + response.code() + ")";
                    Log.e(TAG, "getShowtimeDetail HTTP Error: " + msg);
                    errorMsg.postValue(msg);
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Showtime>> call, Throwable t) {
                Log.e(TAG, "getShowtimeDetail Failure: " + t.getMessage());
                errorMsg.postValue("Lỗi kết nối: " + t.getMessage());
            }
        });
    }
}