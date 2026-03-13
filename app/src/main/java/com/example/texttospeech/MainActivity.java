package com.example.texttospeech;

import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import org.json.JSONArray;
import org.json.JSONException;
import java.util.Locale;

public class MainActivity extends AppCompatActivity implements TextToSpeech.OnInitListener {

    // Views
    private EditText     editTextInput;
    private LinearLayout btnSpeakLayout, btnStopLayout, btnClearLayout;
    private LinearLayout btnPasteLayout, btnHistoryLayout, btnLogoutLayout;
    private SeekBar      seekBarPitch, seekBarSpeed;
    private TextView     tvPitchValue, tvSpeedValue, tvCharCount;
    private TextView     tvStatus, tvStatusIcon, tvRepeatStatus, tvWelcome;
    private LinearLayout statusLayout, btnRepeatLayout;
    private Spinner      spinnerLanguage;

    // TTS
    private TextToSpeech textToSpeech;
    private boolean isTTSReady    = false;
    private float   pitch         = 1.0f;
    private float   speed         = 1.0f;

    // Features
    private boolean isRepeatOn    = false;
    private Locale  selectedLocale = Locale.US;

    // SharedPreferences keys
    private static final String PREFS_NAME  = "VoiceTypePrefs";
    private static final String KEY_HISTORY = "speech_history";
    private static final int    MAX_HISTORY = 5;

