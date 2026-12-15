package com.whotevatech.questshop;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
public final class TransactionHistory {
 private TransactionHistory(){}
 private static Path path(Path dir,UUID player){return dir.resolve("history").resolve(player+".jsonl");}
 public static void append(Path dir,UUID player,String json)throws IOException{
  if(json.indexOf('\n')>=0||json.indexOf('\r')>=0)throw new IllegalArgumentException("History must be one JSON line");
  Path p=path(dir,player);Files.createDirectories(p.getParent());
  try(var stream=new FileOutputStream(p.toFile(),true)){stream.write((json+"\n").getBytes(StandardCharsets.UTF_8));stream.getFD().sync();}
 }
 public static List<String> recent(Path dir,UUID player,int limit)throws IOException{
  if(limit<1||limit>100)throw new IllegalArgumentException("History limit 1-100");
  Path p=path(dir,player);if(!Files.exists(p))return List.of();
  Deque<String> entries=new ArrayDeque<>();
  try(var reader=Files.newBufferedReader(p,StandardCharsets.UTF_8)){String line;while((line=reader.readLine())!=null){if(entries.size()==limit)entries.removeFirst();entries.addLast(line);}}
  List<String> result=new ArrayList<>(entries);Collections.reverse(result);return result;
 }
}
