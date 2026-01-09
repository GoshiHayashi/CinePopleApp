package course.examples.cinepople.utility;

import android.content.Context;
import android.content.SharedPreferences;

// Lưu ý: Import FirebaseAuth nếu bạn dùng isLoggedIn, nhưng không cần thiết nếu bạn chỉ dùng SharedPreferences
// import com.google.firebase.auth.FirebaseAuth;

public class SessionManager {

    // Tên file SharedPreferences
    public static final String PREF_NAME = "CinepopleSession";

    // Khai báo Keys
    private static final String KEY_USER_EMAIL = "USER_EMAIL";
    private static final String KEY_USER_ID = "USER_ID";
    private static final String KEY_DARK_MODE = "IS_DARK_MODE";
    private static final String KEY_APP_LANGUAGE = "APP_LANGUAGE_CODE"; // Đồng bộ hóa tên key

    /**
     * Hàm tiện ích để lấy SharedPreferences instance.
     */
    private static SharedPreferences getPrefs(Context context) {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    // =================================================================================
    // 1. QUẢN LÝ PHIÊN (User Session & Logout)
    // =================================================================================

    /**
     * Lưu User ID và Email sau khi đăng nhập thành công.
     */
    public static void saveUserSession(Context context, String userId, String email) {
        SharedPreferences.Editor editor = getPrefs(context).edit();
        editor.putString(KEY_USER_ID, userId);
        editor.putString(KEY_USER_EMAIL, email);
        editor.apply();
    }

    /**
     * Kiểm tra trạng thái đăng nhập dựa trên User ID đã lưu.
     */
    public static boolean isLoggedIn(Context context) {
        // Có thể kiểm tra FirebaseAuth hoặc chỉ cần kiểm tra User ID trong SharedPreferences
        return getPrefs(context).getString(KEY_USER_ID, null) != null;
    }

    /**
     * Lấy ID người dùng hiện tại.
     */
    public static String getUserId(Context context) {
        return getPrefs(context).getString(KEY_USER_ID, null);
    }

    /**
     * Xóa toàn bộ Session (Logout).
     */
    public static void clearSession(Context context) {
        getPrefs(context).edit().clear().apply();
    }

    // =================================================================================
    // 2. QUẢN LÝ CÀI ĐẶT ỨNG DỤNG (App Settings)
    // =================================================================================

    // --- Dark Mode ---
    public static void setDarkMode(Context context, boolean isDark) {
        getPrefs(context).edit().putBoolean(KEY_DARK_MODE, isDark).apply();
    }

    public static boolean isDarkMode(Context context) {
        return getPrefs(context).getBoolean(KEY_DARK_MODE, false);
    }

    // --- Ngôn ngữ (Language) ---

    /**
     * 🟢 CẬP NHẬT: Đồng bộ hóa tên hàm thành setLanguageCode.
     * Lưu mã ngôn ngữ mới vào SharedPreferences.
     */
    public static void setLanguageCode(Context context, String languageCode) {
        getPrefs(context).edit().putString(KEY_APP_LANGUAGE, languageCode).apply();
    }

    /**
     * 🟢 CẬP NHẬT: Đồng bộ hóa tên hàm thành getLanguageCode.
     * Mặc định trả về "vi" (Tiếng Việt) nếu chưa thiết lập,
     * vì đây là ngôn ngữ mặc định bạn đã chọn trong logic đổi ngôn ngữ trước đó.
     */
    public static String getLanguageCode(Context context) {
        return getPrefs(context).getString(KEY_APP_LANGUAGE, "vi"); // Thay "en" bằng "vi" để khớp với logic đổi ngôn ngữ
    }
}