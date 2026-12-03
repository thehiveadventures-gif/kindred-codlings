package com.kindred.codlings;

import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.os.*;
import android.speech.*;
import android.speech.tts.*;
import android.view.View;
import android.widget.*;
import java.util.*;
import java.util.concurrent.*;
import org.json.*;

public final class ConversationActivity extends Activity implements RecognitionListener {
  private WorldRepository repository;
  private String id;
  private LinearLayout messages, root;
  private EditText input;
  private TextView status;
  private Button listen, send;
  private TextToSpeech speech;
  private SpeechRecognizer recognizer;
  private IllustratedSceneView scene;
  private View illustratedHeader;
  private TextView compactName;
  private boolean speechReady, busy, active;
  private final ExecutorService io = Executors.newSingleThreadExecutor();

  private SharedPreferences prefs() {
    return getSharedPreferences("settings", MODE_PRIVATE);
  }

  @Override
  public void onCreate(Bundle state) {
    super.onCreate(state);
    repository = WorldRepository.get(this);
    JSONObject c = WorldState.primary(repository.snapshot());
    if (c == null) {
      finish();
      return;
    }
    id = c.optString("id");
    root = Ui.column(this);
    root.setPadding(Ui.dp(this, 16), 0, Ui.dp(this, 16), 0);
    root.setBackgroundColor(Ui.BG);
    setContentView(root);
    Ui.insets(
        this,
        root,
        visible -> {
          if (scene != null)
            scene.setVisibility(visible ? android.view.View.GONE : android.view.View.VISIBLE);
          if (illustratedHeader != null) illustratedHeader.setVisibility(visible ? View.GONE : View.VISIBLE);
          if (compactName != null) compactName.setVisibility(visible ? View.VISIBLE : View.GONE);
        });
    illustratedHeader = VillageArt.banner(this, "Talk", c.optString("name"), "");
    root.addView(illustratedHeader);
    compactName = Ui.text(this, c.optString("name"), 18, Ui.GOLD);
    compactName.setVisibility(View.GONE);
    root.addView(compactName);
    scene = new IllustratedSceneView(this, Collections.singletonList(c), IllustratedPainter.Mode.SINGLE, null,512);
    root.addView(scene, new LinearLayout.LayoutParams(-1, Ui.dp(this, 150)));
    root.addView(
        Ui.text(
            this,
            prefs().getString("localEndpoint", "").isEmpty()
                ? (prefs().getBoolean("onDeviceAi", false)
                    ? "On-device AI enabled · availability is checked before each reply"
                    : "Local personality dialogue · preset responses and saved memories")
                : "Local model configured · uses your private LAN endpoint when available",
            12,
            Ui.ACCENT));
    ScrollView scroll = new ScrollView(this);
    messages = Ui.column(this);
    scroll.addView(messages);
    root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
    JSONArray history = c.optJSONArray("conversation");
    if (history != null)
      for (int i = Math.max(0, history.length() - 10); i < history.length(); i++) {
        JSONObject turn = history.optJSONObject(i);
        addMessage("You", turn.optString("user"));
        addMessage(c.optString("name"), turn.optString("reply"));
      }
    status =
        Ui.text(
            this,
            "Tap Listen to speak, or type below. Nothing listens in the background.",
            13,
            Ui.MUTED);
    root.addView(status);
    input = Ui.field(this, "Talk about needs, likes, family, or say 'remember …'");
    input.setMaxLines(3);
    root.addView(input);
    LinearLayout actions = Ui.row(this);
    send = Ui.button(this, "Send", () -> submit(input.getText().toString()));
    listen = Ui.button(this, "Listen", this::listen);
    actions.addView(send, new LinearLayout.LayoutParams(0, -2, 1));
    actions.addView(listen, new LinearLayout.LayoutParams(0, -2, 1));
    root.addView(actions);
    LinearLayout toggles = Ui.row(this);
    Button voice =
        Ui.button(
            this,
            "Voice on/off",
            () -> {
              boolean enabled = !prefs().getBoolean("voice", true);
              prefs().edit().putBoolean("voice", enabled).commit();
              if (!enabled && speech != null) speech.stop();
              status.setText(enabled ? "Spoken replies enabled." : "Spoken replies disabled.");
            });
    Button mic =
        Ui.button(
            this,
            "Mic on/off",
            () -> {
              boolean enabled = !prefs().getBoolean("microphone", false);
              prefs().edit().putBoolean("microphone", enabled).commit();
              if (!enabled && recognizer != null) recognizer.cancel();
              status.setText(
                  enabled
                      ? "Microphone enabled for Listen. Tap Listen when ready."
                      : "Microphone disabled.");
            });
    toggles.addView(voice, new LinearLayout.LayoutParams(0, -2, 1));
    toggles.addView(mic, new LinearLayout.LayoutParams(0, -2, 1));
    root.addView(toggles);
    root.addView(Ui.button(this, "Close conversation", this::finish));
    speech =
        new TextToSpeech(
            this,
            result -> {
              speechReady = result == TextToSpeech.SUCCESS;
              if (speechReady) {
                int language = speech.setLanguage(Locale.getDefault());
                if (language == TextToSpeech.LANG_MISSING_DATA
                    || language == TextToSpeech.LANG_NOT_SUPPORTED) speechReady = false;
                Set<Voice> voices = speech.getVoices();
                if (voices != null) {
                  List<Voice> installed = new ArrayList<>();
                  for (Voice v : voices)
                    if (!v.isNetworkConnectionRequired()
                        && v.getLocale().getLanguage().equals(Locale.getDefault().getLanguage()))
                      installed.add(v);
                  installed.sort(Comparator.comparing(Voice::getName));
                  if (!installed.isEmpty())
                    speech.setVoice(installed.get(CodlingLife.dna(c, 29, installed.size())));
                }
                speech.setPitch("Male".equals(c.optString("gender")) ? .87f : 1.05f);
                speech.setSpeechRate(.92f + CodlingLife.dna(c, 30, 13) / 100f);
              }
            });
    if (getIntent().getBooleanExtra("listen", false))
      status.setText("Tap Listen to begin. Android keeps microphone access under your control.");
  }

