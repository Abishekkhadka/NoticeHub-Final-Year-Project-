package com.prem.noticehubapp;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.DialogFragment;
import com.google.gson.Gson;
import com.prem.noticehubapp.api.ApiService;
import com.prem.noticehubapp.api.RetrofitClient;
import com.prem.noticehubapp.dto.NoticeCategoryDto;
import com.prem.noticehubapp.dto.NoticeDto;
import com.prem.noticehubapp.dto.ProgramDto;
import com.prem.noticehubapp.dto.PublishNoticeTeacherRequestDto;
import com.prem.noticehubapp.dto.SemesterDto;
import com.prem.noticehubapp.util.TokenManager;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * A DialogFragment for teachers to publish a new notice.
 * This class now includes an interface to notify the parent fragment of a successful publish.
 */
public class AddNoticeDialog extends DialogFragment {

    /**
     * Interface to be implemented by the parent fragment to receive a callback on successful notice publish.
     */
    public interface OnNoticePublishedListener {
        void onNoticePublished();
    }

    private static final long MAX_FILE_SIZE_BYTES = 2 * 1024 * 1024; // 2MB

    private EditText etTitle, etDescription;
    private AutoCompleteTextView spinnerCategory, spinnerProgram, spinnerSemester;
    private Button btnSelectFile, btnPublish;
    private TextView tvFileName, tvBackBtn;
    private ProgressBar progressBar;
    private ApiService apiService;
    private TokenManager tokenManager;
    private Uri selectedFileUri;

    private List<NoticeCategoryDto> categoryList = new ArrayList<>();
    private List<ProgramDto> programList = new ArrayList<>();
    private List<SemesterDto> semesterList = new ArrayList<>();

    private OnNoticePublishedListener listener;
    private ActivityResultLauncher<Intent> filePickerLauncher;

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        // Ensure the parent fragment implements the listener
        try {
            listener = (OnNoticePublishedListener) getParentFragment();
        } catch (ClassCastException e) {
            throw new ClassCastException(getParentFragment().toString() + " must implement OnNoticePublishedListener");
        }
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        apiService = RetrofitClient.getRetrofitInstance().create(ApiService.class);
        tokenManager = new TokenManager(requireContext());

        filePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        Uri uri = result.getData().getData();
                        long fileSize = getFileSize(uri);
                        if (fileSize > MAX_FILE_SIZE_BYTES) {
                            tvFileName.setText("File must be less than 2MB");
                            tvFileName.setTextColor(ContextCompat.getColor(requireContext(), android.R.color.holo_red_dark));
                            selectedFileUri = null; // Don't accept the file
                        } else {
                            selectedFileUri = uri;
                            String fileName = getFileName(selectedFileUri);
                            tvFileName.setText(fileName);
                            tvFileName.setTextColor(ContextCompat.getColor(requireContext(), android.R.color.black));
                        }
                    }
                });
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Optional: Make dialog background transparent
        if (getDialog() != null && getDialog().getWindow() != null) {
            getDialog().getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }
        return inflater.inflate(R.layout.add_notice_dialog, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // NEW: This is the correct place to set the transparent background for the dialog
        if (getDialog() != null && getDialog().getWindow() != null) {
            getDialog().getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        etTitle = view.findViewById(R.id.et_notice_title);
        etDescription = view.findViewById(R.id.et_notice_description);
        spinnerCategory = view.findViewById(R.id.spinner_notice_category);
        spinnerProgram = view.findViewById(R.id.spinner_program);
        spinnerSemester = view.findViewById(R.id.spinner_semester);
        btnSelectFile = view.findViewById(R.id.btn_select_file);
        btnPublish = view.findViewById(R.id.btn_publish);
        tvFileName = view.findViewById(R.id.tv_file_name);
        tvBackBtn = view.findViewById(R.id.tvBackBtn);
        progressBar = view.findViewById(R.id.publish_progress_bar);

        tvBackBtn.setOnClickListener(v -> dismiss());
        btnSelectFile.setOnClickListener(v -> openFilePicker());
        btnPublish.setOnClickListener(v -> publishNotice());

        fetchDropdownData();
    }

    private void fetchDropdownData() {
        String token = "Bearer " + tokenManager.getAuthToken();

        apiService.getAllNoticeCategories(token).enqueue(new Callback<List<NoticeCategoryDto>>() {
            @Override
            public void onResponse(@NonNull Call<List<NoticeCategoryDto>> call, @NonNull Response<List<NoticeCategoryDto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    categoryList = response.body();
                    ArrayAdapter<NoticeCategoryDto> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_dropdown_item_1line, categoryList);
                    spinnerCategory.setAdapter(adapter);
                } else {
                    Toast.makeText(getContext(), "Failed to load categories", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(@NonNull Call<List<NoticeCategoryDto>> call, @NonNull Throwable t) {
                Toast.makeText(getContext(), "Network error loading categories", Toast.LENGTH_SHORT).show();
            }
        });

        apiService.getAllPrograms(token).enqueue(new Callback<List<ProgramDto>>() {
            @Override
            public void onResponse(@NonNull Call<List<ProgramDto>> call, @NonNull Response<List<ProgramDto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    programList = response.body();
                    ArrayAdapter<ProgramDto> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_dropdown_item_1line, programList);
                    spinnerProgram.setAdapter(adapter);
                } else {
                    Toast.makeText(getContext(), "Failed to load programs", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(@NonNull Call<List<ProgramDto>> call, @NonNull Throwable t) {
                Toast.makeText(getContext(), "Network error loading programs", Toast.LENGTH_SHORT).show();
            }
        });

        apiService.getAllSemesters(token).enqueue(new Callback<List<SemesterDto>>() {
            @Override
            public void onResponse(@NonNull Call<List<SemesterDto>> call, @NonNull Response<List<SemesterDto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    semesterList = response.body();
                    ArrayAdapter<SemesterDto> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_dropdown_item_1line, semesterList);
                    spinnerSemester.setAdapter(adapter);
                } else {
                    Toast.makeText(getContext(), "Failed to load semesters", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(@NonNull Call<List<SemesterDto>> call, @NonNull Throwable t) {
                Toast.makeText(getContext(), "Network error loading semesters", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void openFilePicker() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("*/*");
        filePickerLauncher.launch(intent);
    }

    private void publishNotice() {
        String title = etTitle.getText().toString().trim();
        String description = etDescription.getText().toString().trim();

        if (title.isEmpty() || description.isEmpty() || spinnerCategory.getText().toString().isEmpty() ||
                spinnerProgram.getText().toString().isEmpty() || spinnerSemester.getText().toString().isEmpty()) {
            Toast.makeText(getContext(), "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        Long categoryId = getSelectedItemId(categoryList, spinnerCategory.getText().toString());
        Long programId = getSelectedItemId(programList, spinnerProgram.getText().toString());
        Long semesterId = getSelectedItemId(semesterList, spinnerSemester.getText().toString());

        if (categoryId == null || programId == null || semesterId == null) {
            Toast.makeText(getContext(), "Please select valid options from dropdowns", Toast.LENGTH_SHORT).show();
            return;
        }

        showLoading(true);

        PublishNoticeTeacherRequestDto requestDto = new PublishNoticeTeacherRequestDto(title, description, categoryId, programId, semesterId);
        RequestBody requestBody = RequestBody.create(MediaType.parse("application/json; charset=utf-8"), new Gson().toJson(requestDto));
        String token = "Bearer " + tokenManager.getAuthToken();

        Callback<NoticeDto> callback = new Callback<NoticeDto>() {
            @Override
            public void onResponse(@NonNull Call<NoticeDto> call, @NonNull Response<NoticeDto> response) {
                showLoading(false);
                if (response.isSuccessful()) {
                    Toast.makeText(getContext(), "Notice published successfully!", Toast.LENGTH_SHORT).show();
                    // Notify the listener of the successful publish
                    if (listener != null) {
                        listener.onNoticePublished();
                    }
                    dismiss();
                } else {
                    Toast.makeText(getContext(), "Failed to publish notice. Code: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(@NonNull Call<NoticeDto> call, @NonNull Throwable t) {
                showLoading(false);
                Toast.makeText(getContext(), "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        };

        MultipartBody.Part filePart = null;
        if (selectedFileUri != null) {
            try {
                InputStream inputStream = requireContext().getContentResolver().openInputStream(selectedFileUri);
                String fileName = getFileName(selectedFileUri);
                File tempFile = File.createTempFile("upload", ".tmp", requireContext().getCacheDir());
                tempFile.deleteOnExit();
                try (OutputStream outputStream = new FileOutputStream(tempFile)) {
                    byte[] buffer = new byte[4 * 1024];
                    int read;
                    while ((read = inputStream.read(buffer)) != -1) {
                        outputStream.write(buffer, 0, read);
                    }
                    outputStream.flush();
                }
                String mimeType = requireContext().getContentResolver().getType(selectedFileUri);
                RequestBody fileRequestBody = RequestBody.create(MediaType.parse(mimeType != null ? mimeType : "application/octet-stream"), tempFile);
                filePart = MultipartBody.Part.createFormData("file", fileName, fileRequestBody);
            } catch (Exception e) {
                Log.e("AddNoticeDialog", "File processing error", e);
                showLoading(false);
                Toast.makeText(getContext(), "Error processing file", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        apiService.publishNoticeByTeacher(token, requestBody, filePart).enqueue(callback);
    }

    private long getFileSize(Uri uri) {
        Cursor cursor = requireContext().getContentResolver().query(uri, null, null, null, null);
        long size = -1;
        if (cursor != null) {
            int sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE);
            if (sizeIndex != -1) {
                cursor.moveToFirst();
                size = cursor.getLong(sizeIndex);
            }
            cursor.close();
        }
        return size;
    }

    private <T> Long getSelectedItemId(List<T> list, String selectedName) {
        for (T item : list) {
            if (item.toString().equalsIgnoreCase(selectedName)) {
                try {
                    return (Long) item.getClass().getMethod("getId").invoke(item);
                } catch (Exception e) {
                    return null;
                }
            }
        }
        return null;
    }

    private String getFileName(Uri uri) {
        String result = null;
        if (uri.getScheme() != null && uri.getScheme().equals("content")) {
            try (Cursor cursor = requireContext().getContentResolver().query(uri, null, null, null, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    int index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                    if (index != -1) {
                        result = cursor.getString(index);
                    }
                }
            }
        }
        if (result == null) {
            result = uri.getPath();
            int cut = result.lastIndexOf('/');
            if (cut != -1) {
                result = result.substring(cut + 1);
            }
        }
        return result;
    }

    private void showLoading(boolean isLoading) {
        if (isLoading) {
            progressBar.setVisibility(View.VISIBLE);
            btnPublish.setVisibility(View.INVISIBLE);
        } else {
            progressBar.setVisibility(View.GONE);
            btnPublish.setVisibility(View.VISIBLE);
        }
    }
}
