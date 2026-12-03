package com.kindred.codlings;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.concurrent.atomic.AtomicBoolean;
import org.json.*;

/** Public A1111 wire protocol, verified against Nightmare Mobile's local API. No embedded server code. */
public final class PortraitGenerator {
  public static final String DEFAULT_BASE = "http://127.0.0.1:8820";
  private final AtomicBoolean cancelled = new AtomicBoolean();
  private volatile HttpURLConnection active;
  public static URL validate(String base, String path) throws Exception {
    URL u = new URL(base);
    if (!"http".equals(u.getProtocol()) || !("127.0.0.1".equals(u.getHost()) || "[::1]".equals(u.getHost()) || "::1".equals(u.getHost()))
        || u.getUserInfo() != null || u.getQuery() != null || u.getRef() != null
        || !(u.getPath().isEmpty() || "/".equals(u.getPath())) || u.getPort() == 0)
      throw new IllegalArgumentException("Use only this phone's local artist address, such as http://127.0.0.1:8820");
    return new URL(u.getProtocol(), u.getHost(), u.getPort(), path);
  }
  public void cancel() { cancelled.set(true); HttpURLConnection c = active; if (c != null) c.disconnect(); }
  public boolean cancelled() { return cancelled.get(); }
  private String exchange(String base, String path, String token, JSONObject body) throws Exception {
    if (cancelled()) throw new InterruptedIOException("Portrait request stopped");
    if (token == null || token.trim().isEmpty() || token.indexOf('\n') >= 0 || token.indexOf('\r') >= 0)
      throw new IllegalArgumentException("Copy the local artist token from Nightmare into Kindred's portrait setup.");
    HttpURLConnection c = (HttpURLConnection)validate(base, path).openConnection(Proxy.NO_PROXY);
    active = c;
    try {
      c.setInstanceFollowRedirects(false); c.setConnectTimeout(7000); c.setReadTimeout(body == null ? 12000 : 900000);
      c.setRequestProperty("Authorization", "Bearer " + token.trim());
      if (body != null) {
        c.setRequestMethod("POST"); c.setRequestProperty("Content-Type", "application/json"); c.setDoOutput(true);
        byte[] request = body.toString().getBytes(StandardCharsets.UTF_8); c.setFixedLengthStreamingMode(request.length);
        try (OutputStream out = c.getOutputStream()) { out.write(request); }
      }
      int code = c.getResponseCode();
      if (code == 401 || code == 403) throw new IOException("The phone artist token was refused. Copy the current token in Portrait setup.");
      if (code == 409) throw new IOException("The phone artist is busy or has no image model loaded. Open Nightmare, select a model and try again.");
      if (code != 200) throw new IOException("Phone artist unavailable (HTTP " + code + "). Check Nightmare's local API and installed image model.");
      ByteArrayOutputStream bytes = new ByteArrayOutputStream();
      try (InputStream in = c.getInputStream()) {
        byte[] buffer = new byte[16384]; int n;
        while ((n = in.read(buffer)) != -1) {
          if (cancelled()) throw new InterruptedIOException("Portrait request stopped");
          if (bytes.size() + n > 24 * 1024 * 1024) throw new IOException("Portrait response is too large");
          bytes.write(buffer, 0, n);
        }
      }
      return bytes.toString(StandardCharsets.UTF_8.name());
    } finally { active = null; c.disconnect(); }
  }
  public JSONArray models(String base, String token) throws Exception { return new JSONArray(exchange(base, "/sdapi/v1/sd-models", token, null)); }
  public Result generate(String base, String token, String model, CodlingArtBrief brief) throws Exception {
    JSONObject reply = new JSONObject(exchange(base, "/sdapi/v1/txt2img", token, brief.request(model)));
    JSONArray images = reply.optJSONArray("images");
    if (images == null || images.length() == 0) throw new IOException("The artist returned no portrait. Your Codling and previous artwork are safe.");
    String encoded = images.getString(0);
    if (encoded.startsWith("data:")) encoded = encoded.substring(encoded.indexOf(',') + 1);
    byte[] png = Base64.getMimeDecoder().decode(encoded);
    if (png.length < 24 || png[0] != (byte)137 || png[1] != 80 || png[2] != 78 || png[3] != 71)
      throw new IOException("The artist did not return a valid PNG portrait");
    if (cancelled()) throw new InterruptedIOException("Portrait request stopped");
    return new Result(png, reply.optString("info", ""));
  }
  public static final class Result {
    public final byte[] png; public final String info;
    public Result(byte[] png, String info) { this.png = png; this.info = info; }
  }
}
