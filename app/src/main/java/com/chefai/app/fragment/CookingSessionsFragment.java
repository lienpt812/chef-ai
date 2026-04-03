package com.chefai.app.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chefai.app.R;
import com.chefai.app.activity.CookingModeActivity;
import com.chefai.app.util.CookingSessionStore;

import java.util.ArrayList;
import java.util.List;

public class CookingSessionsFragment extends Fragment {

    private RecyclerView rvSessions;
    private LinearLayout emptyState;
    private SessionAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_cooking_sessions, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        rvSessions = view.findViewById(R.id.rv_cooking_sessions);
        emptyState = view.findViewById(R.id.empty_state);

        rvSessions.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new SessionAdapter(new ArrayList<>());
        rvSessions.setAdapter(adapter);

        refreshData();
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshData();
    }

    private void refreshData() {
        List<CookingSessionStore.Session> sessions = CookingSessionStore.getSessions(requireContext());
        adapter.update(sessions);
        boolean hasData = !sessions.isEmpty();
        rvSessions.setVisibility(hasData ? View.VISIBLE : View.GONE);
        emptyState.setVisibility(hasData ? View.GONE : View.VISIBLE);
    }

    private class SessionAdapter extends RecyclerView.Adapter<SessionAdapter.VH> {
        private final List<CookingSessionStore.Session> list;

        SessionAdapter(List<CookingSessionStore.Session> list) {
            this.list = list;
        }

        void update(List<CookingSessionStore.Session> newList) {
            list.clear();
            list.addAll(newList);
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_cooking_session, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH holder, int position) {
            CookingSessionStore.Session session = list.get(position);
            holder.tvTitle.setText(session.recipeTitle);
            holder.tvProgress.setText(getString(R.string.cooking_progress_format, session.currentStep, session.totalSteps));
            holder.btnContinue.setOnClickListener(v -> {
                Intent intent = new Intent(requireContext(), CookingModeActivity.class);
                intent.putExtra("recipe_id", session.recipeId);
                startActivity(intent);
            });
        }

        @Override
        public int getItemCount() {
            return list.size();
        }

        class VH extends RecyclerView.ViewHolder {
            TextView tvTitle;
            TextView tvProgress;
            Button btnContinue;

            VH(@NonNull View itemView) {
                super(itemView);
                tvTitle = itemView.findViewById(R.id.tv_recipe_title);
                tvProgress = itemView.findViewById(R.id.tv_progress);
                btnContinue = itemView.findViewById(R.id.btn_continue);
            }
        }
    }
}
