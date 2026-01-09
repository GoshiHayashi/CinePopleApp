package course.examples.cinepople.activity.main;

import android.os.Bundle;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.splashscreen.SplashScreen;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import course.examples.cinepople.R;
import course.examples.cinepople.fragment.chat.ChatFragment;
import course.examples.cinepople.fragment.home.HomeFragment;
import course.examples.cinepople.fragment.profile.ProfileFragment;
import course.examples.cinepople.fragment.search.SearchFragment;
import course.examples.cinepople.fragment.tickets.TicketsFragment;

public class MainActivity extends AppCompatActivity
        implements ProfileFragment.ProfileNavigationListener {

    private static final String TAG = "MainActivity";
    private Fragment fragmentHome;
    private Fragment fragmentSearch;
    private Fragment fragmentTickets;
    private Fragment fragmentProfile;
    private Fragment activeFragment;
    final FragmentManager fm = getSupportFragmentManager();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SplashScreen.installSplashScreen(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        Log.d(TAG, "onCreate: Activity was created.");

        BottomNavigationView bottomNavigation = findViewById(R.id.bottom_navigation_bar);

        if (savedInstanceState == null) {
            setupInitialFragments();
        } else {
            restoreFragments(savedInstanceState);
        }

        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                switchFragment(fragmentHome);
                return true;
            } else if (itemId == R.id.nav_search) {
                switchFragment(fragmentSearch);
                return true;
            } else if (itemId == R.id.nav_tickets) {
                switchFragment(fragmentTickets);
                return true;
            } else if (itemId == R.id.nav_profile) {
                switchFragment(fragmentProfile);
                return true;
            }
            return false;
        });

        com.google.android.material.floatingactionbutton.FloatingActionButton fabChat = findViewById(R.id.fab_chat_bubble);
        fabChat.setOnClickListener(v -> {
            openChatFragment();
        });
    }

    private void setupInitialFragments() {
        fragmentHome = new HomeFragment();
        fragmentSearch = new SearchFragment();
        fragmentTickets = new TicketsFragment();
        fragmentProfile = new ProfileFragment();

        fm.beginTransaction()
                .add(R.id.fragment_container, fragmentProfile, "TAG_PROFILE").hide(fragmentProfile)
                .add(R.id.fragment_container, fragmentTickets, "TAG_TICKETS").hide(fragmentTickets)
                .add(R.id.fragment_container, fragmentSearch, "TAG_SEARCH").hide(fragmentSearch)
                .add(R.id.fragment_container, fragmentHome, "TAG_HOME")
                .commit();

        activeFragment = fragmentHome;
    }

    private void openChatFragment() {
        ChatFragment chatDialog = new ChatFragment();
        chatDialog.show(getSupportFragmentManager(), "ChatFragmentDialog");
    }

    private void restoreFragments(Bundle savedInstanceState) {
        fragmentHome = fm.findFragmentByTag("TAG_HOME");
        fragmentSearch = fm.findFragmentByTag("TAG_SEARCH");
        fragmentTickets = fm.findFragmentByTag("TAG_TICKETS");
        fragmentProfile = fm.findFragmentByTag("TAG_PROFILE");

        if (fragmentHome == null) fragmentHome = new HomeFragment();
        if (fragmentSearch == null) fragmentSearch = new SearchFragment();
        if (fragmentTickets == null) fragmentTickets = new TicketsFragment();
        if (fragmentProfile == null) fragmentProfile = new ProfileFragment();

        if (fragmentHome.isVisible()) activeFragment = fragmentHome;
        else if (fragmentSearch.isVisible()) activeFragment = fragmentSearch;
        else if (fragmentTickets.isVisible()) activeFragment = fragmentTickets;
        else if (fragmentProfile.isVisible()) activeFragment = fragmentProfile;
        else activeFragment = fragmentHome;
    }

    private void switchFragment(Fragment targetFragment) {
        if (targetFragment == activeFragment) return;

        fm.beginTransaction()
                .hide(activeFragment)
                .show(targetFragment)
                .commit();
        activeFragment = targetFragment;
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
    }

    @Override
    public void navigateToFragment(Fragment targetFragment) {
        Log.d(TAG, "Navigating to sub-fragment: " + targetFragment.getClass().getSimpleName());

        fm.beginTransaction()
                .replace(R.id.fragment_container, targetFragment)
                .addToBackStack("PROFILE_SUB_SCREEN")
                .commit();
    }
}