package com.kindred.codlings;

import org.json.*;
import java.util.Locale;

/** Versioned, deterministic illustration identity. Never reads private conversations or memories. */
public final class CodlingArtBrief {
  public static final int VERSION = 1;
  public final String genome, prompt, negative, digest;
  public final long seed;
  public CodlingArtBrief(JSONObject c) {
    genome = c.optString("genome").toLowerCase(Locale.ROOT);
    if (!genome.matches("[a-f0-9]{64}")) throw new IllegalArgumentException("A saved Codling genome is required.");
    seed = Long.parseLong(CodlingLife.digest(genome).substring(0, 8), 16) & 0x7fffffffL;
    String genre = c.optString("genre", "Fantasy"), gender = c.optString("gender", "Female");
    String[] forms;
    switch (genre) {
      case "Robotic": forms = new String[]{"sentient clockwork guardian", "elegant biomechanical android", "four-legged mechanical familiar", "winged crystalline automaton"}; break;
      case "Sci-Fi": forms = new String[]{"alien explorer", "armored starfarer", "bioluminescent alien beast", "cybernetic companion"}; break;
      case "Demonic": forms = new String[]{"horned infernal guardian", "winged shadow creature", "obsidian-scaled drake", "ember wolf spirit"}; break;
      case "Angelic": forms = new String[]{"feather-winged celestial guardian", "radiant gryphon", "luminous spirit stag", "armored sky sentinel"}; break;
      case "Horror": forms = new String[]{"haunted woodland guardian", "gothic revenant", "ancient shadow beast", "moth-winged night spirit"}; break;
      case "Western": forms = new String[]{"frontier wanderer", "desert spirit guardian", "armored coyote companion", "mysterious trail rider"}; break;
      case "Post-Apocalyptic": forms = new String[]{"wasteland survivor", "mutated armored beast", "reclaimed-machine guardian", "desert scavenger companion"}; break;
      case "Steampunk": forms = new String[]{"brass-armored inventor", "clockwork gryphon", "goggle-wearing sky explorer", "ornate mechanical fox"}; break;
      case "Tactical": forms = new String[]{"armored field scout", "reconnaissance companion beast", "veteran expedition guardian", "stealth sentinel"}; break;
      case "Superhero": forms = new String[]{"original masked guardian", "powerful beast hero", "cosmic protector", "elemental champion"}; break;
      case "Modern": forms = new String[]{"urban fantasy companion", "mysterious city wanderer", "contemporary spirit guardian", "intelligent enchanted animal"}; break;
      default: forms = new String[]{"horned forest guardian", "ancient woodland drake", "armored great wolf spirit", "elven nature wanderer"};
    }
    int hue = Genome.trait(genome, 1, 256) * 360 / 256;
    String color = new String[]{"warm copper", "golden ochre", "moss green", "jade green", "turquoise", "deep blue", "violet", "crimson"}[Math.min(7, hue / 45)];
    String outfit = new String[]{"layered violet and aged brass", "deep teal and engraved silver", "burgundy and dark bronze", "ivory and weathered gold", "midnight blue and copper", "forest green and leather"}[Genome.trait(genome, 27, 6)];
    String expression = new String[]{"thoughtful and quietly observant", "curious and alert", "warm and affectionate", "proud and independent", "bold and protective", "gentle and sensitive"}[Genome.trait(genome, 16, 6)];
    prompt = "One original " + gender.toLowerCase(Locale.ROOT) + " " + forms[Genome.trait(genome, 13, forms.length)]
        + ", " + genre.toLowerCase(Locale.ROOT) + " genre. Distinctive " + color + " skin, scales, fur or shell as appropriate to the creature, "
        + outfit + " accessories fitted to the species, " + expression + " expression. "
        + "Character traits: " + (Genome.trait(genome, 5, 4) == 0 ? "smooth crown, no horns" : "distinctive curved horns or a species-appropriate crest")
        + ", " + (Genome.trait(genome, 15, 5) == 0 ? "wings" : "strong readable silhouette") + ", "
        + (Genome.trait(genome, 9, 2) == 1 ? "a graceful tail" : "carefully detailed hands, paws or feet") + ". "
        + "Premium richly detailed painted fantasy game character portrait, believable anatomy, exquisite face and eyes, layered tactile clothing and materials, fine engraving and embroidery, cinematic soft light, atmospheric habitat matching the genre, mature thoughtful design, nonsexual, fully clothed where humanoid, not a toy or cartoon. "
        + "One subject, full figure with head, appendages and feet inside frame, balanced three-quarter pose, vertical two-to-three composition, no text, no UI, no watermark, no border. Original Kindred Codling, no existing franchise characters.";
    negative = "text, letters, watermark, logo, UI, extra people, duplicate body, cropped head, cropped feet, missing limbs, deformed hands, low poly, plastic toy, flat vector, blurry, nude, sexualized";
    digest = CodlingLife.digest("kindred-art-v" + VERSION + "|" + genome + "|" + gender + "|" + genre + "|" + prompt);
  }
  public JSONObject request(String model) throws JSONException {
    JSONObject body = new JSONObject().put("prompt", prompt).put("negative_prompt", negative)
        .put("seed", seed).put("width", 768).put("height", 1152).put("batch_size", 1).put("n_iter", 1);
    if (model != null && !model.trim().isEmpty()) body.put("override_settings", new JSONObject().put("sd_model_checkpoint", model.trim()));
    return body;
  }
}
