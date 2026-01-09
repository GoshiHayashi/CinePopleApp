package course.examples.cinepople.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import android.util.Log; // 💡 Đảm bảo đã import Log
import java.util.List;

import course.examples.cinepople.domain.Showtime;
import course.examples.cinepople.data.repository.ShowtimeRepository;

public class ShowtimeViewModel extends ViewModel {
    private static final String TAG = "ShowtimeViewModel";

    private final ShowtimeRepository repository;

    private final MutableLiveData<List<Showtime>> showtimes = new MutableLiveData<>();
    private final MutableLiveData<Showtime> showtimeDetail = new MutableLiveData<>();
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();

    public ShowtimeViewModel(ShowtimeRepository repository) {
        this.repository = repository;
    }

    public ShowtimeViewModel() {
        this.repository = new ShowtimeRepository();
    }

    // --- GETTERS ---

    public LiveData<List<Showtime>> getShowtimes() {
        return showtimes;
    }

    public LiveData<Showtime> getShowtimeDetail() {
        return showtimeDetail;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    // --- FETCH METHODS ---

    public void fetchShowtimes(String movieId, String regionId, String date) {
        Log.d(TAG, "fetchShowtimes: Request initiated for Movie=" + movieId + ", Date=" + date);
        repository.fetchShowtimes(movieId, regionId, date, showtimes, errorMessage);
    }

    public void fetchShowtimeDetail(String showtimeId) {
        // 🟢 LOG: Bắt đầu yêu cầu
        Log.d(TAG, "fetchShowtimeDetail: Requesting detail for ID=" + showtimeId);

        // Cập nhật LiveData ngay trước khi gọi Repository để theo dõi trạng thái
        showtimeDetail.postValue(null);
        errorMessage.postValue(null);

        repository.getShowtimeDetail(showtimeId, showtimeDetail, errorMessage);

        // 💡 Lưu ý: Kết quả thành công/thất bại sẽ được log bên trong Repository
        // vì đó là nơi Callback được xử lý.

        // 🟢 LOG: Theo dõi sự thay đổi của LiveData (tùy chọn)
        showtimeDetail.observeForever(showtime -> {
            if (showtime != null) {
                Log.d(TAG, "fetchShowtimeDetail: LiveData updated with ID=" + showtime.getId());
            }
        });
        errorMessage.observeForever(error -> {
            if (error != null) {
                Log.e(TAG, "fetchShowtimeDetail: Error updated: " + error);
            }
        });
    }
}