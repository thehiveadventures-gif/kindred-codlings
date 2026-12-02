package com.kindred.codlings;

import android.app.Activity;
import android.os.Bundle;
import android.widget.*;

/** Original art is available offline, alongside rather than in place of the 3D companion. */
public final class IllustrationActivity extends Activity {
  @Override public void onCreate(Bundle state) {
    super.onCreate(state);
    LinearLayout root = Ui.column(this);
    root.setBackgroundColor(Ui.BG);
    setContentView(root);
    Ui.insets(this, root);
    root.addView(VillageArt.banner(this, "Collection", "Nox-B171", "Original illustrated portrait study"));
    ImageView art = new ImageView(this);
    art.setTag("illustration-full");
    art.setImageBitmap(CharacterArt.bitmap(this));
    art.setScaleType(ImageView.ScaleType.FIT_CENTER);
    art.setContentDescription("Nox-B171 portrait study: a thoughtful green guardian with golden horns, long dark braids, engraved black shoulder armor and layered violet garments in a forest glade.");
    root.addView(art, new LinearLayout.LayoutParams(-1, 0, 1));
    TextView note = Ui.text(this, "Illustration alongside real 3D. A reviewed Nox study; new Codlings do not yet receive automatic AI portraits.", 12, Ui.MUTED);
    note.setPadding(Ui.dp(this, 14), Ui.dp(this, 4), Ui.dp(this, 14), Ui.dp(this, 4));
    root.addView(note);
    root.addView(Ui.button(this, "Return to your world", this::finish));
  }
}
