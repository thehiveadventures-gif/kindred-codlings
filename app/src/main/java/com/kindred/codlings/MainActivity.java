package com.kindred.codlings;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import androidx.core.content.FileProvider;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.text.DateFormat;
import java.util.*;
import java.util.concurrent.*;
import org.json.*;

public final class MainActivity extends Activity {
  public static final String[] GENRES = {
    "Fantasy",
    "Sci-Fi",
    "Post-Apocalyptic",
    "Western",
    "Superhero",
    "Horror",
    "Modern",
    "Steampunk",
    "Tactical",
    "Demonic",
    "Angelic",
    "Robotic"
  };
  private static final int BARCODE_PHOTO = 4401,
      CAMERA = 4402,
      OFFERING = 4403,
      EXPORT = 4404,
      IMPORT = 4405,
      OVERLAY = 4406,
      ART_STUDIO = 4407,
      EXPORT_ART = 4408,
      IMPORT_ART = 4409;
  private WorldRepository repository;
  private LinearLayout root, outer;
  private TextView message;
  private IllustratedSceneView scene;
  private String page = "Home",
      selectedId = "",
      draftCodes = "",
      offeringId = "",
      draftGenre = "Fantasy",
      draftGender = "Female";
  private File pendingCamera;
  private EditText codeInput;
  private Spinner genreInput, genderInput;
  private final ExecutorService io = Executors.newSingleThreadExecutor();
  private boolean resumed;
  private final Handler clock = new Handler(Looper.getMainLooper());
  private final Runnable tick =
      new Runnable() {
        public void run() {
          if (!resumed) return;
          try {
            repository.advance(System.currentTimeMillis());
          } catch (Exception e) {
            notice(
                "Activity could not be saved. Please try again; existing Codlings were preserved.");
          }
          clock.postDelayed(this, 60_000);
        }
      };

  @Override
  public void onCreate(Bundle state) {
    super.onCreate(state);
    repository = WorldRepository.get(this);
    if (state != null) {
      page = state.getString("page", "Home");
      selectedId = state.getString("selected", "");
      draftCodes = state.getString("codes", "");
      draftGenre = state.getString("genre", "Fantasy");
      draftGender = state.getString("gender", "Female");
      offeringId = state.getString("offering", "");
      String name = state.getString("capture");
      if (name != null) pendingCamera = new File(getCacheDir(), "barcode-camera/" + name);
    }
    show(page);
  }

  @Override
  protected void onSaveInstanceState(Bundle state) {
    saveDraft();
    state.putString("page", page);
    state.putString("selected", selectedId);
    state.putString("codes", draftCodes);
    state.putString("genre", draftGenre);
    state.putString("gender", draftGender);
    state.putString("offering", offeringId);
    if (pendingCamera != null) state.putString("capture", pendingCamera.getName());
    super.onSaveInstanceState(state);
  }

  @Override
  protected void onPause() {
    resumed = false;
    clock.removeCallbacks(tick);
    saveDraft();
    savePositions();
    if (scene != null) scene.onPause();
    super.onPause();
  }

  @Override
  protected void onResume() {
    super.onResume();
    resumed = true;
    if (scene != null) scene.onResume();
    clock.postDelayed(tick, 60_000);
  }

  @Override
  protected void onDestroy() {
    clock.removeCallbacks(tick);
    io.shutdown();
    super.onDestroy();
  }

  @Override
  public void onBackPressed() {
    if (!"Home".equals(page)) show("Home");
    else super.onBackPressed();
  }

  private void savePositions() {
    // Stored 3D positions remain untouched while the illustrated presentation is active.
  }

  private void saveDraft() {
    if (codeInput != null) {
      draftCodes = codeInput.getText().toString();
      if (genreInput != null) draftGenre = genreInput.getSelectedItem().toString();
      if (genderInput != null) draftGender = genderInput.getSelectedItem().toString();
    }
  }

  private void base(String newPage, String title, String subtitle) {
    saveDraft();
    savePositions();
    if (scene != null) {
      scene.onPause();
      scene = null;
    }
    codeInput = null;
    genreInput = null;
    genderInput = null;
    page = newPage;
    outer = Ui.column(this);
    outer.setBackgroundColor(Ui.BG);
    setContentView(outer);
    Ui.insets(this, outer);
    outer.addView(VillageArt.banner(this, newPage, title, subtitle));
    ScrollView scroll = new ScrollView(this);
    scroll.setFillViewport(false);
    root = Ui.column(this);
    root.setPadding(Ui.dp(this, 20), Ui.dp(this, 8), Ui.dp(this, 20), Ui.dp(this, 24));
    scroll.addView(root);
    outer.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
    LinearLayout nav = Ui.row(this);
    nav.setBackgroundColor(Ui.PANEL);
    for (String tab : new String[] {"Home", "Genesis", "World", "Collection", "More"}) {
      TextView item = Ui.text(this, tab, 12, tab.equals(newPage) ? Ui.ACCENT : Ui.MUTED);
      item.setGravity(Gravity.CENTER);
      item.setMinHeight(Ui.dp(this, 60));
      item.setContentDescription("Navigate to " + tab);
      HabitatUi.navigation(this, item, tab, tab.equals(newPage));
      nav.addView(item, new LinearLayout.LayoutParams(0, -1, 1));
      item.setOnClickListener(v -> show(tab));
    }
    outer.addView(nav, new LinearLayout.LayoutParams(-1, Ui.dp(this, 60)));
    message = Ui.text(this, "", 14, Ui.GOLD);
    if (!repository.healthy()) root.addView(Ui.text(this, repository.error(), 15, Ui.GOLD));
  }

  private void show(String target) {
    switch (target) {
      case "Genesis":
        genesis();
        break;
      case "Collection":
        collection(null);
        break;
      case "Nursery":
        collection("Nursery");
        break;
      case "Sanctuary":
        collection("Sanctuary");
        break;
      case "World":
        world();
        break;
      case "Profile":
        profile(selectedId);
        break;
      case "Journal":
        journal(null);
        break;
      case "Settings":
        settings();
        break;
      case "Family":
        family(selectedId);
        break;
      case "More":
        more();
        break;
      case "Help":
        help();
        break;
      case "Companion":
        companionHome();
        break;
      default:
        home();
    }
  }

  private TextView line(String value) {
    TextView v = Ui.text(this, value, 15, Ui.MUTED);
    root.addView(v);
    return v;
  }

  private void action(String label, Runnable action) {
    root.addView(Ui.button(this, label, action));
  }

