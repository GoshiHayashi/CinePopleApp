package course.examples.cinepople.fragment.search;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import java.util.ArrayList;
import java.util.List;

import course.examples.cinepople.R;
import course.examples.cinepople.activity.movie.MovieDetailsActivity;
import course.examples.cinepople.adapter.MovieSearchAdapter;
import course.examples.cinepople.domain.Movie;
import course.examples.cinepople.databinding.FragmentMainSearchBinding;
import course.examples.cinepople.viewmodel.SearchViewModel;

public class SearchFragment extends Fragment implements MovieSearchAdapter.OnMovieClickListener {

    private static final String TAG = "SearchFragment";
    private FragmentMainSearchBinding binding;

    private SearchViewModel viewModel;

    private MovieSearchAdapter searchAdapter;
    private List<Movie> searchResultList = new ArrayList<>();

    private String currentFilterStatus = "all";
    private String currentGenreFilter = "all"; // Trạng thái Genre hiện tại

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        Log.d(TAG, "onCreateView: Inflating layout.");
        binding = FragmentMainSearchBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Log.d(TAG, "onViewCreated: View is created.");

        viewModel = new ViewModelProvider(this).get(SearchViewModel.class);

        setupRecyclerView();
        setupSearchListener();
        setupChipListeners();
        setupGenreFilterListener(); // Lắng nghe nút mở Dialog
        setupGenreTagClearer();     // Lắng nghe nút Xóa Tag

        observeViewModel();

