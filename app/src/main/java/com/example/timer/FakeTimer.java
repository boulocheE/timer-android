package com.example.timer;

import android.os.SystemClock;
import java.util.Timer;
import java.util.TimerTask;

public class FakeTimer {

	private Timer timer;
	private boolean running = false;

	private long displayedElapsedBeforePause = 0L;
	private long startRealTime = 0L;
	private long lastDisplayedValue = 0L;

	// Valeur reçue directement (ex: 100, 150, 200)
	private int speedPercent = 100;
	private final Listener listener;

	public interface Listener {
		void onTick(long displayedMs);
	}

	public FakeTimer(Listener listener) {
		this.listener = listener;
	}

	public void setSpeedPercent(int p) {
		// Sécurité : si p = 150, le temps sera divisé par 1.5
		final int safeP = (p <= 0) ? 100 : p;

		if (running) {
			pause();
			this.speedPercent = safeP;
			start();
		} else {
			this.speedPercent = safeP;
		}
	}

	public void start() {
		if (this.running) return;

		this.startRealTime = SystemClock.uptimeMillis();
		this.timer = new Timer();
		this.running = true;

		this.timer.scheduleAtFixedRate(new TimerTask() {
			@Override
			public void run() {
				long timeSinceLastStart = SystemClock.uptimeMillis() - startRealTime;

				// Formule de dilatation :
				// Si speedPercent = 150 -> (Temps * 100) / 150 = Temps / 1.5
				long currentSegmentDisplayed = (timeSinceLastStart * 100) / speedPercent;

				lastDisplayedValue = displayedElapsedBeforePause + currentSegmentDisplayed;

				if (listener != null) {
					listener.onTick(lastDisplayedValue);
				}
			}
		}, 0, 10);
	}

	public void pause() {
		if (!this.running) return;

		long timeSinceLastStart = SystemClock.uptimeMillis() - startRealTime;
		displayedElapsedBeforePause += (timeSinceLastStart * 100) / speedPercent;

		running = false;
		if (this.timer != null) {
			this.timer.cancel();
			this.timer = null;
		}
	}

	public void reset() {
		if (this.timer != null) {
			this.timer.cancel();
			this.timer = null;
		}
		running = false;
		displayedElapsedBeforePause = 0L;
		lastDisplayedValue = 0L;
	}

	public long getDisplayedElapsed() {
		return this.lastDisplayedValue;
	}
}