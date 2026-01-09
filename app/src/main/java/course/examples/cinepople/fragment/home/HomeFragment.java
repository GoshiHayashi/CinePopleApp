package course.examples.cinepople.fragment.home;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.viewpager2.widget.ViewPager2;
import androidx.recyclerview.widget.LinearLayoutManager;

import java.util.ArrayList;
import java.util.List;

import course.examples.cinepople.activity.movie.MovieDetailsActivity;
import course.examples.cinepople.adapter.TopMoviesAdapter;
import course.examples.cinepople.adapter.MoviePosterAdapter;
import course.examples.cinepople.domain.Movie;
import course.examples.cinepople.databinding.FragmentMainHomeBinding;
import course.examples.cinepople.viewmodel.HomeViewModel;

public class HomeFragment extends Fragment
        implements TopMoviesAdapter.OnMovieClickListener,
        MoviePosterAdapter.OnMovieClickListener {

    private static final String TAG = "HomeFragment";
    private FragmentMainHomeBinding binding;
    private HomeViewModel viewModel;

    private TopMoviesAdapter sliderAdapter;
    private List<Movie> topMovieList;
    private MoviePosterAdapter nowPlayingAdapter;
    private List<Movie> nowPlayingList;
    private MoviePosterAdapter comingSoonAdapter;
    private List<Movie> comingSoonList;

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        Log.d(TAG, "onAttach: Fragment is attached to the activity.");
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate: Fragment is being created.");
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        Log.d(TAG, "onCreateView: Inflating fragment layout.");
        binding = FragmentMainHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Log.d(TAG, "onViewCreated: View is created, initializing ViewModel and views.");
        viewModel = new ViewModelProvider(this).get(HomeViewModel.class);

        setupViews();
        observeViewModel();

        Log.d(TAG, "onViewCreated: Fetching all home data from ViewModel.");
        viewModel.fetchAllHomeData();
    }

    @Override
    public void onStart() {
        super.onStart();
        Log.d(TAG, "onStart: Fragment is visible to the user.");
    }

    @Override
    public void onResume() {
        super.onResume();
        Log.d(TAG, "onResume: Fragment is in the foreground and can be interacted with.");
    }

    private void setupViews() {
        Log.d(TAG, "setupViews: Setting up adapters and layout managers.");
        Context context = requireContext();

        // Top Movies Slider
        topMovieList = new ArrayList<>();
        sliderAdapter = new TopMoviesAdapter(context, topMovieList, this);
        binding.viewpagerTopMovies.setAdapter(sliderAdapter);
        setupPageChangeListener();
        setupSliderTransformer();

        // Now Playing Recycler
        nowPlayingList = new ArrayList<>();
        nowPlayingAdapter = new MoviePosterAdapter(context, nowPlayingList, this);
        binding.recyclerNowPlaying.setAdapter(nowPlayingAdapter);
        binding.recyclerNowPlaying.setLayoutManager(
                new LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
        );

        // Coming Soon Recycler
        comingSoonList = new ArrayList<>();
        comingSoonAdapter = new MoviePosterAdapter(context, comingSoonList, this);
        binding.recyclerComingSoon.setAdapter(comingSoonAdapter);
        binding.recyclerComingSoon.setLayoutManager(
                new LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
        );
    }

    private void observeViewModel() {
        Log.d(TAG, "observeViewModel: Setting up observers for LiveData.");
        viewModel.getTopMovies().observe(getViewLifecycleOwner(), movies -> {
            if (movies != null) {
                Log.d(TAG, "TopMovies updated: " + movies.size() + " items.");
                topMovieList.clear();
                topMovieList.addAll(movies);
                sliderAdapter.notifyDataSetChanged();
                if (!topMovieList.isEmpty()) updateTopMovieInfo(0);
            }
        });

        viewModel.getNowPlayingMovies().observe(getViewLifecycleOwner(), movies -> {
            if (movies != null) {
                Log.d(TAG, "NowPlayingMovies updated: " + movies.size() + " items.");
                nowPlayingList.clear();
                nowPlayingList.addAll(movies);
                nowPlayingAdapter.notifyDataSetChanged();
            }
        });

        viewModel.getComingSoonMovies().observe(getViewLifecycleOwner(), movies -> {
            if (movies != null) {
                Log.d(TAG, "ComingSoonMovies updated: " + movies.size() + " items.");
                comingSoonList.clear();
                comingSoonList.addAll(movies);
                comingSoonAdapter.notifyDataSetChanged();
            }
        });

        viewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            if (binding == null) return;
            Log.d(TAG, "IsLoading state changed: " + isLoading);
            binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        });

        viewModel.getErrorMessage().observe(getViewLifecycleOwner(), error -> {
            if (error != null) {
                Log.e(TAG, "Error received: " + error);
                Toast.makeText(getContext(), error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onMovieClick(Movie movie) {
        Log.i(TAG, "onMovieClick: Clicked on movie '" + movie.getTitle() + "' (ID: " + movie.getId() + ")");
        Intent intent = new Intent(getActivity(), MovieDetailsActivity.class);
        intent.putExtra(MovieDetailsActivity.MOVIE_ID_KEY, movie.getId());
        startActivity(intent);
    }

    private void setupPageChangeListener() {
        binding.viewpagerTopMovies.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                Log.d(TAG, "ViewPager page selected: " + position);
                updateTopMovieInfo(position);
            }
        });
    }

    private void updateTopMovieInfo(int position) {
        if (topMovieList == null || topMovieList.isEmpty() || position >= topMovieList.size()) {
            Log.w(TAG, "updateTopMovieInfo: Cannot update info, list is empty or position is out of bounds.");
            return;
        }
        Movie selectedMovie = topMovieList.get(position);
        binding.tvMovieTitle.setText(selectedMovie.getTitle());
        binding.tvMovieDuration.setText(selectedMovie.getDuration()+ " minutes");
    }

    private void setupSliderTransformer() {
        binding.viewpagerTopMovies.setOffscreenPageLimit(3);
        binding.viewpagerTopMovies.setPageTransformer((page, position) -> {
            float r = 1 - Math.abs(position);
            float scale = 0.85f + r * 0.15f;
            page.setScaleY(scale);
            page.setScaleX(scale);
        });
    }

    @Override
    public void onPause() {
        super.onPause();
        Log.d(TAG, "onPause: Fragment is no longer in the foreground.");
    }

    @Override
    public void onStop() {
        super.onStop();
        Log.d(TAG, "onStop: Fragment is no longer visible.");
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        Log.d(TAG, "onDestroyView: View is being destroyed, cleaning up binding.");
        binding = null;
    }

    @Override
    public void onDetach() {
        super.onDetach();
        Log.d(TAG, "onDetach: Fragment is being detached from the activity.");
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy: Fragment is being destroyed.");
    }
}
