package com.chefai.app.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.chefai.app.R;
import com.chefai.app.model.CookingTimer;

import java.util.List;

public class TimerAdapter extends RecyclerView.Adapter<TimerAdapter.ViewHolder> {

    public interface OnTimerAction {
        void onAction(String action, int position);
    }

    private Context context;
    private List<CookingTimer> timers;
    private OnTimerAction listener;

    public TimerAdapter(Context context, List<CookingTimer> timers, OnTimerAction listener) {
        this.context = context;
        this.timers = timers;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_timer_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CookingTimer timer = timers.get(position);

        holder.tvTime.setText(timer.getFormattedTime());
        holder.tvLabel.setText(timer.getLabel());

        // Color based on state
        int color;
        if (timer.isFinished()) {
            color = R.color.timer_green;
        } else if (timer.getRemainingSeconds() < 30) {
            color = R.color.red;
        } else {
            color = R.color.primary;
        }
        holder.tvTime.setTextColor(context.getResources().getColor(color, null));

        // Play/Pause button
        holder.btnPlayPause.setText(timer.isRunning() ? "⏸" : "▶");
        holder.btnPlayPause.setVisibility(timer.isFinished() ? View.GONE : View.VISIBLE);

        // Done label
        holder.tvDone.setVisibility(timer.isFinished() ? View.VISIBLE : View.GONE);

        holder.btnPlayPause.setOnClickListener(v -> listener.onAction("play_pause", holder.getAdapterPosition()));
        holder.btnReset.setOnClickListener(v -> listener.onAction("reset", holder.getAdapterPosition()));
        holder.btnRemove.setOnClickListener(v -> listener.onAction("remove", holder.getAdapterPosition()));
    }

    @Override
    public int getItemCount() { return timers.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTime, tvLabel, tvDone;
        Button btnPlayPause, btnReset, btnRemove;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTime = itemView.findViewById(R.id.tv_timer_time);
            tvLabel = itemView.findViewById(R.id.tv_timer_label);
            tvDone = itemView.findViewById(R.id.tv_done);
            btnPlayPause = itemView.findViewById(R.id.btn_play_pause);
            btnReset = itemView.findViewById(R.id.btn_reset);
            btnRemove = itemView.findViewById(R.id.btn_remove);
        }
    }
}
