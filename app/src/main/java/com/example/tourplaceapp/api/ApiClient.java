package com.example.tourplaceapp.api;

import android.content.Context;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import java.util.concurrent.TimeUnit;

import com.example.tourplaceapp.utils.TokenManager;

public class ApiClient {
    // IMPORTANT: Update this URL based on your setup:
    // - For Android Emulator: "http://10.0.2.2:8080/" (10.0.2.2 is the special IP to access host machine's localhost)
    // - For Real Device: "http://YOUR_COMPUTER_IP:8080/" (e.g., "http://192.168.1.100:8080/")
    //   To find your computer's IP: Run "ipconfig" (Windows) or "ifconfig" (Mac/Linux) and look for IPv4 address
    // - For Production: "https://your-domain.com/"
    // Note: Endpoints in ApiService include "api/v1/" prefix, so full URL will be: BASE_URL + "api/v1/..."
    private static final String BASE_URL = "http://34.142.230.131:8080/";
    
    private static Retrofit retrofit = null;
    private static ApiService apiService = null;
    private static Context appContext = null;

    public static void initialize(Context context) {
        appContext = context.getApplicationContext();
    }

    public static Retrofit getRetrofit() {
        if (retrofit == null) {
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);

            OkHttpClient.Builder clientBuilder = new OkHttpClient.Builder()
                    .addInterceptor(logging)
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .writeTimeout(30, TimeUnit.SECONDS);

            // Add token interceptor if context is available
            if (appContext != null) {
                clientBuilder.addInterceptor(new TokenInterceptor(appContext));
            }

            OkHttpClient client = clientBuilder.build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }

    public static ApiService getApiService() {
        if (apiService == null) {
            apiService = getRetrofit().create(ApiService.class);
        }
        return apiService;
    }

    // Reset retrofit and apiService when token changes
    public static void reset() {
        retrofit = null;
        apiService = null;
    }

    // Interceptor to add authentication token to requests
    private static class TokenInterceptor implements Interceptor {
        private TokenManager tokenManager;

        public TokenInterceptor(Context context) {
            this.tokenManager = new TokenManager(context);
        }

        @Override
        public okhttp3.Response intercept(Chain chain) throws java.io.IOException {
            Request original = chain.request();
            
            // Get token from storage
            String token = tokenManager.getToken();
            
            // Add token to header if available
            Request.Builder requestBuilder = original.newBuilder();
            if (token != null && !token.isEmpty()) {
                // Avoid double-prefix if token already contains "Bearer "
                String headerValue = token.startsWith("Bearer ") ? token : "Bearer " + token;
                requestBuilder.header("Authorization", headerValue);
            }
            
            Request request = requestBuilder.build();
            return chain.proceed(request);
        }
    }
}

