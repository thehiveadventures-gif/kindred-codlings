package com.kindred.codlings;

import static org.junit.Assert.*;
import java.util.*;
import org.json.*;
import org.junit.Test;

public class IllustratedCompanionTest {
  private JSONObject subject() throws Exception {
    return WorldState.genesis(new ArrayList<>(),Collections.singletonList("036000291452"),"Fantasy","Female",100*CodlingLife.DAY);
  }
  @Test public void artIdentitySurvivesCareConversationAndJsonRoundtrip() throws Exception {
    JSONObject c=subject();CodlingArtBrief original=new CodlingArtBrief(c);
    CodlingLife.care(c,"Attention",1000);OfflineConversation.saveTurn(c,"private astronomy memory","I remember","local",1001);
    CodlingArtBrief after=new CodlingArtBrief(new JSONObject(c.toString()));
    assertEquals(original.digest,after.digest);assertEquals(original.prompt,after.prompt);assertEquals(original.seed,after.seed);
    assertFalse(after.request("").toString().contains("astronomy"));
    assertFalse(after.request("").has("steps")); // Use installed model defaults.
    assertEquals(1,after.request("").getInt("batch_size"));
  }
  @Test public void entireGenomeAndSavedGenderAndGenreAffectArtIdentity() throws Exception {
    JSONObject c=subject();CodlingArtBrief first=new CodlingArtBrief(c);
    String gene=c.getString("genome");c.put("genome",gene.substring(0,63)+(gene.endsWith("a")?"b":"a"));
    CodlingArtBrief changed=new CodlingArtBrief(c);assertNotEquals(first.digest,changed.digest);assertNotEquals(first.seed,changed.seed);
    c.put("gender","Male");assertTrue(new CodlingArtBrief(c).prompt.contains("male"));assertNotEquals(changed.digest,new CodlingArtBrief(c).digest);
    c.put("genre","Robotic");assertTrue(new CodlingArtBrief(c).prompt.contains("robotic genre"));
    assertEquals("installed-model",new CodlingArtBrief(c).request("installed-model").getJSONObject("override_settings").getString("sd_model_checkpoint"));
  }
  @Test public void legacyBondIsReadOnlyUntilARealSharedMoment() throws Exception {
    JSONObject c=subject();c.put("care",4);String before=c.toString();assertEquals(8,CompanionBond.trust(c));assertEquals(before,c.toString());
    CompanionBond.share(c,"Attention",1000);assertEquals(11,CompanionBond.trust(c));assertEquals(1,c.getJSONObject("playerBond").getInt("moments"));
    for(int i=0;i<100;i++)CompanionBond.share(c,"Conversation",1001+i);
    assertEquals(100,CompanionBond.trust(c));assertEquals(101,c.getJSONObject("playerBond").getInt("moments"));
  }
  @Test public void bondsAreIndividualAndFailedSaveDoesNotPublishThem() throws Exception {
    ArrayList<JSONObject> live=new ArrayList<>();JSONObject c=subject();live.add(c);String before=c.toString();
    try {CodlingTransaction.commit(live,list->CompanionBond.share(list.get(0),"Offering",1000),list->{throw new IllegalStateException("disk full");});fail();}
    catch(IllegalStateException expected){}
    assertEquals(before,live.get(0).toString());assertFalse(c.has("playerBond"));
    JSONObject second=subject();CompanionBond.share(second,"Rest",1000);assertFalse(c.has("playerBond"));assertEquals(1,CompanionBond.trust(second));
  }
}
