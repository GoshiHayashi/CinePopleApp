package course.examples.cinepople.activity.auth;

import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;

import android.util.Base64;
import android.util.Log;

import android.view.LayoutInflater;
import android.view.View;

import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.facebook.CallbackManager;
import com.facebook.FacebookCallback;
import com.facebook.FacebookException;
import com.facebook.login.LoginManager;
import com.facebook.login.LoginResult;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FacebookAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;

import course.examples.cinepople.R;
import course.examples.cinepople.activity.main.MainActivity;
import course.examples.cinepople.activity.auth.signup.CreateAccountActivity;
import course.examples.cinepople.data.remote.request.LoginRequest;
import course.examples.cinepople.utility.SessionManager;
import course.examples.cinepople.viewmodel.LoginViewModel;

public class LoginActivity extends AppCompatActivity {

    private static final String TAG = "LoginActivity";
    private static final long DIALOG_DISPLAY_TIME = 2000;

    private EditText editTextEmail, editTextPassword;
    private MaterialButton buttonLogin;
    private TextView textViewSignUp, textViewForgotPassword;

    private LoginViewModel viewModel;
    private FirebaseAuth mAuth;
    private GoogleSignInClient googleSignInClient;
    private ActivityResultLauncher<Intent> googleLauncher;
    private CallbackManager callbackManager;

