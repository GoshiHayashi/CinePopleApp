package course.examples.cinepople.activity.profile;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.cloudinary.android.MediaManager;
import com.cloudinary.android.callback.ErrorInfo;
import com.cloudinary.android.callback.UploadCallback;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

import course.examples.cinepople.R;
import course.examples.cinepople.data.remote.request.UserUpdateRequest; // 🟢 Import quan trọng
import course.examples.cinepople.databinding.ActivityProfilePersonalInfoBinding;
import course.examples.cinepople.utility.SessionManager;
import course.examples.cinepople.viewmodel.PersonalInfoViewModel;

public class PersonalInfoActivity extends AppCompatActivity {

    private static final String TAG = "PersonalInfoActivity";
    private static final String CLOUD_NAME = "dnashhl4z";
    private static final String UPLOAD_PRESET = "cinepople_upload_avatar_preset";

    private ActivityProfilePersonalInfoBinding binding;
    private PersonalInfoViewModel viewModel;

    private String currentUserId;
    // Biến local để giữ giá trị tạm thời khi edit
    private String currentName = "";
    private String currentPhone = "";
    private String currentDob = "";
    private String currentGender = "";
    private String currentPhotoUrl = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProfilePersonalInfoBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        initCloudinary();

        viewModel = new ViewModelProvider(this).get(PersonalInfoViewModel.class);
        observeViewModel();

        currentUserId = SessionManager.getUserId(this);

        if (currentUserId != null && !currentUserId.isEmpty()) {
            viewModel.loadUserProfile(currentUserId);
        } else {
            Toast.makeText(this, "Phiên đăng nhập hết hạn.", Toast.LENGTH_LONG).show();
            finish();
        }

