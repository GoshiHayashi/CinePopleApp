package course.examples.cinepople.utility;

import android.text.TextUtils;
import android.util.Patterns;

import java.util.regex.Pattern;

public class ValidationUtils {

    /**
     * Kiểm tra độ mạnh của mật khẩu (sử dụng các quy tắc cơ bản: 8 ký tự, số, chữ hoa).
     * @param password Mật khẩu cần kiểm tra.
     * @return Chuỗi lỗi nếu không hợp lệ, hoặc null nếu hợp lệ.
     */
    public static String isPasswordStrong(String password) {
        if (password == null || password.length() < 8) {
            return "Mật khẩu phải có ít nhất 8 ký tự.";
        }

        // Kiểm tra chữ số
        if (!Pattern.compile("[0-9]").matcher(password).find()) {
            return "Mật khẩu phải chứa ít nhất 1 chữ số.";
        }

        // Kiểm tra chữ hoa
        if (!Pattern.compile("[A-Z]").matcher(password).find()) {
            return "Mật khẩu phải chứa ít nhất 1 chữ hoa.";
        }

        // Mật khẩu hợp lệ
        return null;
    }

    /**
     * Hàm tổng hợp kiểm tra Email và Password cho màn hình Đăng ký/Tạo tài khoản.
     * @param email Email do người dùng nhập.
     * @param password Mật khẩu do người dùng nhập.
     * @return Chuỗi lỗi đầu tiên gặp phải, hoặc null nếu cả hai đều hợp lệ.
     */
    public static String validateSignUp(String email, String password) {
        if (TextUtils.isEmpty(email)) {
            return "Vui lòng nhập Email.";
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            return "Email không hợp lệ.";
        }

        if (TextUtils.isEmpty(password)) {
            return "Vui lòng nhập Mật khẩu.";
        }

        // Kiểm tra độ mạnh của mật khẩu
        String passwordError = isPasswordStrong(password);
        if (passwordError != null) {
            return passwordError;
        }

        return null; // Tất cả đều hợp lệ
    }

    // (Bạn có thể thêm các hàm validate khác như validatePhone, validateName ở đây)
}