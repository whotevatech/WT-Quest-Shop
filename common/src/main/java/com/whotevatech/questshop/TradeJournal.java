package com.whotevatech.questshop;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;

public final class TradeJournal {
 private TradeJournal(){}
 public static Path path(Path dir){return dir.resolve("pending-trade.json");}
 public static boolean pending(Path dir){return !Files.notExists(path(dir));}
 public static void requireClear(Path dir){
  if(pending(dir))throw new IllegalStateException("Economy paused: pending trade requires administrator review");
 }
 public static void begin(Path dir,String json)throws IOException{
  requireClear(dir);
  // CREATE_NEW never replaces an unresolved record. A partial record also blocks trades.
  try(FileChannel f=FileChannel.open(path(dir),StandardOpenOption.CREATE_NEW,StandardOpenOption.WRITE)){
   ByteBuffer b=StandardCharsets.UTF_8.encode(json);
   while(b.hasRemaining())f.write(b);
   f.force(true);
  }
 }
 public static void finish(Path dir)throws IOException{Files.delete(path(dir));}
}
