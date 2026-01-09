package course.examples.cinepople.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.ArrayList;
import java.util.HashSet; // 👈 Cần thêm
import java.util.List;
import java.util.Set;    // 👈 Cần thêm
import java.util.stream.Collectors;

import course.examples.cinepople.data.repository.MovieRepository;
import course.examples.cinepople.domain.Movie;

public class SearchViewModel extends ViewModel {

    private final MovieRepository repository;
    private final MutableLiveData<List<Movie>> _fullMovieList = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<List<Movie>> searchResults = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>();
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();

    // 🟢 THÊM: LiveData cho việc lọc theo thể loại
    private final MutableLiveData<List<String>> _uniqueGenres = new MutableLiveData<>();
    private String currentQuery = "";
    private String currentStatus = "all"; // Giả định là "all"

    public SearchViewModel() {
        this.repository = new MovieRepository();
    }

    public LiveData<List<Movie>> getSearchResults() { return searchResults; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<String> getErrorMessage() { return errorMessage; }
    // 🟢 THÊM: Getter cho danh sách thể loại
    public LiveData<List<String>> getUniqueGenres() { return _uniqueGenres; }


    // ----------------------------------------------------------------
    // 🟢 HÀM LOAD BAN ĐẦU: Lấy toàn bộ data (Cập nhật để trích xuất thể loại)
    // ----------------------------------------------------------------
    public void fetchAllMovies() {
        if (_fullMovieList.getValue() != null && !_fullMovieList.getValue().isEmpty() && (isLoading.getValue() == null || !isLoading.getValue())) {
            filterAndSearchData(currentQuery, currentStatus, "all");
            return;
        }

        isLoading.setValue(true);

        repository.getAllMovies(new MutableLiveData<List<Movie>>() {
            @Override
            public void postValue(List<Movie> movies) {
                _fullMovieList.postValue(movies);

                // 🟢 THÊM: Trích xuất danh sách thể loại duy nhất
                extractUniqueGenres(movies);

                // 🟢 CẬP NHẬT: Gọi hàm lọc thống nhất với 3 tham số
                filterAndSearchData("", "all", "all");

                isLoading.postValue(false);
            }
        }, errorMessage);
    }

    // 🟢 HÀM MỚI: Trích xuất danh sách thể loại
    private void extractUniqueGenres(List<Movie> movies) {
        if (movies == null) return;
        Set<String> genreSet = new HashSet<>();
        genreSet.add("Tất cả"); // Thêm tùy chọn "Tất cả"
        for (Movie movie : movies) {
            // ⚠️ GIẢ ĐỊNH: Model Movie có List<String> getGenres()
            if (movie.getGenres() != null) {
                for (String genre : movie.getGenres()) {
                    genreSet.add(genre);
                }
            }
        }
        _uniqueGenres.postValue(new ArrayList<>(genreSet));
    }


    // ----------------------------------------------------------------
    // 🟢 LỌC/TÌM KIẾM THỐNG NHẤT (Cập nhật để xử lý Thể loại)
    // ----------------------------------------------------------------
    public void filterAndSearchData(String query, String filterStatus, String genreFilter) {
        currentQuery = query;
        currentStatus = filterStatus;

        List<Movie> masterList = _fullMovieList.getValue();
        if (masterList == null) return;

        final String lowerCaseQuery = query.toLowerCase();
        final String lowerCaseStatus = filterStatus.toLowerCase();
        final String lowerCaseGenre = genreFilter.toLowerCase(); // 👈 Thể loại

        List<Movie> filteredAndSearchedList = masterList.stream()
                .filter(movie -> {
                    // 1. Logic LỌC theo Status
                    boolean matchesStatus;
                    String movieStatus = movie.getStatus() != null ? movie.getStatus().toLowerCase() : "";
                    matchesStatus = lowerCaseStatus.equals("all") || movieStatus.equals(lowerCaseStatus);

                    // 2. Logic LỌC theo Genre 🟢 THÊM LOGIC NÀY
                    boolean matchesGenre;
                    if (lowerCaseGenre.equals("all") || lowerCaseGenre.equals("tất cả")) {
                        matchesGenre = true;
                    } else {
                        // ⚠️ GIẢ ĐỊNH: Model Movie có List<String> getGenres()
                        List<String> movieGenres = movie.getGenres() != null ? movie.getGenres() : new ArrayList<>();
                        matchesGenre = movieGenres.stream()
                                .anyMatch(g -> g.toLowerCase().equals(lowerCaseGenre));
                    }

                    // 3. Logic TÌM KIẾM theo Query
                    boolean matchesSearch = lowerCaseQuery.isEmpty() ||
                            movie.getTitle().toLowerCase().contains(lowerCaseQuery);

                    // Trả về nếu thỏa mãn cả BA điều kiện
                    return matchesStatus && matchesGenre && matchesSearch;
                })
                .collect(Collectors.toList());

        searchResults.postValue(filteredAndSearchedList);
    }
}