        setupClickListeners();
    }

    private void initCloudinary() {
        try {
            Map config = new HashMap();
            config.put("cloud_name", CLOUD_NAME);
            MediaManager.init(this, config);
        } catch (IllegalStateException e) {
            Log.w(TAG, "Cloudinary already initialized.");
        }
    }

    private void observeViewModel() {
        viewModel.getUser().observe(this, user -> {
            if (user != null) {
                // Cập nhật UI
                binding.tvName.setText(getSafeString(user.getName()));
                binding.tvEmail.setText(getSafeString(user.getEmail()));
                binding.tvPhone.setText(getSafeString(user.getPhone()));
                binding.tvBirthday.setText(getSafeString(user.getDob()));
                binding.tvGender.setText(getSafeString(user.getGender()));

                // Cập nhật biến local
                currentName = getSafeString(user.getName());
                currentPhone = getSafeString(user.getPhone());
                currentDob = getSafeString(user.getDob());
                currentGender = getSafeString(user.getGender());
                currentPhotoUrl = user.getPhotoUrl();

                if (currentPhotoUrl != null && !currentPhotoUrl.isEmpty()) {
                    String displayUrl = currentPhotoUrl.replace("http://", "https://");
                    Glide.with(this)
                            .load(displayUrl)
                            .placeholder(R.drawable.default_avatar)
                            .error(R.drawable.default_avatar)
                            .circleCrop()
                            .into(binding.ivAvatarEdit);
                } else {
                    binding.ivAvatarEdit.setImageResource(R.drawable.default_avatar);
                }
            }
        });

        viewModel.getErrorMessage().observe(this, error -> {
            if (error != null) {
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    // 🟢 HÀM QUAN TRỌNG: Cập nhật 1 trường thông tin
    private void updateUserField(String fieldName, String newValue) {
        if (currentUserId == null) return;

        // 1. Cập nhật giá trị vào biến local tương ứng
        switch (fieldName) {
            case "fullName": currentName = newValue; break;
            case "phone": currentPhone = newValue; break;
            case "birthday": currentDob = newValue; break;
            case "gender": currentGender = newValue; break;
            case "photoUrl": currentPhotoUrl = newValue; break;
        }

        // 2. Tạo đối tượng Request (để khớp với ViewModel mới)
        UserUpdateRequest request = new UserUpdateRequest(
                currentName,
                currentPhone,
                currentDob,
                currentGender,
                currentPhotoUrl
        );

        Log.d(TAG, "updateUserField: Updating " + fieldName);
        viewModel.updateUserProfile(currentUserId, request);
    }

    private void setupClickListeners() {
        binding.toolbar.setNavigationOnClickListener(v -> onBackPressed());
        binding.ivAvatarEdit.setOnClickListener(v -> pickImageFromGallery());

        binding.btnEditName.setOnClickListener(v ->
                showTextInputDialog("Full Name", currentName, InputType.TYPE_CLASS_TEXT, val -> updateUserField("fullName", val)));

        binding.btnEditPhone.setOnClickListener(v ->
                showTextInputDialog("Phone Number", currentPhone, InputType.TYPE_CLASS_PHONE, val -> updateUserField("phone", val)));

        binding.btnEditBirthday.setOnClickListener(v -> showDatePicker());

        binding.btnEditGender.setOnClickListener(v -> showGenderDialog());
    }

    private void pickImageFromGallery() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        imagePickerLauncher.launch(intent);
    }

    private final ActivityResultLauncher<Intent> imagePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri imageUri = result.getData().getData();
                    binding.ivAvatarEdit.setImageURI(imageUri); // Hiển thị tạm
                    uploadToCloudinary(imageUri);
                }
            }
    );

    private void uploadToCloudinary(Uri uri) {
        if (currentUserId == null) return;
        Toast.makeText(this, "Đang tải ảnh lên...", Toast.LENGTH_SHORT).show();

        String uniquePublicId = "avatar_" + currentUserId + "_" + System.currentTimeMillis();

        MediaManager.get().upload(uri)
                .unsigned(UPLOAD_PRESET)
                .option("folder", "user_avatars")
                .option("public_id", uniquePublicId)
                .callback(new UploadCallback() {
                    @Override
                    public void onStart(String requestId) { }

                    @Override
                    public void onProgress(String requestId, long bytes, long totalBytes) { }

                    @Override
                    public void onSuccess(String requestId, Map resultData) {
                        String newUrl = (String) resultData.get("secure_url");

                        runOnUiThread(() -> {
                            // 🟢 Kiểm tra Activity còn sống để tránh Crash
                            if (isFinishing() || isDestroyed()) return;

                            currentPhotoUrl = newUrl;

                            Glide.with(PersonalInfoActivity.this)
                                    .load(newUrl)
                                    .circleCrop()
                                    .diskCacheStrategy(DiskCacheStrategy.NONE)
                                    .skipMemoryCache(true)
                                    .into(binding.ivAvatarEdit);

                            // Gọi ViewModel để cập nhật URL lên Server
                            viewModel.updateAvatar(currentUserId, newUrl);
                        });
                    }

                    @Override
                    public void onError(String requestId, ErrorInfo errorInfo) {
                        runOnUiThread(() -> {
                            if (!isFinishing() && !isDestroyed()) {
                                Toast.makeText(PersonalInfoActivity.this, "Lỗi upload: " + errorInfo.getDescription(), Toast.LENGTH_SHORT).show();
                            }
                        });
                    }

                    @Override
                    public void onReschedule(String requestId, ErrorInfo errorInfo) { }
                })
                .dispatch();
    }

    private void showTextInputDialog(String title, String oldValue, int inputType, OnDataSubmitted listener) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_edit_input, null);
        builder.setView(view);
        AlertDialog dialog = builder.create();
        if (dialog.getWindow() != null) dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

        ((TextView) view.findViewById(R.id.tvDialogTitle)).setText("Edit " + title);
        EditText etInput = view.findViewById(R.id.etInput);
        etInput.setText(oldValue);
        etInput.setInputType(inputType);
        etInput.setSelection(etInput.getText().length());

        view.findViewById(R.id.btnCloseDialog).setOnClickListener(v -> dialog.dismiss());
        view.findViewById(R.id.btnSave).setOnClickListener(v -> {
            String newValue = etInput.getText().toString().trim();
            if (!newValue.isEmpty()) {
                listener.onSubmit(newValue);
            }
            dialog.dismiss();
        });
        dialog.show();
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        try {
            if (!currentDob.equals("N/A")) {
                String[] parts = currentDob.split("-");
                if (parts.length == 3) {
                    calendar.set(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]) - 1, Integer.parseInt(parts[2]));
                }
            }
        } catch (Exception e) { /* Ignore */ }

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, y, m, d) -> {
                    String dateToSend = String.format("%d-%02d-%02d", y, m + 1, d);
                    updateUserField("birthday", dateToSend);
                }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));

        datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        datePickerDialog.show();
    }

    private void showGenderDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_edit_gender, null);
        builder.setView(view);
        AlertDialog dialog = builder.create();
        if (dialog.getWindow() != null) dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

        RadioGroup radioGroup = view.findViewById(R.id.radioGroupGender);
        RadioButton rbMale = view.findViewById(R.id.rbMale);
        RadioButton rbFemale = view.findViewById(R.id.rbFemale);
        RadioButton rbOther = view.findViewById(R.id.rbOther);

        if ("Male".equalsIgnoreCase(currentGender)) rbMale.setChecked(true);
        else if ("Female".equalsIgnoreCase(currentGender)) rbFemale.setChecked(true);
        else rbOther.setChecked(true);

        view.findViewById(R.id.btnCloseDialog).setOnClickListener(v -> dialog.dismiss());

        view.findViewById(R.id.btnSaveGender).setOnClickListener(v -> {
            int selectedId = radioGroup.getCheckedRadioButtonId();
            String selectedGender = "Other";
            if (selectedId == R.id.rbMale) selectedGender = "Male";
            else if (selectedId == R.id.rbFemale) selectedGender = "Female";

            updateUserField("gender", selectedGender);
            dialog.dismiss();
        });
        dialog.show();
    }

    interface OnDataSubmitted {
        void onSubmit(String value);
    }

    private String getSafeString(String input) {
        return input != null ? input : "N/A";
    }
}