package course.examples.cinepople.activity.auth.signup;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseUser;

import course.examples.cinepople.R;
import course.examples.cinepople.data.remote.request.LoginRequest;
import course.examples.cinepople.viewmodel.LoginViewModel;
import course.examples.cinepople.utility.ValidationUtils;
import course.examples.cinepople.utility.SessionManager;

public class CreateAccountActivity extends AppCompatActivity {

    private static final String TAG = "CreateAccountActivity";
    private FirebaseAuth mAuth;
    private LoginViewModel viewModel;
    private EditText etEmail, etPassword;
    private MaterialButton btnNext;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_auth_create_account);

        mAuth = FirebaseAuth.getInstance();
        viewModel = new ViewModelProvider(this).get(LoginViewModel.class);

        etEmail = findViewById(R.id.ed_email);
        etPassword = findViewById(R.id.ed_password);
        btnNext = findViewById(R.id.btn_next);

        observeViewModel();
        findViewById(R.id.btn_return).setOnClickListener(v -> onBackPressed());

        btnNext.setOnClickListener(v -> attemptFullSignUpFlow());
    }

    private void observeViewModel() {
        viewModel.getLoginSuccess().observe(this, loginData -> {
            if (loginData != null) {
                showLoading(false);

                if (loginData.isNewUser()) {
                    Log.i(TAG, "Đăng ký thành công: Người dùng mới đã được tạo. ID: " + loginData.getId());

                    SessionManager.saveUserSession(this, loginData.getId(), loginData.getEmail());
                    redirectToCreateProfile(loginData.getId(), loginData.getEmail());
                } else {
                    Log.w(TAG, "Đăng ký thất bại: Server trả về isNewUser=false (Tài khoản đã tồn tại).");

                    showError("Email này đã được sử dụng trên hệ thống. Vui lòng đăng nhập.");
                    mAuth.signOut();
                }
            }
        });

        viewModel.getErrorMessage().observe(this, error -> {
            if (error != null) {
                showLoading(false);
                showError(error);
            }
        });

        viewModel.getIsLoading().observe(this, this::showLoading);
    }

    private void attemptFullSignUpFlow() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        String validationError = ValidationUtils.validateSignUp(email, password);
        if (validationError != null) {
            showError(validationError);
            return;
        }

        showLoading(true);

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    showLoading(false);
                    Toast.makeText(this, "Email này đã được đăng ký và mật khẩu chính xác. Vui lòng đăng nhập.", Toast.LENGTH_LONG).show();
                })
                .addOnFailureListener(e -> {
                    attemptFirebaseRegistration(email, password);
                });
    }

    private void attemptFirebaseRegistration(String email, String password) {
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    sendVerificationEmailAndProceed(authResult.getUser(), email, password);
                })
                .addOnFailureListener(e -> {
                    showLoading(false);

                    if (e instanceof FirebaseAuthUserCollisionException) {
                        Log.e(TAG, "Đăng ký thất bại: Email đã được sử dụng.");
                        showError("Tài khoản đã tồn tại. Vui lòng trở về màn hình Đăng nhập.");
                    } else {
                        Log.e(TAG, "Lỗi Firebase: " + e.getMessage());
                        showError("Lỗi tạo tài khoản: " + e.getMessage());
                    }
                });
    }

    private void sendVerificationEmailAndProceed(FirebaseUser user, String email, String password) {
        user.sendEmailVerification()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        user.getIdToken(true).addOnSuccessListener(result -> {
                            String firebaseToken = result.getToken();
                            LoginRequest request = new LoginRequest(email, password, firebaseToken);
                            viewModel.login(request);
                        }).addOnFailureListener(e -> {
                            showLoading(false);
                            showError("Lỗi xác thực Token: Vui lòng thử lại.");
                        });
                    } else {
                        showLoading(false);
                        showError("Lỗi gửi email xác thực. Vui lòng kiểm tra email.");
                    }
                });
    }

    private void redirectToCreateProfile(String userId, String email) {
        Intent intent = new Intent(this, CreateProfileActivity.class);
        intent.putExtra("USER_ID", userId);
        intent.putExtra("USER_EMAIL", email);
        startActivity(intent);
        finish();
    }

    private void showLoading(boolean isLoading) {
        if (btnNext != null) {
            btnNext.setEnabled(!isLoading);
            btnNext.setText(isLoading ? "ĐANG XỬ LÝ..." : "TIẾP TỤC");
        }
    }

    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
}