        // Load dữ liệu ban đầu
        Log.d(TAG, "onViewCreated: Initial fetch of all movies triggered.");
        viewModel.fetchAllMovies();
    }

    private void observeViewModel() {
        Log.d(TAG, "observeViewModel: Setting up LiveData observers.");

        viewModel.getSearchResults().observe(getViewLifecycleOwner(), movies -> {
            if (movies != null) {
                Log.d(TAG, "SearchResults Livedata changed. Received " + movies.size() + " movies.");
                searchResultList.clear();
                searchResultList.addAll(movies);
                searchAdapter.notifyDataSetChanged();
                binding.textNoResults.setVisibility(movies.isEmpty() ? View.VISIBLE : View.GONE);
            }
        });

        viewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            if (binding == null) return;
            Log.d(TAG, "IsLoading LiveData changed to: " + isLoading);
            binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        });

        viewModel.getErrorMessage().observe(getViewLifecycleOwner(), error -> {
            if (error != null) {
                Log.e(TAG, "ErrorMessage LiveData received: " + error);
                Toast.makeText(getContext(), error, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void setupRecyclerView() {
        Log.d(TAG, "setupRecyclerView: Initializing RecyclerView and its adapter.");
        searchAdapter = new MovieSearchAdapter(getContext(), searchResultList, this);
        binding.recyclerSearchResults.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recyclerSearchResults.setAdapter(searchAdapter);
    }

    private void setupSearchListener() {
        Log.d(TAG, "setupSearchListener: Setting up search input listener.");
        binding.searchEditText.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                String query = v.getText().toString().trim();
                Log.d(TAG, "Search action triggered with query: '" + query + "'");
                performSearch(query);
                return true;
            }
            return false;
        });
    }

    private void setupChipListeners() {
        Log.d(TAG, "setupChipListeners: Setting up filter chip listeners.");
        binding.chipGroupFilters.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;

            int checkedId = checkedIds.get(0);

            if (checkedId == R.id.chip_all) {
                currentFilterStatus = "all";
            } else if (checkedId == R.id.chip_now_playing) {
                currentFilterStatus = "now_showing";
            } else if (checkedId == R.id.chip_coming_soon) {
                currentFilterStatus = "coming_soon";
            }
            Log.d(TAG, "Filter Status changed to: " + currentFilterStatus);

            binding.searchEditText.setText("");
            loadMoviesByFilter();
        });
    }

    // ----------------------------------------------------------------
    // 🟢 HÀM MỚI: Thiết lập Listener cho nút Thể loại (Genre)
    // ----------------------------------------------------------------
    private void setupGenreFilterListener() {
        // Nút mở dialog filter nằm ở cuối thanh search bar
        binding.btnFilter.setOnClickListener(v -> {
            Log.d(TAG, "Genre filter button clicked.");

            // Lấy danh sách thể loại duy nhất từ ViewModel
            List<String> genres = viewModel.getUniqueGenres().getValue();

            if (genres != null && !genres.isEmpty()) {
                showGenreSelectionDialog(genres);
            } else {
                Toast.makeText(getContext(), "Đang tải hoặc không có thể loại.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // 🟢 HÀM MỚI: Xử lý nút Xóa Tag (Reset Genre Filter)
    private void setupGenreTagClearer() {
        // Ánh xạ nút Xóa Tag (btn_clear_genre_tag) và gán listener
        binding.btnClearGenreTag.setOnClickListener(v -> {
            Log.i(TAG, "Clear Genre Tag clicked. Resetting filter to 'all'.");
            currentGenreFilter = "all";
            updateGenreTagUI(); // Ẩn tag, hiện lại ô search, và load lại data
        });
    }

    // ----------------------------------------------------------------
    // 🟢 HÀM MỚI: Quản lý ẩn/hiện Tag và kích hoạt lọc
    // ----------------------------------------------------------------
    private void updateGenreTagUI() {
        boolean isGenreFiltered = !currentGenreFilter.equals("all");

        if (isGenreFiltered) {
            // Hiện Tag, ẩn ô tìm kiếm
            binding.layoutGenreTag.setVisibility(View.VISIBLE);
            binding.searchEditText.setVisibility(View.GONE);
            // Gán tên thể loại
            binding.tvSelectedGenre.setText(currentGenreFilter.toUpperCase());
        } else {
            // Ẩn Tag, hiện ô tìm kiếm
            binding.layoutGenreTag.setVisibility(View.GONE);
            binding.searchEditText.setVisibility(View.VISIBLE);
            binding.searchEditText.setText(""); // Đảm bảo ô search trống
        }

        // Kích hoạt lại việc lọc với các tham số hiện tại
        loadMoviesByFilter();
    }


    // 🟢 HÀM MỚI: Hiển thị Dialog chọn Thể loại (Triển khai)
    private void showGenreSelectionDialog(List<String> genres) {
        String[] genreArray = genres.toArray(new String[0]);

        new AlertDialog.Builder(getContext())
                .setTitle("Chọn Thể Loại Phim")
                .setItems(genreArray, (dialog, which) -> {
                    String selectedGenre = genreArray[which];
                    Log.i(TAG, "Selected genre: " + selectedGenre);

                    // 1. Cập nhật trạng thái Genre
                    currentGenreFilter = selectedGenre.equals("Tất cả") ? "all" : selectedGenre.toLowerCase();

                    // 2. Kích hoạt lại việc lọc và cập nhật UI (ẩn/hiện tag)
                    updateGenreTagUI();

                    dialog.dismiss();
                })
                .show();
    }


    // 🟢 HÀM LỌC (Sử dụng 3 tham số)
    private void loadMoviesByFilter() {
        String currentQuery = binding.searchEditText.getText().toString().trim();
        Log.i(TAG, "loadMoviesByFilter: Triggering in-memory filter: status=" + currentFilterStatus + ", genre=" + currentGenreFilter);

        viewModel.filterAndSearchData(currentQuery, currentFilterStatus, currentGenreFilter);
    }

    // 🟢 HÀM TÌM KIẾM (Sử dụng 3 tham số)
    private void performSearch(String searchText) {
        Log.i(TAG, "performSearch: Searching '" + searchText + "' within filter: " + currentFilterStatus + ", genre=" + currentGenreFilter);

        viewModel.filterAndSearchData(searchText, currentFilterStatus, currentGenreFilter);
    }

    @Override
    public void onMovieClick(Movie movie) {
        Log.i(TAG, "onMovieClick: Clicked on movie '" + movie.getTitle() + "' (ID: " + movie.getId() + ")");
        Intent intent = new Intent(getActivity(), MovieDetailsActivity.class);
        intent.putExtra(MovieDetailsActivity.MOVIE_ID_KEY, movie.getId());
        startActivity(intent);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        Log.d(TAG, "onDestroyView: View is being destroyed, cleaning up binding.");
        binding = null;
    }
}