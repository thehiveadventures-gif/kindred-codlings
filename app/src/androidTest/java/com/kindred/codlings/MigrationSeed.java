package com.kindred.codlings;

import android.app.*;
import android.content.*;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import org.json.*;

/**
 * Drives the previously shipped UI, then records the individual for an install-over migration test.
 */
public final class MigrationSeed extends Instrumentation {
  @Override
  public void onCreate(Bundle args) {
    super.onCreate(args);
    start();
  }

  @Override
  public void onStart() {
    new Thread(
            () -> {
              Bundle result = new Bundle();
              try {
                Activity activity =
                    startActivitySync(
                        new Intent(getTargetContext(), MainActivity.class)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
                waitForIdleSync();
                click(activity, "Create a Codling");
                Thread.sleep(1000);
                runOnMainSync(
                    () -> firstInput(activity.getWindow().getDecorView()).setText("036000291452"));
                click(activity, "Generate Codling");
                Thread.sleep(1500);
                click(activity, "Offer care");
                Thread.sleep(500);
                click(activity, "Move to Living Biome");
                Thread.sleep(1000);
                String raw =
                    getTargetContext()
                        .getSharedPreferences("MainActivity", Context.MODE_PRIVATE)
                        .getString("codlings-v2", "");
                JSONObject saved = new JSONObject(raw).getJSONArray("codlings").getJSONObject(0);
                if (saved.optInt("care") != 1
                    || saved.optInt("stage") != 1
                    || !"Biome".equals(saved.optString("home")))
                  throw new AssertionError("Legacy gameplay did not persist");
                getTargetContext()
                    .getSharedPreferences("migration-expectations", Context.MODE_PRIVATE)
                    .edit()
                    .putString("id", saved.getString("id"))
                    .putString("genome", saved.getString("genome"))
                    .putString("snapshot", raw)
                    .commit();
                result.putString(
                    "stream",
                    "PASS legacy UI barcode Genesis, care, biome transfer and persisted identity: "
                        + saved.getString("id")
                        + "\n");
                finish(Activity.RESULT_OK, result);
              } catch (Throwable e) {
                result.putString(
                    "stream", "FAIL " + e + "\n" + android.util.Log.getStackTraceString(e));
                finish(Activity.RESULT_CANCELED, result);
              }
            },
            "migration-test")
        .start();
  }

  private void click(Activity activity, String text) {
    runOnMainSync(
        () -> {
          TextView found = find(activity.getWindow().getDecorView(), text);
          if (found == null) throw new AssertionError("Missing control: " + text);
          found.performClick();
        });
    waitForIdleSync();
  }

  private static TextView find(View view, String text) {
    if (view instanceof TextView && text.equals(((TextView) view).getText().toString()))
      return (TextView) view;
    if (view instanceof ViewGroup)
      for (int i = 0; i < ((ViewGroup) view).getChildCount(); i++) {
        TextView child = find(((ViewGroup) view).getChildAt(i), text);
        if (child != null) return child;
      }
    return null;
  }

  private static EditText firstInput(View view) {
    if (view instanceof EditText) return (EditText) view;
    if (view instanceof ViewGroup)
      for (int i = 0; i < ((ViewGroup) view).getChildCount(); i++) {
        EditText child = firstInput(((ViewGroup) view).getChildAt(i));
        if (child != null) return child;
      }
    return null;
  }
}
