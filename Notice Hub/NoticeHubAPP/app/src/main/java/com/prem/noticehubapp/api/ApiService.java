package com.prem.noticehubapp.api;

import com.prem.noticehubapp.dto.NoticeCategoryDto;
import com.prem.noticehubapp.dto.NoticeDetailDto;
import com.prem.noticehubapp.dto.NoticeDto;
import com.prem.noticehubapp.dto.ProgramDto;
import com.prem.noticehubapp.dto.SemesterDto;
import com.prem.noticehubapp.request.*;
import com.prem.noticehubapp.response.JwtResponse;
import com.prem.noticehubapp.response.UserProfileResponse;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.*;
import com.prem.noticehubapp.dto.FcmTokenRequestDto;
import androidx.annotation.Nullable;

import java.util.List;

public interface ApiService {

    @POST("/api/auth/login")
    Call<JwtResponse> loginUser(@Body LoginRequest loginRequest);

    @POST("/api/auth/forgot-password")
    Call<Void> forgotPassword(@Body ForgotPasswordRequest forgotPasswordRequest);

    @POST("/api/auth/verify-otp")
    Call<Void> verifyOtp(@Body VerifyOtpRequest verifyOtpRequest);

    @POST("/api/auth/update-password")
    Call<Void> updatePassword(@Body PasswordUpdateRequest passwordUpdateRequest);

    @POST("/api/auth/update-forgot-password")
    Call<Void> updateForgotPassword(@Body ForgotPasswordUpdateRequest forgotPasswordUpdateRequest);

    @POST("/api/auth/change-password")
    Call<Void> changePassword(@Header("Authorization") String token, @Body ChangePasswordRequest changePasswordRequest);

    @POST("/api/auth/send-email-otp")
    Call<Void> sendEmailOtp(@Header("Authorization") String token, @Body ChangeEmailRequest changeEmailRequest);

    @POST("/api/auth/verify-new-email")
    Call<Void> verifyNewEmail(@Header("Authorization") String token, @Body VerifyNewEmailRequest verifyNewEmailRequest);

    @GET("/api/shared/profile")
    Call<UserProfileResponse> getUserProfile(@Header("Authorization") String token);

    @GET("/api/shared/notices/my-notices")
    Call<List<NoticeDto>> getMyNotices(@Header("Authorization") String token);

    @GET("/api/shared/notices/my-notices/top-5")
    Call<List<NoticeDto>> getMyTop5Notices(@Header("Authorization") String token);

    @POST("/api/shared/notices/read/{noticeRecipientId}")
    Call<Void> markNoticeAsRead(@Header("Authorization") String token, @Path("noticeRecipientId") Long noticeRecipientId);

    @GET("/api/shared/notices/details/{id}")
    Call<NoticeDetailDto> getNoticeDetails(@Header("Authorization") String token, @Path("id") Long noticeId);

    @GET("/api/shared/notices/file/{id}")
    @Streaming
    Call<ResponseBody> downloadNoticeFile(@Header("Authorization") String token, @Path("id") Long noticeId);

    @GET("/api/shared/noticeCategory/all")
    Call<List<NoticeCategoryDto>> getAllNoticeCategories(@Header("Authorization") String token);

    @GET("/api/shared/notices/all")
    Call<List<NoticeDto>> getFilteredNotices(@Header("Authorization") String token,
                                             @Query("categoryId") Long categoryId,
                                             @Query("searchTerm") String searchTerm);

    @GET("/api/shared/programs/all")
    Call<List<ProgramDto>> getAllPrograms(@Header("Authorization") String token);

    @GET("/api/shared/semesters/all")
    Call<List<SemesterDto>> getAllSemesters(@Header("Authorization") String token);

    @Multipart
    @POST("/api/teacher/notices/publish")
    Call<NoticeDto> publishNoticeByTeacher(
            @Header("Authorization") String token,
            @Part("request") RequestBody request,
            @Part @Nullable MultipartBody.Part file
    );

    @POST("/api/shared/fcm/token")
    Call<Void> saveFcmToken(@Header("Authorization") String token, @Body FcmTokenRequestDto requestDto);

    // NEW: API endpoint to clear the FCM token
    @DELETE("/api/shared/fcm/token")
    Call<Void> clearFcmToken(@Header("Authorization") String token);
}