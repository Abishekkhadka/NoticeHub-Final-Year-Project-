package com.prem.noticehubapp.fragment;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.prem.noticehubapp.R;
import com.prem.noticehubapp.ViewNoticeDialog;
import com.prem.noticehubapp.adapter.NoticeAdapter;
import com.prem.noticehubapp.api.ApiService;
import com.prem.noticehubapp.api.RetrofitClient;
import com.prem.noticehubapp.dto.NoticeDto;
import com.prem.noticehubapp.util.TokenManager;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class StudentNoticeFragment extends Fragment implements NoticeAdapter.OnNoticeClickListener {

    private RecyclerView recyclerView;
    private NoticeAdapter noticeAdapter;
    private List<NoticeDto> allNotices = new ArrayList<>();
    private List<NoticeDto> filteredNotices = new ArrayList<>();
    private ApiService apiService;
    private TokenManager tokenManager;
    private ProgressBar progressBar;
    private TextView tvEmptyState;
    private EditText etSearch;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_student_notice, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        apiService = RetrofitClient.getRetrofitInstance().create(ApiService.class);
        tokenManager = new TokenManager(requireContext());
        recyclerView = view.findViewById(R.id.notice_recycler_view);
        progressBar = view.findViewById(R.id.progress_bar);
        tvEmptyState = view.findViewById(R.id.tv_empty_state);
        etSearch = view.findViewById(R.id.et_search);

        setupRecyclerView();
        setupSearchListener();
        fetchNotices();
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        noticeAdapter = new NoticeAdapter(filteredNotices, this);
        recyclerView.setAdapter(noticeAdapter);
    }

    private void setupSearchListener() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { filterNotices(s.toString()); }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void fetchNotices() {
        showLoading(true);
        String token = tokenManager.getAuthToken();
        if (token == null) {
            Toast.makeText(getContext(), "Authentication error.", Toast.LENGTH_SHORT).show();
            showLoading(false);
            return;
        }

        apiService.getMyNotices("Bearer " + token).enqueue(new Callback<List<NoticeDto>>() {
            @Override
            public void onResponse(@NonNull Call<List<NoticeDto>> call, @NonNull Response<List<NoticeDto>> response) {
                showLoading(false);
                if (response.isSuccessful() && response.body() != null) {
                    allNotices.clear();
                    allNotices.addAll(response.body());
                    filterNotices(etSearch.getText().toString());
                } else {
                    tvEmptyState.setText("Failed to load notices.");
                    updateEmptyState();
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<NoticeDto>> call, @NonNull Throwable t) {
                showLoading(false);
                tvEmptyState.setText("Network error.");
                updateEmptyState();
            }
        });
    }

    private void filterNotices(String query) {
        filteredNotices.clear();
        if (query.isEmpty()) {
            filteredNotices.addAll(allNotices);
        } else {
            String lowerCaseQuery = query.toLowerCase();
            filteredNotices.addAll(allNotices.stream()
                    .filter(notice -> notice.getTitle().toLowerCase().contains(lowerCaseQuery))
                    .collect(Collectors.toList()));
        }
        noticeAdapter.notifyDataSetChanged();
        updateEmptyState();
    }

    private void updateEmptyState() {
        if (filteredNotices.isEmpty()) {
            tvEmptyState.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            tvEmptyState.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }

    private void showLoading(boolean isLoading) {
        progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        recyclerView.setVisibility(isLoading ? View.GONE : View.VISIBLE);
        if(isLoading) tvEmptyState.setVisibility(View.GONE);
    }

    @Override
    public void onNoticeClick(NoticeDto notice, int position) {
        if (!notice.isRead()) {
            markNoticeAsRead(notice, position);
        }
        ViewNoticeDialog.newInstance(notice.getId()).show(getParentFragmentManager(), "ViewNoticeDialog");
    }

    private void markNoticeAsRead(NoticeDto notice, int position) {
        String token = tokenManager.getAuthToken();
        if (token == null) return;

        apiService.markNoticeAsRead("Bearer " + token, notice.getNoticeRecipientId()).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(@NonNull Call<Void> call, @NonNull Response<Void> response) {
                if (response.isSuccessful()) {
                    // MASTER LIST CONCEPT: Update the object in the master list first.
                    for (NoticeDto masterNotice : allNotices) {
                        if (Objects.equals(masterNotice.getId(), notice.getId())) {
                            masterNotice.setRead(true);
                            break;
                        }
                    }
                    // Then update the object in the currently displayed list.
                    notice.setRead(true);
                    noticeAdapter.notifyItemChanged(position);
                }
            }
            @Override
            public void onFailure(@NonNull Call<Void> call, @NonNull Throwable t) {
                Log.e("StudentNoticeFragment", "Mark as read API call failed", t);
            }
        });
    }
}