    // Language data
    private final String[] languageNames = {
            "English (US)", "English (UK)", "Hindi", "Spanish",
            "French", "German", "Italian", "Japanese"
    };
    private final Locale[] languageLocales = {
            Locale.US, Locale.UK,
            new Locale("hi", "IN"),
            new Locale("es", "ES"),
            Locale.FRANCE, Locale.GERMANY,
            Locale.ITALY, Locale.JAPAN
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // If not logged in → go to login
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String loggedInUser = prefs.getString("logged_in_user", null);
        if (loggedInUser == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_main);

        // Bind views
        editTextInput    = findViewById(R.id.editTextInput);
        btnSpeakLayout   = findViewById(R.id.btnSpeakLayout);
        btnStopLayout    = findViewById(R.id.btnStopLayout);
        btnClearLayout   = findViewById(R.id.btnClearLayout);
        btnPasteLayout   = findViewById(R.id.btnPasteLayout);
        btnHistoryLayout = findViewById(R.id.btnHistoryLayout);
        btnRepeatLayout  = findViewById(R.id.btnRepeatLayout);
        btnLogoutLayout  = findViewById(R.id.btnLogoutLayout);
        seekBarPitch     = findViewById(R.id.seekBarPitch);
        seekBarSpeed     = findViewById(R.id.seekBarSpeed);
        tvPitchValue     = findViewById(R.id.tvPitchValue);
        tvSpeedValue     = findViewById(R.id.tvSpeedValue);
        tvCharCount      = findViewById(R.id.tvCharCount);
        statusLayout     = findViewById(R.id.statusLayout);
        tvStatus         = findViewById(R.id.tvStatus);
        tvStatusIcon     = findViewById(R.id.tvStatusIcon);
        tvRepeatStatus   = findViewById(R.id.tvRepeatStatus);
        tvWelcome        = findViewById(R.id.tvWelcome);
        spinnerLanguage  = findViewById(R.id.spinnerLanguage);

        // Show welcome username
        tvWelcome.setText("Hi, " + loggedInUser + " 👋");

        // Init TTS
        textToSpeech = new TextToSpeech(this, this);

        // ── Language Spinner with WHITE text fix ──
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(
                this, android.R.layout.simple_spinner_item, languageNames) {

            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                TextView tv = view.findViewById(android.R.id.text1);
                tv.setTextColor(Color.WHITE);
                tv.setTextSize(14);
                return view;
            }

            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                View view = super.getDropDownView(position, convertView, parent);
                TextView tv = view.findViewById(android.R.id.text1);
                tv.setTextColor(Color.WHITE);
                tv.setBackgroundColor(Color.parseColor("#111827"));
                tv.setPadding(24, 20, 24, 20);
                tv.setTextSize(14);
                return view;
            }
        };
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerLanguage.setAdapter(adapter);

        spinnerLanguage.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                selectedLocale = languageLocales[pos];
                if (isTTSReady) {
                    int result = textToSpeech.setLanguage(selectedLocale);
                    if (result == TextToSpeech.LANG_MISSING_DATA
                            || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                        showStatus("⚠️", "Language not supported on this device.", "#FF8F00", "#2A1A00");
                    } else {
                        showStatus("🌍", "Language: " + languageNames[pos], "#2EA043", "#0D2818");
                    }
                }
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        // ── Character counter ──
        editTextInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {
                tvCharCount.setText(s.length() + " chars");
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        // ── Pitch SeekBar ──
        seekBarPitch.setMax(15);
        seekBarPitch.setProgress(5);
        seekBarPitch.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean f) {
                pitch = 0.5f + (p * 0.1f);
                tvPitchValue.setText(String.format("%.1f", pitch));
            }
            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) {}
        });

        // ── Speed SeekBar ──
        seekBarSpeed.setMax(15);
        seekBarSpeed.setProgress(5);
        seekBarSpeed.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean f) {
                speed = 0.5f + (p * 0.1f);
                tvSpeedValue.setText(String.format("%.1f", speed));
            }
            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) {}
        });

        // ── SPEAK ──
        btnSpeakLayout.setOnClickListener(v -> {
            String text = editTextInput.getText().toString().trim();
            if (text.isEmpty()) {
                showStatus("⚠️", "Please enter some text first!", "#FF8F00", "#2A1A00");
                return;
            }
            if (!isTTSReady) {
                showStatus("⏳", "TTS engine is initializing...", "#FF8F00", "#2A1A00");
                return;
            }
            saveToHistory(text);
            speakText(text);
        });

        // ── STOP ──
        btnStopLayout.setOnClickListener(v -> {
            isRepeatOn = false;
            tvRepeatStatus.setText("OFF");
            tvRepeatStatus.setTextColor(Color.parseColor("#EF5350"));
            if (textToSpeech != null && textToSpeech.isSpeaking()) {
                textToSpeech.stop();
                showStatus("⏹", "Speech stopped.", "#EF5350", "#2A0D0D");
            } else {
                showStatus("ℹ️", "Nothing is playing right now.", "#4A7BAD", "#0D1A2A");
            }
        });

        // ── CLEAR ──
        btnClearLayout.setOnClickListener(v -> {
            editTextInput.setText("");
            showStatus("🗑️", "Text cleared.", "#4A7BAD", "#0D1A2A");
        });

        // ── PASTE from clipboard ──
        btnPasteLayout.setOnClickListener(v -> {
            ClipboardManager clipboard = (ClipboardManager)
                    getSystemService(Context.CLIPBOARD_SERVICE);
            if (clipboard != null && clipboard.hasPrimaryClip()
                    && clipboard.getPrimaryClip() != null
                    && clipboard.getPrimaryClip().getItemCount() > 0) {
                CharSequence pasteData = clipboard.getPrimaryClip()
                        .getItemAt(0).coerceToText(this);
                editTextInput.setText(pasteData);
                editTextInput.setSelection(editTextInput.getText().length());
                showStatus("📋", "Text pasted from clipboard!", "#2EA043", "#0D2818");
            } else {
                showStatus("⚠️", "Clipboard is empty!", "#FF8F00", "#2A1A00");
            }
        });

        // ── REPEAT toggle ──
        btnRepeatLayout.setOnClickListener(v -> {
            isRepeatOn = !isRepeatOn;
            tvRepeatStatus.setText(isRepeatOn ? "ON" : "OFF");
            tvRepeatStatus.setTextColor(Color.parseColor(isRepeatOn ? "#2EA043" : "#EF5350"));
            showStatus("🔁", "Repeat is " + (isRepeatOn ? "ON — will loop!" : "OFF"),
                    isRepeatOn ? "#2EA043" : "#4A7BAD",
                    isRepeatOn ? "#0D2818" : "#0D1A2A");
        });

        // ── HISTORY ──
        btnHistoryLayout.setOnClickListener(v -> showHistoryDialog());

        // ── LOGOUT ──
        btnLogoutLayout.setOnClickListener(v -> {
            getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                    .edit().remove("logged_in_user").apply();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    /** Speak text with optional repeat */
    private void speakText(String text) {
        textToSpeech.setPitch(pitch);
        textToSpeech.setSpeechRate(speed);
        textToSpeech.speak(text, TextToSpeech.QUEUE_FLUSH, null, "TTS_ID");
        showStatus("🔊", "Speaking" + (isRepeatOn ? " (Repeat ON 🔁)" : "") + "...", "#2EA043", "#0D2818");

        if (isRepeatOn) {
            textToSpeech.setOnUtteranceProgressListener(
                    new android.speech.tts.UtteranceProgressListener() {
                        @Override public void onStart(String uid) {}
                        @Override public void onError(String uid) {}
                        @Override public void onDone(String uid) {
                            if (isRepeatOn) runOnUiThread(() -> speakText(text));
                        }
                    });
        }
    }

    /** Save text to history (max 5) */
    private void saveToHistory(String text) {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        try {
            JSONArray array = new JSONArray(prefs.getString(KEY_HISTORY, "[]"));
            for (int i = 0; i < array.length(); i++) {
                if (array.getString(i).equals(text)) { array.remove(i); break; }
            }
            JSONArray newArray = new JSONArray();
            newArray.put(text);
            for (int i = 0; i < Math.min(array.length(), MAX_HISTORY - 1); i++) {
                newArray.put(array.get(i));
            }
            prefs.edit().putString(KEY_HISTORY, newArray.toString()).apply();
        } catch (JSONException e) { e.printStackTrace(); }
    }

    /** Show speech history dialog */
    private void showHistoryDialog() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        try {
            JSONArray array = new JSONArray(prefs.getString(KEY_HISTORY, "[]"));
            if (array.length() == 0) {
                showStatus("📜", "No history yet. Speak something first!", "#4A7BAD", "#0D1A2A");
                return;
            }
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < array.length(); i++) {
                sb.append(i + 1).append(".  ").append(array.getString(i)).append("\n\n");
            }
            new android.app.AlertDialog.Builder(this)
                    .setTitle("📜 Speech History")
                    .setMessage(sb.toString().trim())
                    .setPositiveButton("Close", null)
                    .setNeutralButton("Clear History", (d, w) -> {
                        prefs.edit().remove(KEY_HISTORY).apply();
                        showStatus("🗑️", "History cleared.", "#4A7BAD", "#0D1A2A");
                    })
                    .show();
        } catch (JSONException e) { e.printStackTrace(); }
    }

    /** Show colored status bar */
    private void showStatus(String icon, String message, String textColor, String bgColor) {
        statusLayout.setVisibility(View.VISIBLE);
        tvStatusIcon.setText(icon);
        tvStatus.setText(message);
        tvStatus.setTextColor(Color.parseColor(textColor));
        statusLayout.setBackgroundColor(Color.parseColor(bgColor));
    }

    @Override
    public void onInit(int status) {
        if (status == TextToSpeech.SUCCESS) {
            int result = textToSpeech.setLanguage(selectedLocale);
            if (result == TextToSpeech.LANG_MISSING_DATA
                    || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                showStatus("❌", "Language not supported.", "#EF5350", "#2A0D0D");
            } else {
                isTTSReady = true;
                showStatus("✅", "TTS Engine Ready — Type and tap Speak!", "#2EA043", "#0D2818");
            }
        } else {
            showStatus("❌", "TTS Initialization failed.", "#EF5350", "#2A0D0D");
        }
    }

    @Override
    protected void onDestroy() {
        if (textToSpeech != null) {
            textToSpeech.stop();
            textToSpeech.shutdown();
        }
        super.onDestroy();
    }
}