    private String titleSuccess = "Login Success";
    private String messageSuccess = "Welcome Back!";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_auth_login);
        Log.d(TAG, "onCreate: Activity was created.");

        printKeyHash();

        mAuth = FirebaseAuth.getInstance();
        viewModel = new ViewModelProvider(this).get(LoginViewModel.class);
        callbackManager = CallbackManager.Factory.create();

        initViews();
        setupListeners();
        observeViewModel();
        setupGoogleLogin();
        setupFacebookLogin();
    }

    private void printKeyHash() {
        try {
            PackageInfo info = getPackageManager().getPackageInfo(
                    getPackageName(),
                    PackageManager.GET_SIGNATURES);
            for (Signature signature : info.signatures) {
                MessageDigest md = MessageDigest.getInstance("SHA");
                md.update(signature.toByteArray());
                String hashKey = Base64.encodeToString(md.digest(), Base64.DEFAULT);
                Log.e("MY_KEY_HASH", "KeyHash: " + hashKey);
            }
        } catch (PackageManager.NameNotFoundException | NoSuchAlgorithmException e) {
            Log.e("MY_KEY_HASH", "Error getting Key Hash: " + e.toString());
        }
    }

    private void initViews() {
        editTextEmail = findViewById(R.id.ed_email);
        editTextPassword = findViewById(R.id.ed_password);
        buttonLogin = findViewById(R.id.btn_login);
        textViewSignUp = findViewById(R.id.tv_signup);
        textViewForgotPassword = findViewById(R.id.tv_forgotPassword);
    }

    private void setupListeners() {
        buttonLogin.setOnClickListener(v -> loginUser());

        textViewSignUp.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, CreateAccountActivity.class)));

        textViewForgotPassword.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, ForgotPasswordActivity.class)));
    }

    private void observeViewModel() {
        viewModel.getLoginSuccess().observe(this, loginData -> {
            if (loginData != null) {
                if (loginData.isNewUser()) {
                    showLoading(false);
                    showUserNotCreatedDialog(loginData.getEmail());
                } else {
                    saveUserSession(loginData.getEmail(), loginData.getId());
                    showLoading(false);
                    showLoginSuccessDialog(titleSuccess, messageSuccess);
                }
            }
        });

        viewModel.getErrorMessage().observe(this, error -> {
            if (error != null) {
                showLoading(false);
                Toast.makeText(this, "Đăng nhập thất bại: " + error, Toast.LENGTH_LONG).show();
            }
        });

        viewModel.getIsLoading().observe(this, this::showLoading);
    }

    private void loginUser() {
        String email = editTextEmail.getText().toString().trim();
        String password = editTextPassword.getText().toString().trim();

        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            if (TextUtils.isEmpty(email)) editTextEmail.setError("Vui lòng nhập email");
            if (TextUtils.isEmpty(password)) editTextPassword.setError("Vui lòng nhập mật khẩu");
            return;
        }

        showLoading(true);

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> getFirebaseTokenAndCallCustomApi(email, password))
                .addOnFailureListener(e -> {
                    showLoading(false);
                    Toast.makeText(this, "Tài khoản hoặc mật khẩu không đúng.", Toast.LENGTH_SHORT).show();
                });
    }

    private void firebaseAuthWithGoogle(String idToken) {
        AuthCredential credential = GoogleAuthProvider.getCredential(idToken, null);
        showLoading(true);

        mAuth.signInWithCredential(credential)
                .addOnSuccessListener(authResult ->
                        getFirebaseTokenAndCallCustomApi(mAuth.getCurrentUser().getEmail(), "DUMMY_PASSWORD"))
                .addOnFailureListener(e -> {
                    showLoading(false);
                    Toast.makeText(this, "Đăng nhập Google thất bại: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void getFirebaseTokenAndCallCustomApi(String email, String password) {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) {
            showLoading(false);
            Toast.makeText(this, "Lỗi xác thực Firebase.", Toast.LENGTH_SHORT).show();
            return;
        }

        user.getIdToken(true).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                String firebaseToken = task.getResult().getToken();
                LoginRequest request = new LoginRequest(email, password, firebaseToken);
                viewModel.login(request);
            } else {
                showLoading(false);
                Toast.makeText(this, "Lỗi lấy Firebase Token.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void saveUserSession(String email, String userId) {
        SessionManager.saveUserSession(this, userId, email);
    }

    private void showLoading(boolean isLoading) {
        if (isLoading) {
            buttonLogin.setEnabled(false);
            buttonLogin.setText("Đang tải...");
        } else {
            buttonLogin.setEnabled(true);
            buttonLogin.setText("Đăng nhập");
        }
    }

    private void showUserNotCreatedDialog(String email) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Tài khoản chưa được tạo");
        builder.setMessage("Tài khoản này đã được xác thực qua Google/Facebook nhưng chưa hoàn tất đăng ký. Bạn có muốn chuyển sang màn hình Đăng ký không?");

        builder.setPositiveButton("Đăng ký", (dialog, which) -> {
            Intent intent = new Intent(LoginActivity.this, CreateAccountActivity.class);
            intent.putExtra("PREFILLED_EMAIL", email);
            startActivity(intent);
        });

        builder.setNegativeButton("Hủy", (dialog, which) -> {
            mAuth.signOut();
            dialog.dismiss();
        });

        AlertDialog dialog = builder.create();
        dialog.show();
    }

    private void showLoginSuccessDialog(String title, String message) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_auth_success, null);

        ((TextView) dialogView.findViewById(R.id.tv_dialog_message)).setText(message);
        ((TextView) dialogView.findViewById(R.id.tv_dialog_subtext)).setText(title);

        AlertDialog dialog = builder.setView(dialogView).setCancelable(false).create();
        dialog.show();

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (dialog.isShowing()) dialog.dismiss();
            startActivity(new Intent(LoginActivity.this, MainActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
            finish();
        }, DIALOG_DISPLAY_TIME);
    }

    private void setupGoogleLogin() {
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build();

        googleSignInClient = GoogleSignIn.getClient(this, gso);

        googleLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        Intent data = result.getData();
                        Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
                        try {
                            GoogleSignInAccount account = task.getResult(ApiException.class);
                            if (account != null) {
                                firebaseAuthWithGoogle(account.getIdToken());
                            }
                        } catch (ApiException e) {
                            Log.e(TAG, "Google Sign In Failed", e);
                            Toast.makeText(LoginActivity.this, "Đăng nhập Google thất bại.", Toast.LENGTH_SHORT).show();
                        }
                    }
                });

        findViewById(R.id.btn_google_login).setOnClickListener(v -> {
            Intent signInIntent = googleSignInClient.getSignInIntent();
            googleLauncher.launch(signInIntent);
        });
    }

    private void setupFacebookLogin() {
        findViewById(R.id.btn_facebook_login).setOnClickListener(v -> {
            LoginManager.getInstance().logInWithReadPermissions(
                    LoginActivity.this, Arrays.asList("email", "public_profile"));
        });

        LoginManager.getInstance().registerCallback(callbackManager, new FacebookCallback<LoginResult>() {
            @Override
            public void onSuccess(LoginResult loginResult) {
                handleFacebookAccessToken(loginResult.getAccessToken());
            }

            @Override
            public void onCancel() {
                Toast.makeText(LoginActivity.this, "Đã hủy đăng nhập Facebook.", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(FacebookException error) {
                Log.e(TAG, "Facebook Login Error", error);
                Toast.makeText(LoginActivity.this, "Lỗi đăng nhập Facebook: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        callbackManager.onActivityResult(requestCode, resultCode, data);
        super.onActivityResult(requestCode, resultCode, data);
    }

    private void handleFacebookAccessToken(com.facebook.AccessToken token) {
        AuthCredential credential = FacebookAuthProvider.getCredential(token.getToken());
        showLoading(true);

        mAuth.signInWithCredential(credential)
                .addOnSuccessListener(authResult -> {
                    FirebaseUser user = mAuth.getCurrentUser();
                    if (user != null) {
                        getFirebaseTokenAndCallCustomApi(user.getEmail(), "DUMMY_PASSWORD");
                    }
                })
                .addOnFailureListener(e -> {
                    showLoading(false);
                    Toast.makeText(LoginActivity.this, "Xác thực thất bại: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}