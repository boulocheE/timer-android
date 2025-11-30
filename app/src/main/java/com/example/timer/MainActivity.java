package com.example.timer;

import android.os.Bundle;
import android.os.SystemClock;

import java.util.Timer;
import java.util.TimerTask;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity
{
	Timer timer;

	private boolean running = false;

	private long startRealTime = 0L;
	private long displayedElapsed = 0L;

	private int speedPercent = 80;


	@Override()
	protected void onCreate(Bundle savedInstanceState)
	{
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_main);
	}



	private void startFakeTimer()
	{
		if (this.running) return;


		startRealTime = SystemClock.uptimeMillis();
		timer = new Timer();
		running = true;

		timer.scheduleAtFixedRate(new TimerTask() {
			@Override
			public void run () {
				long currentReal = SystemClock.uptimeMillis() - startRealTime;
				long totalReal   = currentReal + startRealTime;

				displayedElapsed = totalReal * speedPercent / 100;


				int seconds = (int) (displayedElapsed / 1000);
				int minutes = seconds / 60;

				seconds %= 60;


				// TODO afficher le temps
				//runOnUiThread();
			}
		}, 0, 100);
	}

}
