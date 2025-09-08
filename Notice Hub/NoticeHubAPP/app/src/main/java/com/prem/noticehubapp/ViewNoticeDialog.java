package com.prem.noticehubapp;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.DialogFragment;
import com.prem.noticehubapp.R;
import com.prem.noticehubapp.api.ApiService;
import com.prem.noticehubapp.api.RetrofitClient;
import com.prem.noticehubapp.dto.NoticeDetailDto;
import com.prem.noticehubapp.util.TokenManager;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ViewNoticeDialog extends DialogFragment {

    private static final String ARG_NOTICE_ID = "notice_id";
    private static final int PERMISSION_REQUEST_CODE = 100;
    private TextView tvTitle, tvDescription, tvDate, tvPublisher, tvFileName;
    private LinearLayout fileLayout;
    private Long noticeId;
    private ApiService apiService;
    private TokenManager tokenManager;
    private NoticeDetailDto currentNoticeDetails;

    public ViewNoticeDialog() {
        // Required empty public constructor
    }

    public static ViewNoticeDialog newInstance(Long noticeId) {
        ViewNoticeDialog fragment = new ViewNoticeDialog();
        Bundle args = new Bundle();
        args.putLong(ARG_NOTICE_ID, noticeId);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            noticeId = getArguments().getLong(ARG_NOTICE_ID);
        }
        apiService = RetrofitClient.getRetrofitInstance().create(ApiService.class);
        tokenManager = new TokenManager(getContext());
    }

    @SuppressLint("MissingInflatedId")
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {


        // Optional: Make dialog background transparent
        if (getDialog() != null && getDialog().getWindow() != null) {
            getDialog().getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        View view = inflater.inflate(R.layout.view_notice_dialog, container, false);


        tvTitle = view.findViewById(R.id.tvNoticeTitle);
        tvDescription = view.findViewById(R.id.tvNoticeDescription);
        tvDate = view.findViewById(R.id.tvDate);
        tvPublisher = view.findViewById(R.id.publisher);
        fileLayout = view.findViewById(R.id.file_layout);
        tvFileName = view.findViewById(R.id.tvFile);

        view.findViewById(R.id.tvBackBtn).setOnClickListener(v -> dismiss());
        fileLayout.setOnClickListener(v -> checkPermissionAndDownload());

        fetchNoticeDetails();
        return view;
    }

    private void fetchNoticeDetails() {
        String token = tokenManager.getAuthToken();
        if (token == null || noticeId == null) {
            Toast.makeText(getContext(), "Authentication or notice ID missing.", Toast.LENGTH_SHORT).show();
            dismiss();
            return;
        }

        Call<NoticeDetailDto> call = apiService.getNoticeDetails("Bearer " + token, noticeId);
        call.enqueue(new Callback<NoticeDetailDto>() {
            @Override
            public void onResponse(Call<NoticeDetailDto> call, Response<NoticeDetailDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    currentNoticeDetails = response.body();
                    tvTitle.setText(currentNoticeDetails.getTitle());
                    tvDescription.setText(currentNoticeDetails.getDescription());

                    try {
                        SimpleDateFormat apiDateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSSSS", Locale.US);
                        SimpleDateFormat displayDateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.US);
                        Date date = apiDateFormat.parse(currentNoticeDetails.getDatetime());
                        tvDate.setText("Date: " + displayDateFormat.format(date));
                    } catch (ParseException e) {
                        tvDate.setText("Date: unavailable");
                    }

                    tvPublisher.setText("Publisher: " + currentNoticeDetails.getPublisherName() + " (" + currentNoticeDetails.getPublisherRole() + ")");

                    if (currentNoticeDetails.isHasFile()) {
                        fileLayout.setVisibility(View.VISIBLE);
                        tvFileName.setText(currentNoticeDetails.getFileName());

                    } else {
                        fileLayout.setVisibility(View.GONE);
                    }
                } else {
                    Toast.makeText(getContext(), "Failed to load notice details.", Toast.LENGTH_SHORT).show();
                    Log.e("ViewNoticeDialog", "Failed to fetch details: " + response.code());
                    dismiss();
                }
            }

            @Override
            public void onFailure(Call<NoticeDetailDto> call, Throwable t) {
                Toast.makeText(getContext(), "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                Log.e("ViewNoticeDialog", "API call failed", t);
                dismiss();
            }
        });
    }

    private void checkPermissionAndDownload() {
        if (currentNoticeDetails == null || !currentNoticeDetails.isHasFile()) {
            Toast.makeText(getContext(), "No file to download.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            downloadFile();
        } else {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, PERMISSION_REQUEST_CODE);
            } else {
                downloadFile();
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                downloadFile();
            } else {
                Toast.makeText(getContext(), "Permission denied. Cannot download file.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void downloadFile() {
        Toast.makeText(getContext(), "Download started...", Toast.LENGTH_SHORT).show();

        String token = tokenManager.getAuthToken();
        if (token == null) {
            Toast.makeText(getContext(), "Authentication token missing.", Toast.LENGTH_SHORT).show();
            return;
        }

        apiService.downloadNoticeFile("Bearer " + token, noticeId)
                .enqueue(new Callback<ResponseBody>() {
                    @Override
                    public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            new AsyncTask<Void, Void, Boolean>() {
                                @Override
                                protected Boolean doInBackground(Void... voids) {
                                    return writeResponseBodyToDisk(response.body(), currentNoticeDetails.getFileName(), currentNoticeDetails.getFileContentType());
                                }
                                @Override
                                protected void onPostExecute(Boolean success) {
                                    if (success) {
                                        Toast.makeText(getContext(), "Download complete!", Toast.LENGTH_LONG).show();
                                    } else {
                                        Toast.makeText(getContext(), "Download failed.", Toast.LENGTH_LONG).show();
                                    }
                                }
                            }.execute();
                        } else {
                            Toast.makeText(getContext(), "Download failed: " + response.message(), Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<ResponseBody> call, Throwable t) {
                        Toast.makeText(getContext(), "Network error during download: " + t.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    // UPDATED: Method to save the file with the correct filename and MIME type
    private boolean writeResponseBodyToDisk(ResponseBody body, String fileName, String mimeType) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ContentResolver resolver = requireContext().getContentResolver();
            ContentValues contentValues = new ContentValues();
            contentValues.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
            contentValues.put(MediaStore.MediaColumns.MIME_TYPE, mimeType);
            contentValues.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
            Uri uri = null;
            try {
                uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues);
                if (uri == null) {
                    throw new IOException("Failed to create new MediaStore record.");
                }

                try (InputStream inputStream = body.byteStream();
                     OutputStream outputStream = resolver.openOutputStream(uri)) {
                    if (outputStream == null) {
                        throw new IOException("Failed to open output stream.");
                    }
                    byte[] fileReader = new byte[4096];
                    int read;
                    while ((read = inputStream.read(fileReader)) != -1) {
                        outputStream.write(fileReader, 0, read);
                    }
                    outputStream.flush();
                    return true;
                }
            } catch (IOException e) {
                Log.e("Download", "Failed to write file to disk using MediaStore", e);
                return false;
            }
        }
        else {
            try {
                File file = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), fileName);
                InputStream inputStream = null;
                OutputStream outputStream = null;

                try {
                    byte[] fileReader = new byte[4096];
                    long fileSize = body.contentLength();
                    long fileSizeDownloaded = 0;
                    inputStream = body.byteStream();
                    outputStream = new FileOutputStream(file);

                    while (true) {
                        int read = inputStream.read(fileReader);
                        if (read == -1) {
                            break;
                        }
                        outputStream.write(fileReader, 0, read);
                        fileSizeDownloaded += read;
                        Log.d("Download", "File download: " + fileSizeDownloaded + " of " + fileSize);
                    }

                    outputStream.flush();
                    return true;
                } catch (IOException e) {
                    Log.e("Download", "Failed to write file to disk", e);
                    return false;
                } finally {
                    if (inputStream != null) {
                        inputStream.close();
                    }
                    if (outputStream != null) {
                        outputStream.close();
                    }
                }
            } catch (IOException e) {
                Log.e("Download", "IO exception", e);
                return false;
            }
        }
    }
}