  private void addMessage(String sender, String text) {
    LinearLayout card = Ui.card(this);
    card.addView(Ui.text(this, sender, 13, Ui.ACCENT));
    card.addView(Ui.text(this, text, 16, Ui.INK));
    messages.addView(card);
  }

  private void submit(String text) {
    text = text.trim();
    if (text.isEmpty() || busy) return;
    if (text.length() > 2000) {
      status.setText("Keep messages under 2,000 characters.");
      return;
    }
    String user = text;
    busy = true;
    send.setEnabled(false);
    listen.setEnabled(false);
    input.setText("");
    addMessage("You", user);
    status.setText("Thinking…");
    String endpoint = prefs().getString("localEndpoint", ""),
        model = prefs().getString("localModel", "");
    String screen = prefs().getBoolean("screenAwareness", false) ? ScreenObservation.recent() : "";
    boolean onDevice = prefs().getBoolean("onDeviceAi", false);
    io.execute(
        () -> {
          String response = "", mode = "Local personality dialogue", failure = "";
          try {
            JSONObject c = FamilyLife.find(repository.snapshot(), id);
            if (c == null) throw new IllegalStateException("Primary Codling unavailable");
            if (!endpoint.isEmpty()) {
              try {
                response = LocalModel.complete(endpoint, model, c, user, screen);
                mode = "Local language model";
              } catch (Exception e) {
                failure = "Local model unavailable; used local personality dialogue.";
              }
            }
            if (response.isEmpty() && onDevice) {
              try {
                response = OnDeviceModel.reply(c, user, screen);
                mode = "Android on-device language model";
                failure = "";
              } catch (Exception | LinkageError e) {
                failure = "On-device model unavailable; used local personality dialogue.";
              }
            }
            if (response.isEmpty())
              response = OfflineConversation.reply(c, user, System.currentTimeMillis(), screen);
            String answer = response, source = mode;
            repository.mutate(
                all -> {
                  JSONObject saved = FamilyLife.find(all, id);
                  if (saved == null) throw new IllegalStateException("Codling unavailable");
                  if (user.toLowerCase(Locale.ROOT).startsWith("remember "))
                    CodlingLife.remember(
                        saved,
                        "conversation",
                        user.substring(9).trim(),
                        System.currentTimeMillis());
                  OfflineConversation.saveTurn(
                      saved, user, answer, source, System.currentTimeMillis());
                });
          } catch (Exception e) {
            failure = "Conversation could not be saved. Your earlier memories were preserved.";
            response = "I couldn't complete that reply. Please try again.";
          }
          String answer = response, detail = failure.isEmpty() ? mode : failure;
          runOnUiThread(
              () -> {
                busy = false;
                if (isDestroyed()) return;
                send.setEnabled(true);
                listen.setEnabled(true);
                JSONObject c = FamilyLife.find(repository.snapshot(), id);
                addMessage(c == null ? "Codling" : c.optString("name"), answer);
                status.setText(detail);
                if (active
                    && speechReady
                    && prefs().getBoolean("voice", true)
                    && !prefs().getBoolean("quiet", false))
                  speech.speak(
                      answer, TextToSpeech.QUEUE_FLUSH, null, UUID.randomUUID().toString());
              });
        });
  }

