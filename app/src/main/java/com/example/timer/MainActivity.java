package com.example.timer;

import android.os.Bundle;
import android.os.SystemClock;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Timer;
import java.util.TimerTask;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity
{
	private Timer timer;

	private boolean running = false;
	private long realElapsed= 0L;
	private long startRealTime = 0L;
	private long displayedElapsed = 0L;

	private int speedPercent = 120;

	private Button viewStart;
	private LinearLayout viewStop;
	private LinearLayout viewContinue;

	private TextView txtTimeDisplay;


	@Override()
	protected void onCreate(Bundle savedInstanceState)
	{
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_main);

		this.txtTimeDisplay = findViewById(R.id.textTimeDisplay);

		this.initTime();
		this.initViews();
		this.initButton();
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
	}


	private void initButton()
	{
		findViewById(R.id.button_start   ).setOnClickListener(b -> startFakeTimer());
		findViewById(R.id.button_stop    ).setOnClickListener(b -> resetTimer    ());
		findViewById(R.id.button_continue).setOnClickListener(b -> startFakeTimer());
		findViewById(R.id.button_flag    ).setOnClickListener(b -> flag          ());
		findViewById(R.id.button_pause   ).setOnClickListener(b -> pauseTimer    ());
	}



	private void startFakeTimer()
	{
		if (this.running) return;


		this.startRealTime = SystemClock.uptimeMillis();
		this.timer = new Timer();
		this.running = true;

		this.viewContinue.setVisibility(View.VISIBLE);
		this.viewStart   .setVisibility(View.GONE);
		this.viewStop    .setVisibility(View.GONE);

		this.timer.scheduleAtFixedRate(new TimerTask() {
			@Override
			public void run () {
				long currentReal = SystemClock.uptimeMillis() - startRealTime;
				long totalReal   = realElapsed + currentReal;

				displayedElapsed = totalReal * speedPercent / 100;


				int totalSeconds = (int) (displayedElapsed / 1000);
				int minutes      = totalSeconds / 60;
				int seconds      = totalSeconds % 60;
				int milliseconds = (int) ((displayedElapsed % 1000) / 10);

				String timeFormat = getString(R.string.timeDisplay, minutes, seconds, milliseconds);

				runOnUiThread(() -> txtTimeDisplay.setText(timeFormat));
			}
		}, 0, 10);
	}


	private void pauseTimer()
	{
		if (!this.running) return;

		this.realElapsed = SystemClock.uptimeMillis() - this.startRealTime;
		this.timer.cancel();

		running = false;


		this.viewContinue.setVisibility(View.GONE   );
		this.viewStop    .setVisibility(View.VISIBLE);
	}


	private void resetTimer()
	{
		if (this.timer != null) this.timer.cancel();

		this.running = false;
		this.realElapsed = 0L;
		this.displayedElapsed = 0L;


		this.viewStop .setVisibility(View.GONE   );
		this.viewStart.setVisibility(View.VISIBLE);

		this.initTime();
	}


	private void flag()
	{
		// TODO
	}


	private void setSpeedPercent(int speedPercent) { this.speedPercent = speedPercent; }

}
