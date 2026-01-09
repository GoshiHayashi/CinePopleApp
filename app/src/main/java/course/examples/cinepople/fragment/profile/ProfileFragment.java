package course.examples.cinepople.fragment.profile;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;

import course.examples.cinepople.R;
import course.examples.cinepople.activity.auth.LoginActivity;
import course.examples.cinepople.activity.auth.signup.CreateAccountActivity;
import course.examples.cinepople.activity.profile.PersonalInfoActivity;
import course.examples.cinepople.databinding.FragmentMainProfileBinding;
import course.examples.cinepople.utility.SessionManager;
import course.examples.cinepople.viewmodel.PersonalInfoViewModel;

import androidx.appcompat.app.AlertDialog;

import java.util.Locale;
import android.content.res.Configuration;

public class ProfileFragment extends Fragment {

    private static final String TAG = "ProfileFragment";

    private static final String URL_HELP = "https://cinepople.com/support";
    private static final String URL_ABOUT = "https://cinepople.com/info";

    private FragmentMainProfileBinding binding;
    private PersonalInfoViewModel viewModel;

    public interface ProfileNavigationListener {
        void navigateToFragment(Fragment fragment);
    }
    private ProfileNavigationListener navigationListener;

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof ProfileNavigationListener) {
            navigationListener = (ProfileNavigationListener) context;
        } else {
            throw new RuntimeException(context.toString() + " must implement ProfileNavigationListener");
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentMainProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Log.d(TAG, "onViewCreated: ProfileFragment initialized.");

        viewModel = new ViewModelProvider(this).get(PersonalInfoViewModel.class);

        observeViewModel();
        setInitialSwitchState();
        setupListeners();
        updateProfileUI();
    }

    private void observeViewModel() {
        viewModel.getUser().observe(getViewLifecycleOwner(), user -> {
            if (user != null && binding != null) {
                Log.d(TAG, "observeViewModel: User data updated.");
                String displayName = (user.getName() != null && !user.getName().isEmpty())
                        ? user.getName() : "CinePople Member";

                binding.tvUserName.setText(displayName);
                binding.tvRank.setText(user.getRank());
                binding.tvTotalPending.setText(String.valueOf(user.getTotalPending()));
                binding.tvPoint.setText(String.valueOf(user.getCurrentPoint()));

                String photoUrl = user.getPhotoUrl();
                if (photoUrl != null && !photoUrl.isEmpty()) {
                    if (photoUrl.startsWith("http://")) {
                        photoUrl = photoUrl.replace("http://", "https://");
                    }
                    Glide.with(this)
                            .load(photoUrl)
                            .placeholder(R.drawable.default_avatar)
                            .error(R.drawable.default_avatar)
                            .circleCrop()
                            .into(binding.ivAvatar);
                } else {
                    binding.ivAvatar.setImageResource(R.drawable.default_avatar);
                }
            }
        });
    }

    private void updateProfileUI() {
        if (binding == null || getActivity() == null) return;

        String userId = SessionManager.getUserId(getActivity());
        boolean isLoggedIn = (userId != null && !userId.isEmpty());

        Log.d(TAG, "updateProfileUI: User is " + (isLoggedIn ? "logged in." : "logged out."));

        if (isLoggedIn) {
            binding.scrollView.setVisibility(View.VISIBLE);
            binding.loggedOutView.setVisibility(View.GONE);

            Log.d(TAG, "Fetching user profile for ID: " + userId);
            viewModel.loadUserProfile(userId);

        } else {
            binding.scrollView.setVisibility(View.GONE);
            binding.loggedOutView.setVisibility(View.VISIBLE);
        }
    }

    private void setInitialSwitchState() {
        if (binding.switchDarkMode != null && getActivity() != null) {
            boolean isDarkSaved = SessionManager.isDarkMode(getActivity());
            binding.switchDarkMode.setOnCheckedChangeListener(null);
            binding.switchDarkMode.setChecked(isDarkSaved);
            setupDarkModeListener();
        }
    }

    private void setupDarkModeListener() {
        binding.switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (getActivity() == null) return;
            Log.d(TAG, "Dark mode switched to: " + isChecked);
            SessionManager.setDarkMode(getActivity(), isChecked);
            int mode = isChecked ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO;
            AppCompatDelegate.setDefaultNightMode(mode);
        });
    }

    private void setupListeners() {
        if (binding == null) return;
        Log.d(TAG, "setupListeners: Listeners attached.");

        binding.btnGoToLogin.setOnClickListener(v -> startActivity(new Intent(getActivity(), LoginActivity.class)));
        binding.btnGoToSignup.setOnClickListener(v -> startActivity(new Intent(getActivity(), CreateAccountActivity.class)));

        binding.btnLogout.setOnClickListener(v -> logout());

        binding.optionWatchlist.setOnClickListener(v -> onWatchlistClicked());
        binding.optionPaymentMethods.setOnClickListener(v -> onPaymentMethodsClicked());
        binding.optionPersonalInfo.setOnClickListener(v -> onPersonalInfoClicked());
        binding.optionSecurity.setOnClickListener(v -> onSecurityClicked());
        binding.optionHelp.setOnClickListener(v -> onHelpClicked());
        binding.optionAbout.setOnClickListener(v -> onAboutClicked());

        binding.optionLanguage.setOnClickListener(v -> onLanguageClicked());
    }

    // Trong ProfileFragment.java

    private void showLanguageSelectionDialog() {
        final String[] languages = {"Tiếng Việt (Vietnam)", "English (US)"};
        final String[] languageCodes = {"vi", "en"};

        String currentCode = SessionManager.getLanguageCode(requireContext());
        int defaultIndex = -1;
        for (int i = 0; i < languageCodes.length; i++) {
            if (languageCodes[i].equals(currentCode)) {
                defaultIndex = i;
                break;
            }
        }
        if (defaultIndex == -1) defaultIndex = 0;

        final int[] checkedItemIndex = {defaultIndex};

        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext(), R.style.AlertDialogTheme);
        builder.setTitle("Select Language");

        builder.setSingleChoiceItems(languages, checkedItemIndex[0], (dialog, which) -> {
            checkedItemIndex[0] = which;
        });

        builder.setPositiveButton("Update", (dialog, id) -> {
            String selectedCode = languageCodes[checkedItemIndex[0]];
            String selectedName = languages[checkedItemIndex[0]];

            if (!selectedCode.equals(currentCode)) {
                Log.d(TAG, "Language changed to: " + selectedCode);
                SessionManager.setLanguageCode(requireContext(), selectedCode);
                setLocale(selectedCode);

                Toast.makeText(getContext(), "Ngôn ngữ đã đổi thành: " + selectedName, Toast.LENGTH_SHORT).show();
                requireActivity().recreate();

            } else {
                Toast.makeText(getContext(), "Ngôn ngữ không thay đổi.", Toast.LENGTH_SHORT).show();
            }

            dialog.dismiss();
        });

        // 🟢 SỬA LỖI LOGIC: Đặt NegativeButton trước khi gọi create()
        builder.setNegativeButton("Cancel", (dialog, id) -> dialog.dismiss());

        AlertDialog dialog = builder.create();

        // 🟢 CHỈNH SỬA MÀU BACKGROUND (Dùng transparent là chuẩn nhất cho custom dialog)
        if (dialog.getWindow() != null) {
            // Đặt background của cửa sổ thành trong suốt
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            Log.d(TAG, "showLanguageSelectionDialog: Dialog background set to transparent.");
        }

        dialog.show(); // Gọi show() trên đối tượng Dialog đã tạo
    }

    private void setLocale(String languageCode) {
        Locale locale = new Locale(languageCode);
        Locale.setDefault(locale);

        Configuration config = new Configuration();
        config.setLocale(locale);

        requireContext().getResources().updateConfiguration(
                config,
                requireContext().getResources().getDisplayMetrics()
        );
    }

    private void onLanguageClicked() {
        Log.d(TAG, "onLanguageClicked: Showing language selection dialog.");
        showLanguageSelectionDialog();
    }

    private void onWatchlistClicked() { Log.d(TAG, "onWatchlistClicked."); Toast.makeText(getContext(), "Feature: Watchlist", Toast.LENGTH_SHORT).show(); }
    private void onPaymentMethodsClicked() { Log.d(TAG, "onPaymentMethodsClicked."); Toast.makeText(getContext(), "Feature: Payment Methods", Toast.LENGTH_SHORT).show(); }
    private void onSecurityClicked() { Log.d(TAG, "onSecurityClicked."); Toast.makeText(getContext(), "Feature: Security", Toast.LENGTH_SHORT).show(); }

    private void onPersonalInfoClicked() {
        Log.d(TAG, "onPersonalInfoClicked: Navigating to PersonalInfoActivity.");
        Intent intent = new Intent(requireContext(), PersonalInfoActivity.class);
        startActivity(intent);
    }

    private void onHelpClicked() {
        Log.d(TAG, "onHelpClicked: Opening external URL.");
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(URL_HELP));
        try { startActivity(intent); } catch (Exception e) { Log.e(TAG, "Error opening help URL.", e); }
    }

    private void onAboutClicked() {
        Log.d(TAG, "onAboutClicked: Opening external URL.");
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(URL_ABOUT));
        try { startActivity(intent); } catch (Exception e) { Log.e(TAG, "Error opening about URL.", e); }
    }

    private void logout() {
        Log.i(TAG, "logout: Starting user logout process.");
        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            FirebaseAuth.getInstance().signOut();
        }

        if (getActivity() != null) {
            SessionManager.clearSession(getActivity());
        }

        updateProfileUI();
        Toast.makeText(getContext(), "Logout!", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onResume() {
        super.onResume();
        Log.d(TAG, "onResume: Updating profile UI.");
        updateProfileUI();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        Log.d(TAG, "onDestroyView: Cleaning up binding.");
        binding = null;
    }
}