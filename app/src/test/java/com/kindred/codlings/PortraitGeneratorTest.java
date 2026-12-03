package com.kindred.codlings;

import static org.junit.Assert.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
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
    byte[] png=new byte[24];png[0]=(byte)137;png[1]=80;png[2]=78;png[3]=71;
    String response=new JSONObject().put("images",new JSONArray().put(Base64.getEncoder().encodeToString(png))).put("info","protocol fixture").toString();
    try(ArtistFixture server=new ArtistFixture(200,response)){
      CodlingArtBrief art=brief();PortraitGenerator.Result result=new PortraitGenerator().generate(server.base(),"only-fixture","",art);
      server.thread.join(3000);assertNull(server.error);assertEquals("Bearer only-fixture",server.authorization);
      assertEquals("POST /sdapi/v1/txt2img HTTP/1.1",server.first);
      assertEquals(art.prompt,server.body.getString("prompt"));assertEquals(art.seed,server.body.getLong("seed"));assertArrayEquals(png,result.png);
    }
  }
  @Test public void redirectsAuthBusyAndMalformedResponsesDoNotBecomePortraits() throws Exception {
    for(int code:new int[]{302,401,403,409,200})try(ArtistFixture server=new ArtistFixture(code,"{\"images\":[\"bm90IGEgcG5n\"]}")){
      try{new PortraitGenerator().generate(server.base(),"fixture","",brief());fail("HTTP "+code);}catch(IOException expected){}
    }
  }
  @Test public void cancelledWorkNeverConnects() throws Exception {
    PortraitGenerator artist=new PortraitGenerator();artist.cancel();assertTrue(artist.cancelled());
    try{artist.generate(PortraitGenerator.DEFAULT_BASE,"fixture","",brief());fail();}catch(InterruptedIOException expected){}
  }
  /** Standard sockets work with Android's Java bootclasspath as well as desktop JUnit. */
  private static final class ArtistFixture implements AutoCloseable {
    final ServerSocket server;final Thread thread;volatile Throwable error;volatile JSONObject body;volatile String first,authorization;
    ArtistFixture(int status,String reply) throws Exception {
      server=new ServerSocket(0,1,InetAddress.getByName("127.0.0.1"));server.setSoTimeout(7000);
      thread=new Thread(()->{
        try(Socket socket=server.accept()){
          InputStream input=new BufferedInputStream(socket.getInputStream());first=line(input);int length=0;String header;
          while(!(header=line(input)).isEmpty()){
            if(header.toLowerCase(Locale.ROOT).startsWith("content-length:"))length=Integer.parseInt(header.substring(15).trim());
            if(header.toLowerCase(Locale.ROOT).startsWith("authorization:"))authorization=header.substring(14).trim();
          }
          byte[] bytes=new byte[length];int at=0;
          while(at<length){int n=input.read(bytes,at,length-at);if(n<0)throw new EOFException();at+=n;}
          body=new JSONObject(new String(bytes,StandardCharsets.UTF_8));
          byte[] response=reply.getBytes(StandardCharsets.UTF_8);OutputStream out=socket.getOutputStream();
          out.write(("HTTP/1.1 "+status+" Fixture\r\nContent-Type: application/json\r\nLocation: https://example.org/paid\r\nContent-Length: "+response.length+"\r\nConnection: close\r\n\r\n").getBytes(StandardCharsets.US_ASCII));
          out.write(response);out.flush();
        }catch(Throwable t){error=t;}
      },"local-artist-fixture");thread.setDaemon(true);thread.start();
    }
    String base(){return "http://127.0.0.1:"+server.getLocalPort();}
    public void close() throws Exception {server.close();thread.join(3000);}
    private static String line(InputStream input) throws IOException {
      ByteArrayOutputStream bytes=new ByteArrayOutputStream();int c;
      while((c=input.read())!=-1&&c!='\n'){if(c!='\r')bytes.write(c);if(bytes.size()>8192)throw new IOException("Header too long");}
      if(c<0)throw new EOFException();return bytes.toString(StandardCharsets.US_ASCII.name());
    }
  }
}
