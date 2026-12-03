package com.kindred.codlings;

import static org.junit.Assert.*;
import com.sun.net.httpserver.HttpServer;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.io.*;
import org.json.*;
import org.junit.Test;

public class PortraitGeneratorTest {
  private CodlingArtBrief brief() throws Exception {
    return new CodlingArtBrief(WorldState.genesis(new ArrayList<>(),Collections.singletonList("036000291452"),"Fantasy","Female",1000));
  }
  @Test public void artistAddressIsLiteralSamePhoneOnly() throws Exception {
    for(String address:new String[]{"http://127.0.0.1:8820","http://[::1]:8820/"})assertNotNull(PortraitGenerator.validate(address,"/sdapi/v1/txt2img"));
    for(String address:new String[]{"https://example.org","http://localhost:8820","http://192.168.1.2:8820","http://127.0.0.1.evil.org","http://secret@127.0.0.1:8820","http://127.0.0.1:8820/?key=secret","http://127.0.0.1:8820/#secret","file:///tmp","http://127.0.0.1:0"})
      try{PortraitGenerator.validate(address,"/sdapi/v1/txt2img");fail(address);}catch(Exception expected){}
  }
  @Test public void bearerAndBarcodeRequestReachOnlyLocalArtist() throws Exception {
    HttpServer server=HttpServer.create(new InetSocketAddress("127.0.0.1",0),0);AtomicReference<JSONObject> body=new AtomicReference<>();AtomicReference<String> auth=new AtomicReference<>();
    byte[] png=new byte[24];png[0]=(byte)137;png[1]=80;png[2]=78;png[3]=71;
    server.createContext("/sdapi/v1/txt2img",request->{
      auth.set(request.getRequestHeaders().getFirst("Authorization"));
      try{body.set(new JSONObject(new String(request.getRequestBody().readAllBytes(),StandardCharsets.UTF_8)));}
      catch(Exception e){throw new IOException(e);}
      byte[] reply=("{\"images\":[\""+Base64.getEncoder().encodeToString(png)+"\"],\"info\":\"protocol fixture\"}").getBytes(StandardCharsets.UTF_8);
      request.sendResponseHeaders(200,reply.length);request.getResponseBody().write(reply);request.close();
    });server.start();
    try{CodlingArtBrief art=brief();PortraitGenerator.Result result=new PortraitGenerator().generate("http://127.0.0.1:"+server.getAddress().getPort(),"only-fixture","",art);
      assertEquals("Bearer only-fixture",auth.get());assertEquals(art.prompt,body.get().getString("prompt"));assertEquals(art.seed,body.get().getLong("seed"));assertArrayEquals(png,result.png);
    }finally{server.stop(0);}
  }
  @Test public void redirectsAuthBusyAndMalformedResponsesDoNotBecomePortraits() throws Exception {
    for(int code:new int[]{302,401,403,409,200}){
      HttpServer server=HttpServer.create(new InetSocketAddress("127.0.0.1",0),0);
      server.createContext("/sdapi/v1/txt2img",request->{byte[] reply="{\"images\":[\"bm90IGEgcG5n\"]}".getBytes(StandardCharsets.UTF_8);request.getResponseHeaders().add("Location","https://example.org/paid");request.sendResponseHeaders(code,reply.length);request.getResponseBody().write(reply);request.close();});server.start();
      try{new PortraitGenerator().generate("http://127.0.0.1:"+server.getAddress().getPort(),"fixture","",brief());fail("HTTP "+code);}catch(IOException expected){}finally{server.stop(0);}
    }
  }
  @Test public void cancelledWorkNeverConnects() throws Exception {
    PortraitGenerator artist=new PortraitGenerator();artist.cancel();assertTrue(artist.cancelled());
    try{artist.generate(PortraitGenerator.DEFAULT_BASE,"fixture","",brief());fail();}catch(InterruptedIOException expected){}
  }
}
