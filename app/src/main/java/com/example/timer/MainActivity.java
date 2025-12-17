package com.example.timer;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.example.timer.adapter.TimeAdapter;
import androidx.recyclerview.widget.LinearLayoutManager;


public class MainActivity extends AppCompatActivity
{
	private FakeTimer timer;

	private Button viewStart;
	private LinearLayout viewStop;
	private LinearLayout viewContinue;

	private TextView txtTimeDisplay;
	private RecyclerView recyclerView;

	private List<Long> lstFlags;

	private TimeAdapter adapter;


	@Override()
	protected void onCreate(Bundle savedInstanceState)
	{
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_main);

		this.txtTimeDisplay = findViewById(R.id.textTimeDisplay);

		this.initAdapter();
		this.initFakeTimer();
		this.initTime();
		this.initViews();
		this.initButton();

		this.applySpeedSettings();
	}



	@Override
	protected void onResume() {
		super.onResume();

		this.applySpeedSettings();
	}


	private void applySpeedSettings ()
	{
		SharedPreferences prefs = getSharedPreferences("TimerPrefs", MODE_PRIVATE);
		int secondsPerMinute = prefs.getInt("seconds_per_minute", 60);

		if (this.timer != null) {
			int speedPercent = (int) ((secondsPerMinute / 60.0) * 100);
			if (speedPercent < 0) speedPercent = 100;

			this.timer.setSpeedPercent(speedPercent);
		}
	}



	private void initFakeTimer ()
	{
		this.timer = new FakeTimer(displayedMs -> {
			int totalSeconds = (int) (displayedMs / 1000);
			int minutes      = totalSeconds / 60;
			int seconds      = totalSeconds % 60;
			int milliseconds = (int) ((displayedMs % 1000) / 10);

			String timeFormat = getString(R.string.timeDisplay, minutes, seconds, milliseconds);

			runOnUiThread(() -> txtTimeDisplay.setText(timeFormat));
		});
	}



	private void initTime()
	{
		String timeFormat = getString(R.string.timeDisplay, 0, 0, 0);
		this.txtTimeDisplay.setText(timeFormat);
	}



	private void initViews()
	{
		this.viewStart    = findViewById(R.id.button_start);
		this.viewStop     = findViewById(R.id.viewStop    );
		this.viewContinue = findViewById(R.id.viewContinue);
		this.recyclerView = findViewById(R.id.timeRecyclerView);

		this.recyclerView.setLayoutManager(new LinearLayoutManager(this));
		this.recyclerView.setAdapter(this.adapter);
	}


	private void initButton()
	{
		findViewById(R.id.button_start   ).setOnClickListener(b -> startFakeTimer());
		findViewById(R.id.button_stop    ).setOnClickListener(b -> resetTimer    ());
		findViewById(R.id.button_continue).setOnClickListener(b -> startFakeTimer());
		findViewById(R.id.button_flag    ).setOnClickListener(b -> flag          ());
		findViewById(R.id.button_pause   ).setOnClickListener(b -> pauseTimer    ());
		findViewById(R.id.button_settings).setOnClickListener(b -> launchSettings());
	}



	private void launchSettings ()
	{
		Intent intent = new Intent(this, SettingsActivity.class);
		intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
		this.startActivity(intent);
		this.overridePendingTransition(0, 0);
	}


	private void initAdapter()
	{
		this.lstFlags = new ArrayList<>();
		this.adapter = new TimeAdapter(this.lstFlags);
	}



	private void startFakeTimer()
	{
		this.timer.start();

		this.viewContinue.setVisibility(View.VISIBLE);
		this.viewStart   .setVisibility(View.GONE);
		this.viewStop    .setVisibility(View.GONE);
	}


	private void pauseTimer()
	{
		this.timer.pause();

		this.viewContinue.setVisibility(View.GONE   );
		this.viewStop    .setVisibility(View.VISIBLE);
	}


	private void resetTimer()
	{
		this.timer.reset();

		this.viewStop    .setVisibility(View.GONE   );
		this.viewStart   .setVisibility(View.VISIBLE);
		this.recyclerView.setVisibility(View.GONE   );

		this.txtTimeDisplay.setTextSize(60);

		this.initTime();
		this.lstFlags.clear();
		this.adapter.notifyDataSetChanged();
	}


	private void flag()
	{
		this.recyclerView.setVisibility(View.VISIBLE);
		this.txtTimeDisplay.setTextSize(40);

		this.lstFlags.add(0, this.timer.getDisplayedElapsed());
		this.adapter.notifyItemInserted(0);
		this.recyclerView.scrollToPosition(0);
	}

}
