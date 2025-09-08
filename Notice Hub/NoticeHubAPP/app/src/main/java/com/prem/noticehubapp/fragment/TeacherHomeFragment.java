package com.prem.noticehubapp.fragment;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.prem.noticehubapp.AddNoticeDialog;
import com.prem.noticehubapp.R;
import com.prem.noticehubapp.ViewNoticeDialog;
import com.prem.noticehubapp.adapter.NoticeAdapter;
import com.prem.noticehubapp.api.ApiService;
import com.prem.noticehubapp.api.RetrofitClient;
import com.prem.noticehubapp.dto.NoticeDto;
import com.prem.noticehubapp.util.TokenManager;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Fragment for the teacher's home screen. Displays a list of top 5 recent notices.
 * Now implements the listener to refresh the list after a new notice is published.
 */
public class TeacherHomeFragment extends Fragment implements NoticeAdapter.OnNoticeClickListener, AddNoticeDialog.OnNoticePublishedListener {

    private RecyclerView recyclerView;
    private NoticeAdapter noticeAdapter;
    private List<NoticeDto> topNotices = new ArrayList<>();
    private ApiService apiService;
    private TokenManager tokenManager;
    private ProgressBar progressBar;
    private TextView tvEmptyState;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_teacher_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        apiService = RetrofitClient.getRetrofitInstance().create(ApiService.class);
        tokenManager = new TokenManager(requireContext());
        recyclerView = view.findViewById(R.id.notice_recycler_view);
        progressBar = view.findViewById(R.id.progress_bar);
        tvEmptyState = view.findViewById(R.id.tv_empty_state);

        setupRecyclerView();
        fetchTop5Notices();

        FloatingActionButton fabAddNotice = view.findViewById(R.id.fab_add_notice);
        fabAddNotice.setOnClickListener(v -> showAddNoticeDialog());
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        noticeAdapter = new NoticeAdapter(topNotices, this);
        recyclerView.setAdapter(noticeAdapter);
    }

    private void fetchTop5Notices() {
        showLoading(true);
        String token = tokenManager.getAuthToken();
        if (token == null) {
            Toast.makeText(getContext(), "Authentication error.", Toast.LENGTH_SHORT).show();
            showLoading(false);
            return;
        }

        apiService.getMyTop5Notices("Bearer " + token).enqueue(new Callback<List<NoticeDto>>() {
            @Override
            public void onResponse(@NonNull Call<List<NoticeDto>> call, @NonNull Response<List<NoticeDto>> response) {
                showLoading(false);
                if (response.isSuccessful() && response.body() != null) {
                    topNotices.clear();
                    topNotices.addAll(response.body());
                    noticeAdapter.notifyDataSetChanged();
                } else {
                    tvEmptyState.setText("Failed to load recent notices.");
                }
                updateEmptyState();
            }

            @Override
            public void onFailure(@NonNull Call<List<NoticeDto>> call, @NonNull Throwable t) {
                showLoading(false);
                tvEmptyState.setText("Network error.");
                updateEmptyState();
            }
        });
    }

    private void updateEmptyState() {
        if (topNotices.isEmpty() && progressBar.getVisibility() == View.GONE) {
            tvEmptyState.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            tvEmptyState.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }

    private void showLoading(boolean isLoading) {
        if (progressBar == null || recyclerView == null || tvEmptyState == null) return;
        progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        recyclerView.setVisibility(isLoading ? View.GONE : View.VISIBLE);
        if(isLoading) tvEmptyState.setVisibility(View.GONE);
    }

    private void showAddNoticeDialog() {
        AddNoticeDialog addNoticeDialog = new AddNoticeDialog();
        addNoticeDialog.show(getParentFragmentManager(), "AddNoticeDialog");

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
                    notice.setRead(true);
                    noticeAdapter.notifyItemChanged(position);
                }
            }
            @Override
            public void onFailure(@NonNull Call<Void> call, @NonNull Throwable t) {
                Log.e("TeacherHomeFragment", "Mark as read API call failed", t);
            }
        });
    }

    @Override
    public void onNoticePublished() {
        // This callback is triggered when a notice is successfully published.
        // We now fetch the latest notices to update the list.
        fetchTop5Notices();
    }
}
