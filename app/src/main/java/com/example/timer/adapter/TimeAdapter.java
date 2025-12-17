package com.example.timer.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.timer.R;

import java.util.List;

public class TimeAdapter extends RecyclerView.Adapter<TimeAdapter.TimeViewHolder> {

	private List<Long> lstFlag;

	public TimeAdapter(List<Long> lstFlag) {
		this.lstFlag = lstFlag;
	}

	public static class TimeViewHolder extends RecyclerView.ViewHolder {
		TextView txtIteration;
		TextView txtTime;
		TextView txtTotalTime;

		public TimeViewHolder(@NonNull View itemView) {
			super(itemView);

			txtIteration = itemView.findViewById(R.id.iteration);
			txtTime      = itemView.findViewById(R.id.time     );
			txtTotalTime = itemView.findViewById(R.id.totalTime);

		}
	}

	@NonNull
	@Override
	public TimeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
		View view = LayoutInflater.from(parent.getContext())
				.inflate(R.layout.item_time, parent, false);

		return new TimeViewHolder(view);
	}

	@Override
	public void onBindViewHolder(@NonNull TimeViewHolder holder, int position) {
		if (this.lstFlag.isEmpty()) return;

		holder.txtIteration.setText(String.valueOf(getItemCount() - position));

		long currentTime = this.lstFlag.get(position);
		long previousTime = 0L;

		if (position < lstFlag.size() - 1)
			previousTime = this.lstFlag.get(position + 1);

		long lapTime = currentTime - previousTime;


		String formattedLap   = this.getStringFormatTime(holder, R.string.timeFlagDisplay, lapTime);
		String formattedTotal = this.getStringFormatTime(holder, R.string.timeDisplay, currentTime);

		holder.txtTime.setText(formattedLap);
		holder.txtTotalTime.setText(formattedTotal);
	}


	private String getStringFormatTime(TimeViewHolder holder, int resourceId, long time)
	{
		int totalSeconds = (int) (time / 1000);
		int minutes      = totalSeconds / 60;
		int seconds      = totalSeconds % 60;
		int milliseconds = (int) ((time % 1000) / 10);

		return holder.itemView.getContext().getString(
				resourceId,
				minutes,
				seconds,
				milliseconds);
	}

	@Override
	public int getItemCount() {
		return this.lstFlag.size();
	}
}

