package course.examples.cinepople.activity.auth.signup;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.cloudinary.android.MediaManager;
import com.cloudinary.android.callback.ErrorInfo;
import com.cloudinary.android.callback.UploadCallback;
import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import course.examples.cinepople.R;
import course.examples.cinepople.activity.main.MainActivity;
import course.examples.cinepople.data.remote.request.UserUpdateRequest;
import course.examples.cinepople.utility.SessionManager;
import course.examples.cinepople.viewmodel.PersonalInfoViewModel;

public class CreateProfileActivity extends AppCompatActivity {

    private static final String TAG = "CreateProfileActivity";
    private static final String CLOUD_NAME = "dnashhl4z";
    private static final String UPLOAD_PRESET = "cinepople_upload_avatar_preset";

    private EditText etFullName, etPhone, etBirthday;
    private TextView tvGender;
    private MaterialButton btnNext;
    private ImageButton btnReturn;
    private ImageView imgAvatar;

    private PersonalInfoViewModel viewModel;
    private String userId;
    private String userEmail;

    private final Calendar calendar = Calendar.getInstance();
    private String selectedGender = "Other";
    private Uri selectedImageUri = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_auth_create_profile);
        Log.d(TAG, "onCreate: Activity started.");

        initCloudinary();

        Intent intent = getIntent();
        if (intent != null) {
            userId = intent.getStringExtra("USER_ID");
            userEmail = intent.getStringExtra("USER_EMAIL");
        }

        viewModel = new ViewModelProvider(this).get(PersonalInfoViewModel.class);

        initViews();
        setupListeners();
        observeViewModel();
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

    private void initViews() {
        etFullName = findViewById(R.id.ed_fullname);
        etPhone = findViewById(R.id.ed_phone);
        etBirthday = findViewById(R.id.et_birthday);
        tvGender = findViewById(R.id.tv_gender);
        btnNext = findViewById(R.id.btn_next);
        btnReturn = findViewById(R.id.btn_return);
        imgAvatar = findViewById(R.id.img_avatar);
    }

    private void setupListeners() {
        etBirthday.setOnClickListener(v -> showDatePicker());
        tvGender.setOnClickListener(v -> showGenderDialog());
        imgAvatar.setOnClickListener(v -> pickImageFromGallery());
        btnNext.setOnClickListener(v -> attemptUpdateProfile());
        btnReturn.setOnClickListener(v -> onBackPressed());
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

        if ("Male".equalsIgnoreCase(selectedGender)) rbMale.setChecked(true);
        else if ("Female".equalsIgnoreCase(selectedGender)) rbFemale.setChecked(true);
        else rbOther.setChecked(true);

        view.findViewById(R.id.btnSaveGender).setOnClickListener(v -> {
            int selectedId = radioGroup.getCheckedRadioButtonId();
            if (selectedId == R.id.rbMale) selectedGender = "Male";
            else if (selectedId == R.id.rbFemale) selectedGender = "Female";
            else selectedGender = "Other";

            tvGender.setText(selectedGender);
            dialog.dismiss();
        });
        dialog.show();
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
                    selectedImageUri = result.getData().getData();
                    imgAvatar.setImageURI(selectedImageUri);
                }
            }
    );

    private void showDatePicker() {
        DatePickerDialog.OnDateSetListener dateSetListener = (view, year, month, dayOfMonth) -> {
            calendar.set(Calendar.YEAR, year);
            calendar.set(Calendar.MONTH, month);
            calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            updateLabelBirthday();
        };
        new DatePickerDialog(this, dateSetListener,
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void updateLabelBirthday() {
        String myFormat = "yyyy-MM-dd";
        SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.US);
        etBirthday.setText(sdf.format(calendar.getTime()));
    }

    private void attemptUpdateProfile() {
        String fullName = etFullName.getText().toString().trim();
        String rawPhone = etPhone.getText().toString().trim();
        String birthday = etBirthday.getText().toString().trim();
        String gender = tvGender.getText().toString().trim();

        if (TextUtils.isEmpty(fullName)) { etFullName.setError("Required"); return; }
        if (TextUtils.isEmpty(rawPhone)) { etPhone.setError("Required"); return; }
        if (TextUtils.isEmpty(birthday)) { Toast.makeText(this, "Select birthday", Toast.LENGTH_SHORT).show(); return; }
        if (TextUtils.isEmpty(gender)) { Toast.makeText(this, "Select gender", Toast.LENGTH_SHORT).show(); return; }

        String formattedPhone = rawPhone;
        if (rawPhone.startsWith("0")) formattedPhone = "+84" + rawPhone.substring(1);
        else if (!rawPhone.startsWith("+")) formattedPhone = "+84" + rawPhone;

        if (selectedImageUri != null) {
            uploadImageAndSaveProfile(fullName, formattedPhone, birthday, gender);
        } else {
            UserUpdateRequest request = new UserUpdateRequest(fullName, formattedPhone, birthday, gender, null);
            viewModel.updateUserProfile(userId, request);
        }
    }

    private void uploadImageAndSaveProfile(String name, String phone, String dob, String gender) {
        btnNext.setEnabled(false);
        btnNext.setText("Uploading...");

        MediaManager.get().upload(selectedImageUri)
                .unsigned(UPLOAD_PRESET)
                .option("folder", "user_avatars")
                .option("public_id", "avatar_" + userId + "_" + System.currentTimeMillis())
                .callback(new UploadCallback() {
                    @Override
                    public void onStart(String requestId) { }

                    @Override
                    public void onProgress(String requestId, long bytes, long totalBytes) { }

                    @Override
                    public void onSuccess(String requestId, Map resultData) {
                        String imageUrl = (String) resultData.get("secure_url");
                        runOnUiThread(() -> {
                            if (isFinishing() || isDestroyed()) return;
                            btnNext.setText("Saving...");
                            UserUpdateRequest request = new UserUpdateRequest(name, phone, dob, gender, imageUrl);
                            viewModel.updateUserProfile(userId, request);
                        });
                    }

                    @Override
                    public void onError(String requestId, ErrorInfo errorInfo) {
                        runOnUiThread(() -> {
                            if (isFinishing() || isDestroyed()) return;
                            btnNext.setEnabled(true);
                            btnNext.setText("NEXT");
                            Toast.makeText(CreateProfileActivity.this, "Upload failed: " + errorInfo.getDescription(), Toast.LENGTH_SHORT).show();
                        });
                    }

                    @Override
                    public void onReschedule(String requestId, ErrorInfo errorInfo) { }
                })
                .dispatch();
    }

    private void observeViewModel() {
        viewModel.getUser().observe(this, user -> {
            if (user != null) {
                Log.i(TAG, "Profile updated successfully!");
                SessionManager.saveUserSession(this, userId, userEmail);

                Intent intent = new Intent(CreateProfileActivity.this, MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            }
        });

        viewModel.getErrorMessage().observe(this, error -> {
            if (error != null) {
                btnNext.setEnabled(true);
                btnNext.setText("NEXT");
                Toast.makeText(this, error, Toast.LENGTH_LONG).show();
            }
        });
    }
}