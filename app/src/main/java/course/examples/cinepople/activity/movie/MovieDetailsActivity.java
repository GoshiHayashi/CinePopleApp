package course.examples.cinepople.activity.movie;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bumptech.glide.Glide;

import java.util.Locale;

import course.examples.cinepople.R;
import course.examples.cinepople.activity.auth.LoginActivity;
import course.examples.cinepople.activity.booking.SelectSessionActivity;
import course.examples.cinepople.adapter.ReviewAdapter;
import course.examples.cinepople.databinding.ActivityMovieDetailsBinding;
import course.examples.cinepople.domain.Movie;
import course.examples.cinepople.utility.SessionManager;
import course.examples.cinepople.viewmodel.MovieDetailsViewModel;

public class MovieDetailsActivity extends AppCompatActivity {

    private static final String TAG = "MovieDetailsActivity";
    public static final String MOVIE_ID_KEY = "movie_id";
    public static final String MOVIE_TITLE_KEY = "movie_title";

    private ActivityMovieDetailsBinding binding;
    private MovieDetailsViewModel viewModel;
    private ReviewAdapter reviewAdapter;

    private String movieId;
    private String trailerUrl = "";
    private String currentMovieTitle = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMovieDetailsBinding.inflate(getLayoutInflater());

        setContentView(binding.getRoot());
        movieId = getIntent().getStringExtra(MOVIE_ID_KEY);
        Log.d(TAG, "onCreate: Received MovieID: " + movieId);
        if (movieId == null || movieId.isEmpty()) {
            Toast.makeText(this, "Error: Movie not found", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        setupToolbar();

        viewModel = new ViewModelProvider(this).get(MovieDetailsViewModel.class);

        setupReviewSection();
        setupSendReviewLogic();
        observeViewModel();

        viewModel.fetchMovieDetail(movieId);
        viewModel.loadReviews(movieId);

        binding.imagePlayButton.setOnClickListener(v -> onPlayTrailerClicked());
        binding.buttonSelectSession.setOnClickListener(v -> onSelectSessionClicked());
    }

    private void setupReviewSection() {
        reviewAdapter = new ReviewAdapter();
        binding.recyclerReviews.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerReviews.setAdapter(reviewAdapter);
        binding.recyclerReviews.setNestedScrollingEnabled(false);

        viewModel.getReviewsList().observe(this, reviews -> {
            if (reviews != null && !reviews.isEmpty()) {
                reviewAdapter.setReviewList(reviews);
                binding.recyclerReviews.setVisibility(View.VISIBLE);
                binding.tvEmptyReviews.setVisibility(View.GONE);
                Log.d(TAG, "Reviews loaded successfully. Count: " + reviews.size());
            } else {
                binding.recyclerReviews.setVisibility(View.GONE);
                binding.tvEmptyReviews.setVisibility(View.VISIBLE);
                Log.d(TAG, "No reviews found or list is empty.");
            }
        });
    }

    private void setupSendReviewLogic() {
        binding.btnSendComment.setOnClickListener(v -> {
            if (!SessionManager.isLoggedIn(this)) {
                Log.w(TAG, "User tried to submit review while logged out.");
                showLoginRequiredDialog();
                return;
            }

            int rating = Math.round(binding.ratingBarInput.getRating());
            String comment = binding.etYourComment.getText().toString().trim();

            // 1. Validation
            if (rating == 0) {
                Toast.makeText(this, "Vui lòng chọn số sao!", Toast.LENGTH_SHORT).show();
                return;
            }
            if (comment.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập bình luận!", Toast.LENGTH_SHORT).show();
                return;
            }

            // 2. Log Payload trước khi gửi
            Log.i(TAG, "Review Payload prepared: MovieID=" + movieId +
                    ", Rating=" + rating + ", Comment='" + comment + "'");

            // 3. Gửi lên ViewModel
            viewModel.sendReview(movieId, rating, comment);
        });
    }

    private void populateUi(Movie movie) {
        currentMovieTitle = movie.getTitle();

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(currentMovieTitle);
        }
        Glide.with(this).load(movie.getPosterUrl()).into(binding.imagePoster);
        Glide.with(this).load(movie.getBannerImageUrl()).into(binding.imageBanner);
        binding.textToolbarTitle.setText(currentMovieTitle);
        binding.textMovieTitle.setText(movie.getTitle());

        if (movie.getGenres() != null && !movie.getGenres().isEmpty()) {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                binding.textGenre.setText(String.join(", ", movie.getGenres()));
            } else {
                binding.textGenre.setText(movie.getGenres().toString());
            }
        }