  private void notice(String text) {
    if (isFinishing() || isDestroyed()) return;
    Toast.makeText(this, text, Toast.LENGTH_LONG).show();
    if (message != null) message.setText(text);
  }

  private void error(Exception e) {
    new AlertDialog.Builder(this)
        .setTitle("Change not saved")
        .setMessage(
            e.getMessage() == null
                ? "Existing Codlings were preserved. Please try again."
                : e.getMessage())
        .setPositiveButton("OK", null)
        .show();
  }

  private ArrayList<JSONObject> all() {
    return repository.snapshot();
  }

  private void addScene(List<JSONObject> residents, boolean shared, int height) {
    scene = new IllustratedSceneView(this, residents, shared ? IllustratedPainter.Mode.BIOME : IllustratedPainter.Mode.SINGLE, this::profile);
    root.addView(scene, new LinearLayout.LayoutParams(-1, Ui.dp(this, height)));
  }

  private void home() {
    if (!repository.healthy()) {
      base("Home", "Your world is protected", "A save needs attention before play can resume.");
      line(repository.error());
      action("Settings & recovery backup", this::settings);
      return;
    }
    base("Home", "Kindred Valley", "");
    outer.removeAllViews();
    FrameLayout stage = new FrameLayout(this);
    outer.addView(stage, new LinearLayout.LayoutParams(-1, 0, 1));
    LinearLayout hud = Ui.row(this);
    hud.setTag("village-hud");
    hud.setBackgroundColor(0xee0b121b);
    hud.setPadding(Ui.dp(this, 14), Ui.dp(this, 5), Ui.dp(this, 12), Ui.dp(this, 5));
    LinearLayout title = Ui.column(this);
    title.addView(Ui.text(this, "K I N D R E D", 10, Ui.GOLD));
    TextView heading = Ui.text(this, "Kindred Valley", 22, Ui.INK);
    heading.setTypeface(Typeface.create("serif", Typeface.BOLD));
    title.addView(heading);
    hud.addView(title, new LinearLayout.LayoutParams(0, -2, 1));
    Button journal = Ui.button(this, "Journal", () -> journal(null));
    journal.setTextSize(12);
    journal.setBackground(VillageArt.frame(this, 0xff304448));
    hud.addView(journal, new LinearLayout.LayoutParams(Ui.dp(this, 76), Ui.dp(this, 48)));
    Button settings = Ui.button(this, "More", this::more);
    settings.setTextSize(12);
    settings.setContentDescription("More: settings, permissions, help and backups");
    settings.setBackground(VillageArt.frame(this, 0xff304448));
    LinearLayout.LayoutParams more = new LinearLayout.LayoutParams(Ui.dp(this, 62), Ui.dp(this, 48));
    more.leftMargin = Ui.dp(this, 7);
    hud.addView(settings, more);
    ScrollView scroll = new ScrollView(this);
    scroll.setFillViewport(false);
    VillageView village = new VillageView(this, prefs().getBoolean("reducedMotion", false), destination -> {
      if ("Talk".equals(destination)) talk();
      else show(destination);
    });
    scroll.addView(village);
    stage.addView(scroll, new FrameLayout.LayoutParams(-1, -1));
    stage.addView(hud, new FrameLayout.LayoutParams(-1, -2, Gravity.TOP));
    JSONObject primary = WorldState.primary(all());
    LinearLayout dock = Ui.column(this);
    dock.setTag("village-dock");
    dock.setBackgroundColor(0xf50b121b);
    dock.setPadding(Ui.dp(this, 12), 0, Ui.dp(this, 12), Ui.dp(this, 4));
    String label = primary == null ? "Your first Codling awaits · visit Barcode Genesis"
        : "★ " + primary.optString("name") + "  ·  Mood " + primary.optInt("mood", 60) + "  ·  Meet & care  ›";
    Button companion = Ui.button(this, label, primary == null ? this::genesis : this::companionHome);
    companion.setTag("village-companion");
    companion.setTextSize(13);
    companion.setBackground(VillageArt.frame(this, 0xff35534d));
    companion.setContentDescription(primary == null ? "Create your first Codling at Barcode Genesis"
        : "Meet and care for " + primary.optString("name") + " in their illustrated companion portrait");
    dock.addView(companion);
    TextView occupancy = Ui.text(this, "Nursery " + HabitatPolicy.count(all(), "Nursery") + "/4    •    Biome "
        + HabitatPolicy.count(all(), "Biome") + "/4    •    Tap a building to enter", 11, Ui.MUTED);
    occupancy.setGravity(Gravity.CENTER);
    dock.addView(occupancy);
    stage.addView(dock, new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM));
  }

  private void companionHome() {
    if (!repository.healthy()) {
      base("Home", "Your world is protected", "A save needs attention before play can resume.");
      line(repository.error());
      action("Settings & recovery backup", this::settings);
      return;
    }
    ArrayList<JSONObject> all = all();
    JSONObject primary = WorldState.primary(all);
    base("Companion", "The Companion Hearth", "Born from a code. Raised by you.");
    if (primary == null) {
      LinearLayout card = Ui.card(this);
      card.addView(Ui.text(this, "A world waiting to awaken", 23, Ui.INK));
      card.addView(
          Ui.text(
              this,
              "Scan a product barcode to discover your first companion. Each barcode shapes a"
                  + " different body and personality.",
              16,
              Ui.MUTED));
      card.addView(Ui.button(this, "Begin Barcode Genesis", this::genesis));
      root.addView(card);
    } else {
      String id = primary.optString("id");
      TextView name = Ui.text(this, primary.optString("name"), 23, Ui.INK);
      name.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
      root.addView(name);
      root.addView(Ui.text(this, "★ Primary · " + primary.optString("genre") + " · "
          + CodlingLife.stageName(primary.optInt("stage")), 12, Ui.ACCENT));
      scene = new IllustratedSceneView(this, Collections.singletonList(primary), IllustratedPainter.Mode.SINGLE,
          selected -> careAtHome(selected, "Attention"));
      scene.setTag("home-companion");
      scene.setContentDescription(primary.optString("name") + " illustrated companion. Tap gently for attention, or use Care below.");
      int height = Math.max(300, Math.min(420,
          Math.round(getResources().getDisplayMetrics().heightPixels
              / getResources().getDisplayMetrics().density * .52f)));
      root.addView(scene, new LinearLayout.LayoutParams(-1, Ui.dp(this, height)));
      JSONObject needs = primary.optJSONObject("needs");
      root.addView(HabitatUi.status(this, new String[] {"Mood", "Energy", "Satiety"},
          new int[] {primary.optInt("mood", 60), needs == null ? 70 : needs.optInt("energy", 70),
              needs == null ? 70 : needs.optInt("satiety", 70)}));
      LinearLayout controls = Ui.row(this), careTray = Ui.row(this);
      HabitatUi.action(this, controls, "Talk", this::talk)
          .setContentDescription("Talk with " + primary.optString("name"));
      HabitatUi.action(this, controls, "Care", () -> {
        boolean opening = careTray.getVisibility() != View.VISIBLE;
        careTray.setVisibility(opening ? View.VISIBLE : View.GONE);
        if (opening) careTray.post(() -> careTray.requestRectangleOnScreen(
            new Rect(0, 0, careTray.getWidth(), careTray.getHeight()), false));
      });
      HabitatUi.action(this, controls, "Bonds", () -> family(id));
      root.addView(controls);
      line("Your bond · " + CompanionBond.description(primary) + " · " + CompanionBond.trust(primary) + " / 100");
      for (String care : new String[] {"Feed", "Attention", "Rest"})
        HabitatUi.action(this, careTray, care, () -> careAtHome(id, care));
      careTray.setVisibility(View.GONE);
      root.addView(careTray);
    }
    line(
        HabitatPolicy.count(all, "Nursery")
            + " / 4 Nursery     "
            + HabitatPolicy.count(all, "Biome")
            + " / 4 Biome     "
            + HabitatPolicy.count(all, "Sanctuary")
            + " Sanctuary");
    for (JSONObject child : all)
      if (child.has("birthEvent")
          && child.optLong("bornDay") >= System.currentTimeMillis() / CodlingLife.DAY - 7) {
        LinearLayout arrival = Ui.card(this);
        arrival.addView(Ui.text(this, "New arrival: " + child.optString("name"), 20, Ui.GOLD));
        arrival.addView(Ui.text(this, "A new family story began in your Nursery.", 15, Ui.MUTED));
        arrival.addView(Ui.button(this, "Meet the newborn", () -> profile(child.optString("id"))));
        root.addView(arrival);
      }
    if (primary != null) {
      LinearLayout card = Ui.card(this);
      card.addView(Ui.text(this, "Life carries on", 20, Ui.INK));
      card.addView(
          Ui.text(
              this,
              primary.optString("lastSocialEvent", "Your companion is settling in."),
              15,
              Ui.MUTED));
      card.addView(Ui.button(this, "Enter the Living Biome", this::world));
      root.addView(card);
      action("Nursery", () -> collection("Nursery"));
      action("Activity journal", () -> journal(null));
    }
  }

  private void careAtHome(String id, String care) {
    try {
      final String[] response = {""};
      repository.mutate(candidate -> {
        JSONObject resident = FamilyLife.find(candidate, id);
        if (resident == null) throw new IllegalArgumentException("This Codling could not be found.");
        response[0] = CodlingLife.care(resident, care, System.currentTimeMillis());
      });
      companionHome();
      notice(response[0]);
    } catch (Exception e) { error(e); }
  }

  private void artStudio(String id, boolean automatic) {
    startActivityForResult(new Intent(this,ArtStudioActivity.class).putExtra("id",id).putExtra("auto",automatic),ART_STUDIO);
  }

  private void genesis() {
    base("Genesis", "Barcode Genesis", "Different codes. Different lives.");
    line(
        "Use UPC-A (12 digits) or EAN-13 (13 digits). Scan a photo, import one, or type the code."
            + " Add several codes for shared DNA.");
    codeInput = Ui.field(this, "Barcode digits, separated by commas or new lines");
    codeInput.setMinLines(2);
    codeInput.setSingleLine(false);
    codeInput.setInputType(
        android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE);
    codeInput.setText(draftCodes);
    root.addView(codeInput);
    action("Camera barcode photo", this::capture);
    action("Import barcode photo", () -> pick(BARCODE_PHOTO, "Choose a barcode photo"));
    line("Genre");
    genreInput = spinner(GENRES, draftGenre);
    line("Gender presentation");
    genderInput = spinner(new String[] {"Female", "Male"}, draftGender);
    root.addView(message);
    Button generate =
        Ui.button(
            this,
            "Awaken a Codling",
            () -> {
              saveDraft();
              try {
                List<String> codes = new ArrayList<>(BarcodeSession.parse(draftCodes));
                final String[] id = {""};
                repository.mutate(
                    candidate -> {
                      JSONObject c =
                          WorldState.genesis(
                              candidate,
                              codes,
                              draftGenre,
                              draftGender,
                              System.currentTimeMillis());
                      id[0] = c.getString("id");
                    });
                draftCodes = "";
                codeInput = null;
                profile(id[0]);
                if (!prefs().getString("portraitToken", "").isEmpty() && prefs().getBoolean("autoPortrait",true)) artStudio(id[0],true);
              } catch (Exception e) {
                error(e);
              }
            });
    generate.setEnabled(repository.healthy());
    root.addView(generate);
    line(
        "Nursery capacity: "
            + HabitatPolicy.count(all(), "Nursery")
            + " / 4. Your original barcodes and genome remain saved.");
  }

  private Spinner spinner(String[] options, String selected) {
    Spinner s = new Spinner(this);
    s.setMinimumHeight(Ui.dp(this, 48));
    ArrayAdapter<String> adapter =
        new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, options);
    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
    s.setAdapter(adapter);
    s.setSelection(Math.max(0, Arrays.asList(options).indexOf(selected)));
    root.addView(s, new LinearLayout.LayoutParams(-1, Ui.dp(this, 52)));
    return s;
  }

  private void collection(String home) {
    if ("Nursery".equals(home)) { nursery(); return; }
    String target = home == null ? "Collection" : home;
    base(
        target,
        home == null ? "Your Codlings" : home,
        home == null
            ? "Every individual has a story."
            : home.equals("Nursery")
                ? "Four newborn places. First awakening begins in the biome."
                : "An unlimited, peaceful home. Identity and memories stay with each resident.");
    int count = 0;
    if (home == null) action("Visit the portrait atelier", () -> { JSONObject p = WorldState.primary(all()); if (p == null) genesis(); else artStudio(p.optString("id"),false); });
    for (JSONObject c : all())
      if (home == null || home.equals(c.optString("home"))) {
        count++;
        residentCard(c);
      }
    if (count == 0) line("No residents here yet.");
    if ("Nursery".equals(home)) action("Barcode Genesis", this::genesis);
  }

  private void nursery() {
    List<JSONObject> residents = new ArrayList<>();
    for (JSONObject c : all()) if ("Nursery".equals(c.optString("home"))) residents.add(c);
    base("Nursery", "The Nursery", residents.size() + " / 4 nests · A quiet place for new lives.");
    scene = new IllustratedSceneView(this, residents, IllustratedPainter.Mode.NURSERY, selected -> { if (selected.isEmpty()) genesis(); else profile(selected); });
    scene.setTag("nursery-habitat");
    scene.setContentDescription("Four illustrated Nursery places. Tap a companion or an empty place. The four controls below provide the same choices.");
    root.addView(scene, new LinearLayout.LayoutParams(-1, Ui.dp(this, 430)));
    for (int row = 0; row < 2; row++) {
      LinearLayout places = Ui.row(this);
      for (int col = 0; col < 2; col++) {
        int slot = row * 2 + col;
        JSONObject resident = slot < residents.size() ? residents.get(slot) : null;
        String label = resident == null ? "Empty nest\nAwaken a Codling"
            : resident.optString("name") + "\n" + CodlingLife.stageName(resident.optInt("stage"));
        Button nest = HabitatUi.action(this, places, label,
            resident == null ? this::genesis : () -> profile(resident.optString("id")));
        nest.setTag("nursery-place-" + slot);
        nest.setMinHeight(Ui.dp(this, 82));
        nest.setContentDescription("Nursery nest " + (slot + 1) + ": "
            + (resident == null ? "empty. Create a Codling." : resident.optString("name") + ". Open profile."));
      }
      root.addView(places);
    }
    line("Tap a resident to care, talk or move them to the Living Biome for their first awakening.");
    action("Activity journal", () -> journal(null));
  }

  private void residentCard(JSONObject c) {
    LinearLayout card = Ui.card(this);
    IllustratedSceneView portrait = new IllustratedSceneView(this, Collections.singletonList(c), IllustratedPainter.Mode.SINGLE, this::profile,384);
    card.addView(portrait,new LinearLayout.LayoutParams(-1,Ui.dp(this,200)));
    card.addView(
        Ui.text(this, (c.optBoolean("primary") ? "★ " : "") + c.optString("name"), 20, Ui.INK));
    card.addView(
        Ui.text(
            this,
            c.optString("genre")
                + " · "
                + CodlingLife.stageName(c.optInt("stage"))
                + " · "
                + c.optString("home"),
            14,
            Ui.MUTED));
    card.addView(
        Ui.text(
            this,
            CodlingLife.temperament(c) + " · mood " + c.optInt("mood", 60) + " / 100",
            14,
            Ui.ACCENT));
    card.addView(Ui.button(this, "Meet " + c.optString("name"), () -> profile(c.optString("id"))));
    root.addView(card);
  }

  private void world() {
    List<JSONObject> residents = new ArrayList<>();
    for (JSONObject c : all()) if ("Biome".equals(c.optString("home"))) residents.add(c);
    base("World", "Living Biome", "A shared world, with room for four.");
    if (residents.isEmpty()) {
      line("The biome is waiting. Move a resident from the Nursery to give them room to grow.");
      action("Visit the Nursery", () -> collection("Nursery"));
    } else {
      addScene(residents, true, 370);
      line("Tap a companion to visit. Gold marks your Primary; each portrait carries their own personality.");
      for (JSONObject c : residents) residentCard(c);
    }
    line(
        "Residents "
            + residents.size()
            + " / 4. Shared experiences and relationships catch up"
            + " by up to seven days when you return.");
    action("Activity journal", () -> journal(null));
  }

  private void profile(String id) {
    selectedId = id;
    JSONObject c = FamilyLife.find(all(), id);
    if (c == null) {
      home();
      return;
    }
    base(
        "Profile",
        c.optString("name"),
        c.optString("genre") + " · " + c.optString("gender") + " · " + c.optString("home"));
    addScene(Collections.singletonList(c), false, 410);
    action("Portrait atelier", () -> artStudio(id, false));
    line("Your bond · " + CompanionBond.description(c) + " · " + CompanionBond.trust(c) + " / 100");
    line(
        CodlingLife.stageName(c.optInt("stage"))
            + " · Care "
            + c.optInt("care")
            + " · Companion points "
            + c.optInt("companionPoints"));
    JSONObject needs = c.optJSONObject("needs");
    line(
        "Mood "
            + c.optInt("mood", 60)
            + "   Energy "
            + needs.optInt("energy")
            + "   Satiety "
            + needs.optInt("satiety")
            + "   Attention "
            + needs.optInt("attention"));
    line(
        "Temperament: "
            + CodlingLife.temperament(c)
            + ". Interests: "
            + join(c.optJSONArray("interests"), ", ")
            + ".");
    LinearLayout card = Ui.card(this);
    for (String name : CodlingLife.TRAITS)
      card.addView(
          Ui.text(
              this,
              name.substring(0, 1).toUpperCase(Locale.ROOT)
                  + name.substring(1)
                  + "  "
                  + CodlingLife.trait(c, name)
                  + " / 100",
              14,
              Ui.MUTED));
    root.addView(card);
    for (String care : new String[] {"Feed", "Attention", "Rest"})
      action(
          care,
          () -> {
            try {
              final String[] result = {""};
              repository.mutate(
                  all ->
                      result[0] =
                          CodlingLife.care(
                              FamilyLife.find(all, id), care, System.currentTimeMillis()));
              profile(id);
              notice(result[0]);
            } catch (Exception e) {
              error(e);
            }
          });
    action(
        "Offer a photo",
        () -> {
          offeringId = id;
          pick(OFFERING, "Choose a photo offering");
        });
    line(
        c.optBoolean("primary")
            ? "★ Primary companion"
            : "One Primary companion can join your voice conversations and portrait overlay.");
    action(
        c.optBoolean("primary") ? "Open conversation" : "Make Primary",
        () -> {
          try {
            repository.mutate(all -> WorldState.selectPrimary(all, id));
            if (c.optBoolean("primary")) talk();
            else profile(id);
          } catch (Exception e) {
            error(e);
          }
        });
    for (String destination : new String[] {"Biome", "Nursery", "Sanctuary"})
      if (!destination.equals(c.optString("home")))
        action(
            "Move to " + (destination.equals("Biome") ? "Living Biome" : destination),
            () -> {
              try {
                repository.mutate(
                    all -> WorldState.transfer(all, id, destination, System.currentTimeMillis()));
                profile(id);
              } catch (Exception e) {
                error(e);
              }
            });
    if (c.has("pendingBirth"))
      line(
          c.optJSONObject("pendingBirth").optBoolean("blocked")
              ? "A pending birth is waiting safely for a Nursery place."
              : "This Codling is expecting a newborn through an autonomous partnership.");
    action("Relationships & family", () -> family(id));
    action("Memories & activity", () -> journal(id));
    JSONArray evolution = c.optJSONArray("evolutions");
    if (evolution != null && evolution.length() > 0) {
      line("EVOLUTION HISTORY");
      for (int i = 0; i < evolution.length(); i++) {
        JSONObject e = evolution.optJSONObject(i);
        line(
            CodlingLife.stageName(e.optInt("stage"))
                + " · "
                + date(e.optLong("at"))
                + " · "
                + e.optString("path"));
      }
    }
    String photo = c.optString("offeringPath");
    if (!photo.isEmpty()) {
      File imageFile = ImageTools.offeringFile(this, photo);
      if (imageFile != null && imageFile.exists()) {
        ImageView image = new ImageView(this);
        image.setAdjustViewBounds(true);
        image.setImageURI(Uri.fromFile(imageFile));
        image.setContentDescription("Last photo offering: " + c.optString("offeringLabel"));
        root.addView(image, new LinearLayout.LayoutParams(-1, Ui.dp(this, 180)));
      }
    }
    line("Identity " + c.optString("id") + "\nGenome " + c.optString("genome"));
  }

  private void family(String id) {
    selectedId = id;
    List<JSONObject> all = all();
    JSONObject c = FamilyLife.find(all, id);
    if (c == null) {
      collection(null);
      return;
    }
    base("Family", "Life & bonds", c.optString("name"));
    line("Your companionship · " + CompanionBond.description(c) + " · Trust " + CompanionBond.trust(c) + " / 100");
    line("Their relationships grow through shared time, personality and care. Partnerships and new life happen on their own.");
    JSONArray parents = c.optJSONArray("parents");
    line(parents == null || parents.length() == 0 ? "Origin: barcode Genesis." : "Parents:");
    if (parents != null)
      for (int i = 0; i < parents.length(); i++) {
        String parentId = parents.optString(i);
        JSONObject p = FamilyLife.find(all, parentId);
        if (p != null) action(p.optString("name"), () -> profile(parentId));
        else line("Remembered parent " + parentId);
      }
    line("OFFSPRING");
    int children = 0;
    for (JSONObject child : all) {
      JSONArray p = child.optJSONArray("parents");
      if (p != null && (id.equals(p.optString(0)) || id.equals(p.optString(1)))) {
        children++;
        action(child.optString("name"), () -> profile(child.optString("id")));
      }
    }
    if (children == 0) line("No offspring yet.");
    line("RELATIONSHIPS");
    JSONObject links = c.optJSONObject("relationships");
    if (links == null || links.length() == 0)
      line("Relationships develop through daily life with biome neighbors.");
    else {
      Iterator<String> keys = links.keys();
      while (keys.hasNext()) {
        String other = keys.next();
        JSONObject r = links.optJSONObject(other), neighbor = FamilyLife.find(all, other);
        if (r == null) continue;
        LinearLayout card = Ui.card(this);
        if (neighbor != null) card.addView(new IllustratedSceneView(this, Collections.singletonList(neighbor), IllustratedPainter.Mode.SINGLE, this::profile,384), new LinearLayout.LayoutParams(-1,Ui.dp(this,180)));
        card.addView(
            Ui.text(this, neighbor == null ? other : neighbor.optString("name"), 19, Ui.INK));
        card.addView(
            Ui.text(
                this,
                "Friendship "
                    + r.optInt("friendship")
                    + " · Affection "
                    + r.optInt("affection")
                    + " · Rivalry "
                    + r.optInt("rivalry")
                    + "\nCompatibility "
                    + r.optInt("compatibility"),
                14,
                Ui.MUTED));
        JSONArray history = r.optJSONArray("history");
        if (history != null)
          for (int i = Math.max(0, history.length() - 3); i < history.length(); i++)
            card.addView(Ui.text(this, history.optJSONObject(i).optString("text"), 13, Ui.MUTED));
        root.addView(card);
      }
    }
    line(
        "Codlings choose partnerships independently. Close relatives cannot partner. Better care"
            + " improves the chance of offspring; a full Nursery safely holds pending births.");
  }

  private void journal(String id) {
    base(
        "Journal",
        id == null ? "Activity journal" : "Memories & activity",
        "The experiences shaping each individual.");
    List<JSONObject> events = new ArrayList<>();
    for (JSONObject c : all()) {
      if (id != null && !id.equals(c.optString("id"))) continue;
      JSONArray j = c.optJSONArray("journal");
      if (j != null)
        for (int i = 0; i < j.length(); i++) {
          JSONObject e = j.optJSONObject(i);
          try {
            JSONObject copy = new JSONObject(e.toString());
            copy.put("name", c.optString("name"));
            events.add(copy);
          } catch (Exception ignored) {
          }
        }
    }
    events.sort((a, b) -> Long.compare(b.optLong("at"), a.optLong("at")));
    if (events.isEmpty()) line("New experiences will appear here.");
    for (int i = 0; i < Math.min(100, events.size()); i++) {
      JSONObject e = events.get(i);
      LinearLayout card = Ui.card(this);
      card.addView(Ui.text(this, e.optString("name") + " · " + e.optString("type"), 15, Ui.ACCENT));
      card.addView(Ui.text(this, e.optString("text"), 16, Ui.INK));
      card.addView(Ui.text(this, date(e.optLong("at")), 12, Ui.MUTED));
      root.addView(card);
    }
    if (id != null) {
      JSONObject c = FamilyLife.find(all(), id);
      JSONArray m = c == null ? null : c.optJSONArray("memories");
      line("LONG-TERM MEMORIES");
      if (m != null)
        for (int i = m.length() - 1; i >= Math.max(0, m.length() - 30); i--)
          line(m.optJSONObject(i).optString("text"));
    }
  }

  private static String date(long millis) {
    return DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
        .format(new Date(millis));
  }

  private static String join(JSONArray array, String separator) {
    if (array == null) return "";
    List<String> text = new ArrayList<>();
    for (int i = 0; i < array.length(); i++) text.add(array.optString(i));
    return String.join(separator, text);
  }

  private void more() {
    base("More", "Your companion, your way", "Places, permissions and useful controls.");
    action("Nursery", () -> collection("Nursery"));
    action("Sanctuary", () -> collection("Sanctuary"));
    action("Primary conversation", this::talk);
    action("Settings & permissions", this::settings);
    action("Help & tutorial", this::help);
    action("Activity journal", () -> journal(null));
  }

  private SharedPreferences prefs() {
    return getSharedPreferences("settings", MODE_PRIVATE);
  }

  private void toggle(String key, String title, boolean defaultValue) {
    Switch s = new Switch(this);
    s.setText(title);
    s.setTextColor(Ui.INK);
    s.setTextSize(16);
    s.setPadding(0, Ui.dp(this, 12), 0, Ui.dp(this, 12));
    s.setMinHeight(Ui.dp(this, 52));
    s.setChecked(prefs().getBoolean(key, defaultValue));
    s.setOnCheckedChangeListener(
        (b, value) -> {
          if (!prefs().edit().putBoolean(key, value).commit())
            notice("Setting could not be saved.");
        });
    root.addView(s);
  }

  private void settings() {
    base(
        "Settings",
        "Settings & permissions",
        "Every capability is optional and under your control.");
    toggle("voice", "Spoken replies", true);
    toggle("microphone", "Microphone for conversation", false);
    toggle("quiet", "Quiet mode", false);
    toggle("reducedMotion", "Reduce motion in portraits and habitats", false);
    toggle("wallpaperBiome", "Wallpaper shows the whole biome", true);
    action("Portrait atelier & phone artist setup", () -> { JSONObject primary = WorldState.primary(all()); if (primary == null) genesis(); else artStudio(primary.optString("id"),false); });
    line(
        "Microphone access is requested when you tap Listen in conversation. Listening stops when"
            + " conversation leaves the screen. Android speech recognition may use the network.");
    action(
        "Enable Primary overlay",
        () -> {
          if (WorldState.primary(all()) == null) {
            notice("Create a Primary Codling first.");
            return;
          }
          if (!Settings.canDrawOverlays(this)) {
            new AlertDialog.Builder(this)
                .setTitle("Allow an optional companion overlay")
                .setMessage(
                    "Android will open Special access → Appear on top. Allow Kindred, then return"
                        + " here and tap Enable Primary overlay. The overlay includes Talk and"
                        + " Close controls; it never listens in the background.")
                .setPositiveButton(
                    "Open permission",
                    (d, w) ->
                        startActivityForResult(
                            new Intent(
                                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                Uri.parse("package:" + getPackageName())),
                            OVERLAY))
                .setNegativeButton("Cancel", null)
                .show();
          } else {
            try {
              startForegroundService(new Intent(this, CompanionOverlayService.class));
              notice("Primary overlay started.");
            } catch (Exception e) {
              error(e);
            }
          }
        });
    action(
        "Disable overlay",
        () -> {
          stopService(new Intent(this, CompanionOverlayService.class));
          notice("Overlay disabled.");
        });
    toggle("screenAwareness", "Allow accessible screen text while overlay is active", false);
    line(
        "Optional screen awareness reads accessible visible text after you enable Kindred in"
            + " Android Accessibility. Password fields are excluded. Text stays in short-lived"
            + " memory and is only included in a conversation when you ask. No screenshots are"
            + " captured and no buttons are pressed.");
    action(
        "Open Android Accessibility settings",
        () -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
    action(
        "Set living wallpaper",
        () -> {
          try {
            Intent intent = new Intent(android.app.WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER);
            intent.putExtra(
                android.app.WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
                new ComponentName(this, LivingWallpaperService.class));
            startActivity(intent);
          } catch (Exception e) {
            notice("Open Android Wallpaper settings and choose Kindred Living World.");
          }
        });
    line("FREE ON-DEVICE LANGUAGE MODEL");
    toggle("onDeviceAi", "Use Android on-device AI when available", false);
    line(
        "Android AICore can provide real language-model conversation and photo descriptions on"
            + " supported devices. No API key, subscription or inference payment is needed."
            + " Availability is checked on your phone; the emulator does not include AICore.");
    action(
        "Check on-device AI availability",
        () -> {
          notice("Checking Android AICore…");
          io.execute(
              () -> {
                String result = OnDeviceModel.status();
                runOnUiThread(() -> notice(result));
              });
        });
    action(
        "Download free Android model",
        () ->
            new AlertDialog.Builder(this)
                .setTitle("Download through Android AICore?")
                .setMessage(
                    "The free model can be large. Connect to Wi-Fi first. Android decides whether"
                        + " this device supports it. Your Codlings remain usable if the download is"
                        + " unavailable.")
                .setPositiveButton(
                    "Download",
                    (d, w) ->
                        io.execute(
                            () -> {
                              try {
                                OnDeviceModel.download(
                                    result -> runOnUiThread(() -> notice(result)));
                              } catch (Exception | LinkageError e) {
                                runOnUiThread(
                                    () -> notice("Model download is unavailable on this device."));
                              }
                            }))
                .setNegativeButton("Cancel", null)
                .show());
    line("OPTIONAL LOCAL LANGUAGE MODEL");
    line(
        "Default conversation uses clearly labeled local personality dialogue. For a free model you"
            + " already run, enter a private LAN OpenAI-compatible endpoint. No paid or public"
            + " endpoints are accepted. Text conversation context is sent only when configured;"
            + " photos are never sent.");
    EditText endpoint = Ui.field(this, "http://192.168.1.10:1234/v1/chat/completions");
    endpoint.setSingleLine(true);
    endpoint.setText(prefs().getString("localEndpoint", ""));
    root.addView(endpoint);
    EditText model = Ui.field(this, "Model name (optional)");
    model.setSingleLine(true);
    model.setText(prefs().getString("localModel", ""));
    root.addView(model);
    action(
        "Save local model settings",
        () -> {
          try {
            String url = endpoint.getText().toString().trim();
            if (!url.isEmpty()) LocalModel.validate(url);
            if (!prefs()
                .edit()
                .putString("localEndpoint", url)
                .putString("localModel", model.getText().toString().trim())
                .commit()) throw new IOException("Settings write failed");
            notice(
                url.isEmpty()
                    ? "Local model disconnected. Personality dialogue remains available."
                    : "Local model endpoint saved. Availability is checked when you send a"
                        + " message.");
          } catch (Exception e) {
            error(e);
          }
        });
    action(
        "Export backup",
        () -> {
          Intent intent =
              new Intent(Intent.ACTION_CREATE_DOCUMENT)
                  .setType("application/json")
                  .addCategory(Intent.CATEGORY_OPENABLE)
                  .putExtra(Intent.EXTRA_TITLE, "kindred-codlings-backup.json");
          startActivityForResult(intent, EXPORT);
        });
    action(
        "Import backup (merge identities)",
        () -> {
          Intent intent =
              new Intent(Intent.ACTION_OPEN_DOCUMENT)
                  .setType("application/json")
                  .addCategory(Intent.CATEGORY_OPENABLE);
          startActivityForResult(intent, IMPORT);
        });
    action(
        "Export world + painted portraits (ZIP)",
        () -> startActivityForResult(
            new Intent(Intent.ACTION_CREATE_DOCUMENT)
                .setType("application/zip")
                .addCategory(Intent.CATEGORY_OPENABLE)
                .putExtra(Intent.EXTRA_TITLE, "kindred-world-and-portraits.zip"),
            EXPORT_ART));
    action(
        "Import world + painted portraits (ZIP)",
        () -> startActivityForResult(
            new Intent(Intent.ACTION_OPEN_DOCUMENT)
                .setType("application/zip")
                .addCategory(Intent.CATEGORY_OPENABLE),
            IMPORT_ART));
    line("Portable ZIP includes private world history and original painted portrait pixels, but never your local artist token. Existing identities and paintings are kept when importing.");
    line(
        "Backups contain private memories and messages. Keep them private. Import merges without"
            + " replacing existing individuals; excess residents move safely to Sanctuary. Older"
            + " source saves remain untouched during migration. Android Settings lets you revoke"
            + " microphone, overlay and Accessibility at any time.");
    line("Version " + BuildConfig.VERSION_NAME + " · package " + getPackageName());
  }

  private void talk() {
    if (WorldState.primary(all()) == null) {
      notice("Create a Codling first.");
      return;
    }
    startActivity(new Intent(this, ConversationActivity.class));
  }

  private void help() {
    base("Help", "A small guide to new lives", "Start with a barcode. Let the story develop.");
    for (String tip :
        new String[] {
          "1. Genesis: photograph a barcode or import an image, then choose a genre and gender."
              + " Manual codes work too. More scans can be combined before awakening.",
          "2. Nursery: every new Codling starts here. There are four places. Move a newborn to the"
              + " Living Biome for its first evolution.",
          "3. Living Biome: four illustrated companions share experiences and form relationships."
              + " Tap a resident to feed, give attention or offer rest from their profile.",
          "4. Personality and care: genes seed traits and preferences. Care changes needs and mood."
              + " Eight care experiences unlock the next stage; further growth needs sustained care"
              + " and memories.",
          "5. Social life: daily experiences develop friendship, affection and rivalry. Compatible,"
              + " unrelated adults may choose a partnership and later have an inherited newborn."
              + " You cannot force breeding. A full Nursery safely holds a pending birth.",
          "6. Primary: choose one companion for voice or text conversation. Android supplies speech"
              + " services when installed. Default local dialogue is a personality simulation, not"
              + " an LLM. A local model is optional.",
          "7. Offerings: pick your own photo and describe it. The Codling reacts to your label and"
              + " its saved preferences. Photo description is optional when Android on-device AI is"
              + " available; otherwise you describe the photo yourself.",
          "8. Overlay and wallpaper: enable them from Settings. The overlay has its own Talk and"
              + " Close buttons. Wallpaper pauses when hidden. Neither uses a background camera or"
              + " microphone.",
          "9. Backups and updates: export memories before moving phones. Install future stable-key"
              + " APKs over this one. Never uninstall or clear data when recovering a save.",
          "10. Offline life: up to seven days catch up when you return. The app does not run an"
              + " always-on simulation worker on your phone. Android may stop an overlay to"
              + " conserve battery."
        }) line(tip);
  }

  private void pick(int request, String title) {
    Intent intent =
        new Intent(Intent.ACTION_OPEN_DOCUMENT)
            .setType("image/*")
            .addCategory(Intent.CATEGORY_OPENABLE);
    try {
      startActivityForResult(Intent.createChooser(intent, title), request);
    } catch (Exception e) {
      notice("No image picker is available. You can still enter barcode digits.");
    }
  }

  private void capture() {
    saveDraft();
    try {
      File dir = new File(getCacheDir(), "barcode-camera");
      if (!dir.exists() && !dir.mkdirs()) throw new IOException("Camera cache unavailable");
      pendingCamera = File.createTempFile("scan-", ".jpg", dir);
      Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".barcodefiles", pendingCamera);
      Intent intent =
          new Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE)
              .putExtra(android.provider.MediaStore.EXTRA_OUTPUT, uri)
              .addFlags(
                  Intent.FLAG_GRANT_WRITE_URI_PERMISSION | Intent.FLAG_GRANT_READ_URI_PERMISSION);
      intent.setClipData(ClipData.newRawUri("Barcode capture", uri));
      startActivityForResult(intent, CAMERA);
    } catch (Exception e) {
      clearCapture();
      notice("Camera could not open. Try importing a barcode photo or typing its digits.");
    }
  }

  private void clearCapture() {
    if (pendingCamera != null) pendingCamera.delete();
    pendingCamera = null;
  }

  @Override
  protected void onActivityResult(int request, int result, Intent data) {
    super.onActivityResult(request, result, data);
    if (request == ART_STUDIO) { if (result == RESULT_OK) show(page); return; }
    if (result != RESULT_OK) {
      if (request == CAMERA) clearCapture();
      return;
    }
    Uri uri =
        request == CAMERA
            ? (pendingCamera == null
                ? null
                : FileProvider.getUriForFile(
                    this, getPackageName() + ".barcodefiles", pendingCamera))
            : (data == null ? null : data.getData());
    if (uri == null) return;
    if (request == CAMERA || request == BARCODE_PHOTO) {
      saveDraft();
      notice("Reading the barcode photo…");
      io.execute(
          () -> {
            String code = null;
            try {
              Bitmap image = ImageTools.read(this, uri, 2400);
              try {
                int w = image.getWidth(), h = image.getHeight();
                int[] pixels = new int[w * h];
                image.getPixels(pixels, 0, w, 0, 0, w, h);
                code = BarcodeDecoder.decode(w, h, pixels);
              } finally {
                image.recycle();
              }
            } catch (Exception ignored) {
            }
            if (request == CAMERA) clearCapture();
            String scanned = code;
            runOnUiThread(
                () -> {
                  if (isDestroyed()) return;
                  if (scanned == null) {
                    notice(
                        "Barcode not detected. Use a clear, well-lit image, or type its digits.");
                    return;
                  }
                  try {
                    draftCodes = BarcodeSession.append(draftCodes, scanned);
                    if (codeInput != null) codeInput.setText(draftCodes);
                    notice("Scanned " + scanned + ". Add another barcode or awaken your Codling.");
                  } catch (Exception e) {
                    error(e);
                  }
                });
          });
    } else if (request == OFFERING) describeOffering(uri, offeringId);
    else if (request == EXPORT) {
      String snapshot = repository.export();
      io.execute(
          () -> {
            try (OutputStream out = getContentResolver().openOutputStream(uri, "wt")) {
              if (out == null) throw new IOException();
              out.write(snapshot.getBytes(StandardCharsets.UTF_8));
              runOnUiThread(() -> notice("Backup exported."));
            } catch (Exception e) {
              runOnUiThread(() -> notice("Backup could not be exported."));
            }
          });
    } else if (request == EXPORT_ART) {
      io.execute(() -> {
        try (OutputStream out = getContentResolver().openOutputStream(uri, "wt")) {
          if (out == null) throw new IOException("Cannot create ZIP");
          PortraitBackup.exportTo(this, repository, out);
          runOnUiThread(() -> notice("World and portrait artwork exported."));
        } catch (Exception e) {
          runOnUiThread(() -> notice("Portrait ZIP export failed. Existing saves are safe."));
        }
      });
    } else if (request == IMPORT_ART) {
      io.execute(() -> {
        try (InputStream in = getContentResolver().openInputStream(uri)) {
          if (in == null) throw new IOException("Cannot open ZIP");
          int restored = PortraitBackup.importFrom(this, repository, in);
          runOnUiThread(() -> {
            home();
            notice("World merged; " + restored + " missing portraits restored. Existing art preserved.");
          });
        } catch (Exception e) {
          runOnUiThread(() -> notice("Portrait ZIP import failed. Existing data was not erased."));
        }
      });
    } else if (request == IMPORT)
      io.execute(
          () -> {
            try (InputStream in = getContentResolver().openInputStream(uri)) {
              if (in == null) throw new IOException();
              ByteArrayOutputStream bytes = new ByteArrayOutputStream();
              byte[] buffer = new byte[8192];
              int n;
              while ((n = in.read(buffer)) != -1) {
                if (bytes.size() + n > 8_000_000) throw new IOException("Backup is too large");
                bytes.write(buffer, 0, n);
              }
              repository.importSnapshot(bytes.toString(StandardCharsets.UTF_8.name()));
              runOnUiThread(
                  () -> {
                    home();
                    notice("Backup merged. Existing identities and memories were preserved.");
                  });
            } catch (Exception e) {
              runOnUiThread(() -> notice("Import failed. Your current world was preserved."));
            }
          });
  }

  private void describeOffering(Uri uri, String id) {
    LinearLayout panel = Ui.column(this);
    panel.setPadding(Ui.dp(this, 20), 0, Ui.dp(this, 20), 0);
    panel.addView(
        Ui.text(
            this,
            "Describe what is in this photo. Your Codling reacts to this description; automatic"
                + " image recognition is not enabled. The photo remains private on your phone.",
            16,
            Ui.MUTED));
    EditText label = Ui.field(this, "For example: pizza, a forest, a painting");
    panel.addView(label);
    if (prefs().getBoolean("onDeviceAi", false)) {
      TextView recognition =
          Ui.text(
              this,
              "Optional: ask the on-device model for a description, then check its suggestion"
                  + " before offering.",
              13,
              Ui.MUTED);
      panel.addView(recognition);
      panel.addView(
          Ui.button(
              this,
              "Suggest description on device",
              () -> {
                recognition.setText("Checking the photo on your device…");
                io.execute(
                    () -> {
                      Bitmap image = null;
                      try {
                        image = ImageTools.read(this, uri, 768);
                        String description = OnDeviceModel.describe(image);
                        runOnUiThread(
                            () -> {
                              if (!isDestroyed()) {
                                label.setText(OfflineConversation.shorten(description, 80));
                                recognition.setText(
                                    "On-device suggestion. Verify or edit it before offering.");
                              }
                            });
                      } catch (Exception | LinkageError e) {
                        runOnUiThread(
                            () ->
                                recognition.setText(
                                    "Image understanding is unavailable. Please describe the photo"
                                        + " yourself."));
                      } finally {
                        if (image != null) image.recycle();
                      }
                    });
              }));
    }
    AlertDialog dialog =
        new AlertDialog.Builder(this)
            .setTitle("Offer a photo")
            .setView(panel)
            .setPositiveButton("Offer", null)
            .setNegativeButton("Cancel", null)
            .create();
    dialog.setOnShowListener(
        d ->
            dialog
                .getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(
                    v -> {
                      String subject = label.getText().toString().trim();
                      if (subject.isEmpty() || subject.length() > 80) {
                        label.setError("Use 1–80 characters");
                        return;
                      }
                      dialog.dismiss();
                      io.execute(
                          () -> {
                            File photo = null;
                            try {
                              photo = ImageTools.keepOffering(this, uri);
                              String filename = photo.getName();
                              final String[] reply = {""}, old = {""};
                              repository.mutate(
                                  all -> {
                                    JSONObject c = FamilyLife.find(all, id);
                                    if (c == null) throw new IOException("Codling unavailable");
                                    old[0] = c.optString("offeringPath");
                                    reply[0] =
                                        CodlingLife.offer(c, subject, System.currentTimeMillis());
                                    c.put("offeringPath", filename).put("offeringLabel", subject);
                                  });
                              if (!old[0].isEmpty()) {
                                File oldPhoto = ImageTools.offeringFile(this, old[0]);
                                if (oldPhoto != null) oldPhoto.delete();
                              }
                              runOnUiThread(
                                  () -> {
                                    if (!isDestroyed()) {
                                      profile(id);
                                      notice(reply[0]);
                                    }
                                  });
                            } catch (Exception e) {
                              if (photo != null) photo.delete();
                              runOnUiThread(
                                  () ->
                                      notice(
                                          "The offering could not be saved. Existing memories were"
                                              + " preserved."));
                            }
                          });
                    }));
    dialog.show();
  }
}
