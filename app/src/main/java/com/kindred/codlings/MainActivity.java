package com.kindred.codlings;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

public final class MainActivity extends Activity {
    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(48, 64, 48, 32);
        root.setBackgroundColor(Color.rgb(20, 24, 35));
        TextView title = new TextView(this);
        title.setText("KINDRED: CODLINGS");
        title.setTextSize(28);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER_HORIZONTAL);
        root.addView(title);
        TextView subtitle = new TextView(this);
        subtitle.setText("Born from a code. Raised by you.\n\nFoundation preview — barcode genesis and living biomes are coming next.");
        subtitle.setTextColor(Color.rgb(195, 215, 225));
        subtitle.setTextSize(17);
        subtitle.setPadding(0, 40, 0, 0);
        root.addView(subtitle);
        setContentView(root);
    }
}
