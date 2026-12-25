package com.dosttechnology.app;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.RecognitionListener;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Toast;

import java.util.ArrayList;

public class MainActivity extends Activity {
    private static final int REQUEST_RECORD_AUDIO = 101;
    private SpeechRecognizer speechRecognizer;
    private boolean dialRecognizedNumber;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        setTile(R.id.tile_whatsapp, R.string.code_whatsapp, R.string.tile_whatsapp, R.string.tile_whatsapp_subtitle);
        setTile(R.id.tile_sms, R.string.code_sms, R.string.tile_sms, R.string.tile_sms_subtitle);
        setTile(R.id.tile_call_assistant, R.string.code_call, R.string.tile_call_assistant, R.string.tile_call_subtitle);
        setTile(R.id.tile_ai_chat, R.string.code_ai, R.string.tile_ai_chat, R.string.tile_ai_chat_subtitle);
        setTile(R.id.tile_voice_recognition, R.string.code_voice, R.string.tile_voice_recognition, R.string.tile_voice_subtitle);
        setTile(R.id.tile_message_center, R.string.code_messages, R.string.tile_message_center, R.string.tile_messages_subtitle);

        findViewById(R.id.tile_whatsapp).setOnClickListener(view ->
                openIntent(new Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/"))));
        findViewById(R.id.tile_sms).setOnClickListener(view ->
                openIntent(new Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:"))));
        findViewById(R.id.tile_call_assistant).setOnClickListener(view -> startVoiceInput(true));
        findViewById(R.id.tile_ai_chat).setOnClickListener(view -> showChatInfo());
        findViewById(R.id.tile_voice_recognition).setOnClickListener(view -> startVoiceInput(false));
        findViewById(R.id.tile_message_center).setOnClickListener(view -> openMessageCenter());
    }

    private void setTile(int tileId, int codeId, int titleId, int subtitleId) {
        View tile = findViewById(tileId);
        ((android.widget.TextView) tile.findViewById(R.id.tile_code)).setText(codeId);
        ((android.widget.TextView) tile.findViewById(R.id.tile_title)).setText(titleId);
        ((android.widget.TextView) tile.findViewById(R.id.tile_subtitle)).setText(subtitleId);
    }

    @Override
    protected void onDestroy() {
        if (speechRecognizer != null) {
            speechRecognizer.destroy();
            speechRecognizer = null;
        }
        super.onDestroy();
    }

    private void startVoiceInput(boolean dialNumber) {
        dialRecognizedNumber = dialNumber;
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, REQUEST_RECORD_AUDIO);
            return;
        }
        startRecognition();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode != REQUEST_RECORD_AUDIO) {
            return;
        }
        if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            startRecognition();
        } else {
            Toast.makeText(this, R.string.microphone_permission_required, Toast.LENGTH_LONG).show();
        }
    }

    private void startRecognition() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            Toast.makeText(this, R.string.speech_recognition_unavailable, Toast.LENGTH_LONG).show();
            return;
        }

        if (speechRecognizer != null) {
            speechRecognizer.destroy();
        }
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this);
        speechRecognizer.setRecognitionListener(new RecognitionListener() {
            @Override
            public void onReadyForSpeech(Bundle params) {
            }

            @Override
            public void onBeginningOfSpeech() {
            }

            @Override
            public void onRmsChanged(float rmsdB) {
            }

            @Override
            public void onBufferReceived(byte[] buffer) {
            }

            @Override
            public void onEndOfSpeech() {
            }

            @Override
            public void onError(int error) {
                Toast.makeText(MainActivity.this, R.string.speech_not_recognized, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onResults(Bundle results) {
                ArrayList<String> matches = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                if (matches == null || matches.isEmpty()) {
                    Toast.makeText(MainActivity.this, R.string.speech_not_recognized, Toast.LENGTH_SHORT).show();
                    return;
                }
                handleRecognizedSpeech(matches.get(0));
            }

            @Override
            public void onPartialResults(Bundle partialResults) {
            }

            @Override
            public void onEvent(int eventType, Bundle params) {
            }
        });

        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, getString(R.string.speak_now));
        speechRecognizer.startListening(intent);
    }

    private void handleRecognizedSpeech(String spokenText) {
        if (!dialRecognizedNumber) {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.voice_recognition_title)
                    .setMessage(spokenText)
                    .setPositiveButton(android.R.string.ok, null)
                    .show();
            return;
        }

        String phoneNumber = spokenText.replaceAll("[^0-9+]", "");
        String digits = phoneNumber.replaceAll("[^0-9]", "");
        if (digits.length() < 7) {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.call_assistant_title)
                    .setMessage(getString(R.string.number_not_recognized, spokenText))
                    .setPositiveButton(android.R.string.ok, null)
                    .show();
            return;
        }
        openIntent(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + Uri.encode(phoneNumber))));
    }

    private void openMessageCenter() {
        Intent intent = new Intent(Intent.ACTION_MAIN);
        intent.addCategory(Intent.CATEGORY_APP_MESSAGING);
        if (intent.resolveActivity(getPackageManager()) == null) {
            intent = new Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:"));
        }
        openIntent(intent);
    }

    private void openIntent(Intent intent) {
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException exception) {
            Toast.makeText(this, R.string.no_compatible_app, Toast.LENGTH_LONG).show();
        }
    }

    private void showChatInfo() {
        View content = LayoutInflater.from(this).inflate(R.layout.dialog_chat, null);
        new AlertDialog.Builder(this)
                .setTitle(R.string.ai_chat_title)
                .setView(content)
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }
}
