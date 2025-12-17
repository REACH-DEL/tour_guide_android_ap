package com.example.tourplaceapp.api;

import com.example.tourplaceapp.api.models.ApiPlace;
import com.example.tourplaceapp.api.models.ApiResponse;
import com.example.tourplaceapp.api.models.AuthResponse;
import com.example.tourplaceapp.api.models.ChangePasswordRequest;
import com.example.tourplaceapp.api.models.CreateReviewRequest;
import com.example.tourplaceapp.api.models.CreateSearchHistoryRequest;
import com.example.tourplaceapp.api.models.FileUploadResponse;
import com.example.tourplaceapp.api.models.ForgotPasswordRequest;
import com.example.tourplaceapp.api.models.LoginRequest;
import com.example.tourplaceapp.api.models.OtpRequest;
import com.example.tourplaceapp.api.models.OtpStatusResponse;
import com.example.tourplaceapp.api.models.PlaceRatingStats;
import com.example.tourplaceapp.api.models.RegisterRequest;
import com.example.tourplaceapp.api.models.ResetPasswordRequest;
import com.example.tourplaceapp.api.models.Review;
import com.example.tourplaceapp.api.models.SearchHistory;
import com.example.tourplaceapp.api.models.SearchResult;
import com.example.tourplaceapp.api.models.UpdateProfileImageRequest;
import com.example.tourplaceapp.api.models.UpdateReviewRequest;

import java.util.List;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Multipart;
import retrofit2.http.PATCH;
import retrofit2.http.Part;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {
    
    // Authentication endpoints
    @POST("api/v1/auth/register")
    Call<ApiResponse<Void>> register(@Body RegisterRequest request);
    
    @POST("api/v1/auth/verify-otp")
    Call<ApiResponse<AuthResponse>> verifyOtp(@Body OtpRequest request);
    
    @POST("api/v1/auth/resend-otp")
    Call<ApiResponse<Void>> resendOtp(@Body RegisterRequest request);
    
    @POST("api/v1/auth/login")
    Call<ApiResponse<AuthResponse>> login(@Body LoginRequest request);
    
    @GET("api/v1/auth/profile")
    Call<ApiResponse<AuthResponse.User>> getProfile();

    @POST("api/v1/auth/logout")
    Call<ApiResponse<Void>> logout();
    
    @POST("api/v1/auth/forgot-password")
    Call<ApiResponse<Void>> forgotPassword(@Body ForgotPasswordRequest request);
    
    @POST("api/v1/auth/reset-password")
    Call<ApiResponse<Void>> resetPassword(@Body ResetPasswordRequest request);
    
    @POST("api/v1/auth/otp-status")
    Call<ApiResponse<OtpStatusResponse>> getOtpStatus(@Body ForgotPasswordRequest request);
    
    @PUT("api/v1/auth/profile/image")
    Call<ApiResponse<AuthResponse.User>> updateProfileImage(@Body UpdateProfileImageRequest request);
    
    @PUT("api/v1/auth/profile/password")
    Call<ApiResponse<Void>> changePassword(@Body ChangePasswordRequest request);
    
    // Place endpoints (token is optional - will be added by interceptor if available)
    @GET("api/v1/places")
    Call<ApiResponse<List<ApiPlace>>> getAllPlaces(@Query("filter") String filter);
    
    @GET("api/v1/places/{id}")
    Call<ApiResponse<ApiPlace>> getPlaceById(@Path("id") String id);
    
    @GET("api/v1/places/search")
    Call<ApiResponse<List<SearchResult>>> searchPlaces(@Query("query") String query);

    @GET("api/v1/places/nearby")
    Call<ApiResponse<List<ApiPlace>>> getNearbyPlaces(@Query("lat") double latitude, @Query("longitude") double longitude, @Query("limit") Integer limit);
    
    // Favorite endpoints
    @POST("api/v1/favorites/{placeId}")
    Call<ApiResponse<Object>> addFavorite(@Path("placeId") String placeId);
    
    @DELETE("api/v1/favorites/{placeId}")
    Call<ApiResponse<Void>> removeFavorite(@Path("placeId") String placeId);
    
    @GET("api/v1/favorites")
    Call<ApiResponse<List<ApiPlace>>> getFavorites();
    
    @GET("api/v1/favorites/check/{placeId}")
    Call<ApiResponse<Boolean>> checkFavorite(@Path("placeId") String placeId);
    
    // Search History endpoints
    @GET("api/v1/search-history")
    Call<ApiResponse<List<SearchHistory>>> getSearchHistory();
    
    @POST("api/v1/search-history")
    Call<ApiResponse<SearchHistory>> createSearchHistory(@Body CreateSearchHistoryRequest request);
    
    @PATCH("api/v1/search-history/{id}")
    Call<ApiResponse<Void>> updateSearchHistory(@Path("id") String searchId);
    
    @DELETE("api/v1/search-history/{id}")
    Call<ApiResponse<Void>> deleteSearchHistory(@Path("id") String searchId);
    
    // Review endpoints
    @POST("api/v1/reviews")
    Call<ApiResponse<Review>> createReview(@Body CreateReviewRequest request);
    
    @PUT("api/v1/reviews/{reviewId}")
    Call<ApiResponse<Review>> updateReview(@Path("reviewId") String reviewId, @Body UpdateReviewRequest request);
    
    @DELETE("api/v1/reviews/{reviewId}")
    Call<ApiResponse<Void>> deleteReview(@Path("reviewId") String reviewId);
    
    @GET("api/v1/reviews/place/{placeId}")
    Call<ApiResponse<List<Review>>> getReviewsByPlace(@Path("placeId") String placeId);
    
    @GET("api/v1/reviews/user/{userId}")
    Call<ApiResponse<List<Review>>> getReviewsByUser(@Path("userId") String userId);
    
    @GET("api/v1/reviews/place/{placeId}/rating")
    Call<ApiResponse<PlaceRatingStats>> getPlaceRatingStats(@Path("placeId") String placeId);
    
    // File upload endpoints
    @Multipart
    @POST("api/v1/file/upload")
    Call<ApiResponse<FileUploadResponse>> uploadFile(@Part MultipartBody.Part file, @Part("fileType") RequestBody fileType);
    
    @DELETE("api/v1/file/delete/{fileName}")
    Call<ApiResponse<Void>> deleteFile(@Path("fileName") String fileName);
}

