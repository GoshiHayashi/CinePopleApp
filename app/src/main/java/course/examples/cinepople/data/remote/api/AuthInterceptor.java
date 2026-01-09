package course.examples.cinepople.data.remote.api;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GetTokenResult;

import java.io.IOException;

import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

public class AuthInterceptor implements Interceptor {

    @NonNull
    @Override
    public Response intercept(@NonNull Chain chain) throws IOException {
        Request originalRequest = chain.request();
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

        if (user == null) {
            return chain.proceed(originalRequest);
        }

        try {
            GetTokenResult result = Tasks.await(user.getIdToken(false));
            String token = result.getToken();

            Request modifiedRequest = originalRequest.newBuilder()
                    .header("Authorization", "Bearer " + token)
                    .method(originalRequest.method(), originalRequest.body())
                    .build();

            return chain.proceed(modifiedRequest);

        } catch (Exception e) {
            return chain.proceed(originalRequest);
        }
    }
}