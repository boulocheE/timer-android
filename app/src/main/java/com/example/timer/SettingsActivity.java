package com.example.timer;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.slider.Slider;

public class SettingsActivity extends AppCompatActivity
{
	private int duration = 60;
	private Slider   slider;
	private EditText etSeconds;

	@Override()
	protected void onCreate(Bundle savedInstanceState)
	{
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_settings);

		this.getDuration();
		this.initButton();
		this.initDurationTimer();
	}


	@Override
	protected  void onResume ()
	{
		super.onResume();

		this.getDuration();
	}


	@Override
	protected void onStop ()
	{
		super.onStop();

		this.saveDuration();
	}


	private void initButton()
	{
		findViewById(R.id.button_return).setOnClickListener(b -> {
			saveDuration();
			launchSettings();
		});
	}



	private void getDuration ()
	{
		SharedPreferences prefs = getSharedPreferences("TimerPrefs", MODE_PRIVATE);
		this.duration = prefs.getInt("seconds_per_minute", 60);
	}



	private void saveDuration()
	{
		SharedPreferences prefs = getSharedPreferences("TimerPrefs", MODE_PRIVATE);
		prefs.edit().putInt("seconds_per_minute", this.duration).commit();
	}



	private void initDurationTimer ()
	{
		this.slider    = findViewById(R.id.duration_slider);
		this.etSeconds = findViewById(R.id.et_seconds);

		this.slider.setValue(this.duration);
		this.etSeconds.setText(String.valueOf(this.duration));

		this.initListenerButton();
		this.initListenerSlider();
		this.initListenerEditText();
	}



	private void initListenerButton ()
	{
		Button btnAdd    = findViewById(R.id.btn_add   );
		Button btnRemove = findViewById(R.id.btn_remove);

		btnAdd.setOnClickListener(b -> {
			if (duration < 200) {
				duration ++;
				updateUI();
			}
		});


		btnRemove.setOnClickListener(b -> {
			if (duration > 10) {
				duration --;
				updateUI();
			}
		});
	}


	private void initListenerSlider ()
	{
		this.slider.addOnChangeListener((slider, v, fromUser) -> {
			if (fromUser)
			{
				duration = (int) v;
				updateUI();
			}
		});
	}


	private void initListenerEditText ()
	{
		this.etSeconds.addTextChangedListener(new TextWatcher() {
			@Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
			@Override public void onTextChanged(CharSequence s, int start, int before, int count) {}

			@Override
			public void afterTextChanged(Editable s) {
				String val = s.toString();

				if (val.isEmpty()) return;

				try {
					int input = Integer.parseInt(val);

					if (input >= 10 && input <= 200)
					{
						duration = input;
						if (slider.getValue() != (float) duration)
							slider.setValue(duration);
						saveDuration();
					}
				} catch (NumberFormatException e) {}
			}
		});
	}


	private void updateUI() { etSeconds.setText(String.valueOf(duration)); }




	private void launchSettings ()
	{
		Intent intent = new Intent(this, MainActivity.class);
		intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
		this.startActivity(intent);
		this.overridePendingTransition(0, 0);
	}

}