        binding.textAgeRating.setText(movie.getAgeRating());
        binding.textAgeRatingDesc.setText(getString(R.string.age_rating_desc) + " " + movie.getAgeRating());

        if (movie.getImdbRating() != null) {
            binding.textImdbRating.setText(String.format(Locale.US, "%.1f", movie.getImdbRating()));
        }

        binding.textReleaseDateValue.setText(movie.getReleaseDate());
        binding.textDurationValue.setText(movie.getDuration());
        binding.textLanguageValue.setText(movie.getLanguage());
        binding.textDescriptionBody.setText(movie.getDescription());

        trailerUrl = movie.getTrailerUrl();
        binding.imagePlayButton.setVisibility(trailerUrl != null && !trailerUrl.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void observeViewModel() {
        // Dữ liệu chi tiết phim
        viewModel.getMovieDetails().observe(this, movie -> {
            if (movie != null) {
                populateUi(movie);
            }
        });

        // Trạng thái Loading
        viewModel.getIsLoading().observe(this, isLoading -> {
            // Xử lý loading chung nếu cần
        });

        // Thông báo lỗi chung
        viewModel.getErrorMessage().observe(this, error -> {
            if (error != null) {
                Log.e(TAG, "API Error: " + error); // 🟢 Log lỗi API
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show();
            }
        });

        // 🟢 5. QUAN SÁT KẾT QUẢ GỬI REVIEW
        viewModel.getPostReviewSuccess().observe(this, isSuccess -> {
            if (isSuccess) {
                Log.i(TAG, "Post Review SUCCESS! Clearing UI and reloading list."); // 🟢 Log thành công
                Toast.makeText(this, "Đánh giá thành công!", Toast.LENGTH_SHORT).show();

                // Reset giao diện nhập liệu
                binding.etYourComment.setText("");
                binding.ratingBarInput.setRating(0);

                // Ẩn bàn phím
                hideKeyboard();

                // Tải lại danh sách review để hiện comment vừa đăng
                viewModel.loadReviews(movieId);
            }
        });
    }

    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }
        binding.toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }

    // 🟢 6. Hàm tiện ích ẩn bàn phím
    private void hideKeyboard() {
        View view = this.getCurrentFocus();
        if (view != null) {
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }

    private void onPlayTrailerClicked() {
        if (trailerUrl != null && !trailerUrl.isEmpty()) {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(trailerUrl));
            try {
                startActivity(intent);
            } catch (Exception e) {
                Toast.makeText(this, "Could not open trailer", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void onSelectSessionClicked() {
        Log.d(TAG, "onSelectSessionClicked: Checking login status."); // 🟢 Log check status
        if (SessionManager.isLoggedIn(this)) {
            Log.d(TAG, "onSelectSessionClicked: User is logged in. Navigating.");
            Intent intent = new Intent(MovieDetailsActivity.this, SelectSessionActivity.class);
            intent.putExtra(MOVIE_ID_KEY, movieId);
            intent.putExtra(MOVIE_TITLE_KEY, currentMovieTitle);
            startActivity(intent);
        } else {
            Log.w(TAG, "onSelectSessionClicked: User is logged out. Showing dialog."); // 🟢 Log warning
            showLoginRequiredDialog();
        }
    }

    private void showLoginRequiredDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.AlertDialogTheme);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_login_required, null);
        builder.setView(dialogView);
        final AlertDialog dialog = builder.create();

        dialogView.findViewById(R.id.btn_dialog_login).setOnClickListener(v -> {
            dialog.dismiss();
            Intent intent = new Intent(MovieDetailsActivity.this, LoginActivity.class);
            startActivity(intent);
        });

        dialogView.findViewById(R.id.btn_dialog_cancel).setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    @Override
    protected void onStart() { super.onStart(); Log.d(TAG, "onStart: Activity is now visible"); }
    @Override
    protected void onResume() { super.onResume(); Log.d(TAG, "onResume: Activity is in foreground and interactive"); }
    @Override
    protected void onPause() { super.onPause(); Log.d(TAG, "onPause: Activity is partially obscured or losing focus"); }
    @Override
    protected void onStop() { super.onStop(); Log.d(TAG, "onStop: Activity is no longer visible (in background)"); }
    @Override
    protected void onDestroy() { super.onDestroy(); Log.d(TAG, "onDestroy: Activity is about to be destroyed"); }
}