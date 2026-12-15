package com.whotevatech.questshop;
import java.util.*;
public final class Ledger {
 public static final long MAX = 1_000_000_000_000L;
 private final Map<String,Long> balances = new HashMap<>();
 public long balance(String key) { return balances.getOrDefault(key,0L); }
 public boolean change(String key,long delta) {
  long old = balance(key);
  if(delta < -old || delta > MAX-old) return false;
  balances.put(key,old+delta); return true;
 }
 /** Validate every change before applying any; callers persist the resulting snapshot once. */
 public boolean changeAll(Map<String,Long> deltas){
  for(var e:deltas.entrySet()){long old=balance(e.getKey()),d=e.getValue();if(d < -old || d > MAX-old)return false;}
  for(var e:deltas.entrySet())balances.put(e.getKey(),balance(e.getKey())+e.getValue());
  return true;
 }
 public Map<String,Long> snapshot() { return Map.copyOf(balances); }
 public void restore(String key,long value) { if(value<0 || value>MAX) throw new IllegalArgumentException("Invalid balance"); balances.put(key,value); }
}