  private void listen() {
    if (busy) return;
    if (prefs().getBoolean("quiet", false)) {
      status.setText("Quiet mode is on. Disable it in Settings or type a message.");
      return;
    }
    if (!prefs().getBoolean("microphone", false)) {
      new AlertDialog.Builder(this)
          .setTitle("Enable voice input?")
          .setMessage(
              "Android's speech service may send audio to its provider. Listening starts only when"
                  + " you tap Listen and stops when you leave this screen.")
          .setPositiveButton(
              "Enable",
              (d, w) -> {
                prefs().edit().putBoolean("microphone", true).commit();
                listen();
              })
          .setNegativeButton("Cancel", null)
          .show();
      return;
    }
    if (checkSelfPermission(Manifest.permission.RECORD_AUDIO)
        != PackageManager.PERMISSION_GRANTED) {
      requestPermissions(new String[] {Manifest.permission.RECORD_AUDIO}, 710);
      return;
    }
    if (!SpeechRecognizer.isRecognitionAvailable(this)) {
      status.setText(
          "No Android speech recognizer is installed. Text conversation remains available.");
      return;
    }
    if (speech != null) speech.stop();
    if (recognizer == null) {
      recognizer = SpeechRecognizer.createSpeechRecognizer(this);
      recognizer.setRecognitionListener(this);
    }
    try {
      Intent intent =
          new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
              .putExtra(
                  RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
              .putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true);
      recognizer.startListening(intent);
      status.setText("Listening…");
    } catch (Exception e) {
      status.setText("Speech input is unavailable. Please type instead.");
    }
  }

  @Override
  public void onRequestPermissionsResult(int code, String[] permissions, int[] results) {
    super.onRequestPermissionsResult(code, permissions, results);
    if (code == 710
        && results.length > 0
        && results[0] == PackageManager.PERMISSION_GRANTED
        && active) listen();
    else if (code == 710)
      status.setText("Microphone permission was not granted. Text input remains available.");
  }

  @Override
  public void onReadyForSpeech(Bundle params) {
    status.setText("Listening…");
  }

  @Override
  public void onBeginningOfSpeech() {}

  @Override
  public void onRmsChanged(float rms) {}

  @Override
  public void onBufferReceived(byte[] buffer) {}

  @Override
  public void onEndOfSpeech() {
    status.setText("Processing speech…");
  }

  @Override
  public void onError(int code) {
    status.setText(
        code == SpeechRecognizer.ERROR_NO_MATCH
            ? "No speech recognized. Try Listen again or type."
            : "Speech input unavailable (" + code + "). Try again or type.");
  }

  @Override
  public void onResults(Bundle results) {
    ArrayList<String> words = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
    if (active && words != null && !words.isEmpty()) submit(words.get(0));
  }

  @Override
  public void onPartialResults(Bundle results) {}

  @Override
  public void onEvent(int type, Bundle params) {}

  @Override
  protected void onResume() {
    super.onResume();
    active = true;
    if (scene != null) scene.onResume();
  }

  @Override
  protected void onPause() {
    active = false;
    if (recognizer != null) recognizer.cancel();
    if (speech != null) speech.stop();
    if (scene != null) scene.onPause();
    super.onPause();
  }

  @Override
  protected void onDestroy() {
    if (recognizer != null) recognizer.destroy();
    if (speech != null) speech.shutdown();
    io.shutdown();
    super.onDestroy();
  }
}
