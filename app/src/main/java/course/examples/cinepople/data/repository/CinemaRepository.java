package course.examples.cinepople.data.repository;

import android.util.Log; // 🟢 Import Log
import androidx.lifecycle.MutableLiveData;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.CollectionReference;

import java.util.ArrayList;
import java.util.List;

import course.examples.cinepople.domain.Cinema;

public class CinemaRepository {

    private static final String TAG = "CinemaRepository"; // 🟢 TAG để lọc log
    private final FirebaseFirestore db;
    private final CollectionReference cinemaCollection;
    private static final String CINEMA_COLLECTION = "cinemas";

    public CinemaRepository() {
        this.db = FirebaseFirestore.getInstance();
        this.cinemaCollection = db.collection(CINEMA_COLLECTION);
        Log.d(TAG, "Constructor: CinemaRepository initialized with collection: " + CINEMA_COLLECTION);
    }

    /**
     * Lấy danh sách tất cả các rạp chiếu phim từ Firestore.
     */
    public void fetchAllCinemas(MutableLiveData<List<Cinema>> cinemas, MutableLiveData<String> errorMessage) {

        Log.d(TAG, "fetchAllCinemas: Bắt đầu gọi Firestore...");

        cinemaCollection
                .orderBy("name")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        List<Cinema> cinemaList = new ArrayList<>();

                        // Kiểm tra null safety cho result
                        if (task.getResult() != null) {
                            for (QueryDocumentSnapshot document : task.getResult()) {
                                try {
                                    // Map Document sang Object
                                    Cinema cinema = document.toObject(Cinema.class);

                                    // Log kiểm tra từng rạp (nếu cần thiết)
                                    // Log.v(TAG, "Mapped Cinema: " + cinema.getName() + " (ID: " + document.getId() + ")");

                                    cinemaList.add(cinema);
                                } catch (Exception e) {
                                    // Dùng Log.e thay vì System.err để hiện đỏ trong Logcat Android
                                    Log.e(TAG, "Lỗi mapping Cinema ID " + document.getId() + ": " + e.getMessage());
                                }
                            }
                        }

                        Log.d(TAG, "fetchAllCinemas: THÀNH CÔNG! Tìm thấy " + cinemaList.size() + " rạp.");
                        cinemas.postValue(cinemaList);

                    } else {
                        // Xử lý lỗi
                        Exception e = task.getException();
                        String error = e != null ? e.getMessage() : "Lỗi không xác định.";

                        Log.e(TAG, "fetchAllCinemas: THẤT BẠI! Lỗi: " + error, e);
                        errorMessage.postValue("Lỗi tải rạp: " + error);
                    }
                });
    }

    /**
     * Lấy danh sách các rạp dựa trên danh sách ID.
     */
    public void fetchCinemasByIds(List<String> cinemaIds, MutableLiveData<List<Cinema>> cinemas, MutableLiveData<String> errorMessage) {

        // Log input đầu vào
        String idsLog = (cinemaIds != null) ? cinemaIds.toString() : "null";
        Log.d(TAG, "fetchCinemasByIds: Requesting IDs -> " + idsLog);

        if (cinemaIds == null || cinemaIds.isEmpty()) {
            Log.w(TAG, "fetchCinemasByIds: Danh sách ID rỗng, trả về list rỗng ngay lập tức.");
            cinemas.postValue(new ArrayList<>());
            return;
        }

        // Firestore giới hạn 30 cho truy vấn 'in'
        List<String> limitedIds = cinemaIds.subList(0, Math.min(cinemaIds.size(), 30));

        cinemaCollection
                .whereIn(com.google.firebase.firestore.FieldPath.documentId(), limitedIds)
                .orderBy("name")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        List<Cinema> cinemaList = new ArrayList<>();
                        if (task.getResult() != null) {
                            for (QueryDocumentSnapshot document : task.getResult()) {
                                try {
                                    Cinema cinema = document.toObject(Cinema.class);
                                    cinemaList.add(cinema);
                                } catch (Exception e) {
                                    Log.e(TAG, "Lỗi mapping CinemaById ID " + document.getId() + ": " + e.getMessage());
                                }
                            }
                        }

                        Log.d(TAG, "fetchCinemasByIds: THÀNH CÔNG! Tìm thấy " + cinemaList.size() + " rạp khớp với ID.");
                        cinemas.postValue(cinemaList);
                    } else {
                        Exception e = task.getException();
                        String error = e != null ? e.getMessage() : "Lỗi tải rạp theo ID.";

                        Log.e(TAG, "fetchCinemasByIds: THẤT BẠI! Lỗi: " + error, e);
                        errorMessage.postValue("Lỗi tải rạp: " + error);
                    }
                });
    }
}