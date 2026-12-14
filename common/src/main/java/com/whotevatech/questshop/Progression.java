package com.whotevatech.questshop;
import java.time.*;
import java.time.temporal.TemporalAdjusters;
public final class Progression {
 private Progression(){}
 public static String period(String mode,Instant now){
  LocalDate day=now.atZone(ZoneOffset.UTC).toLocalDate();
  return switch(mode==null?"unlimited":mode){
   case "daily" -> day.toString();
   case "weekly" -> day.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).toString();
   case "once" -> "lifetime";
   default -> "";
  };
 }
 public static String unlockKey(String player,String unlock){return player+":unlock:"+unlock;}
 public static String purchaseKey(String player,String offer,String mode,Instant now){return player+":purchase:"+offer+":"+period(mode,now);}
 public static boolean locked(Ledger ledger,String player,String unlock){return unlock!=null&&!unlock.isEmpty()&&ledger.balance(unlockKey(player,unlock))==0;}
 public static boolean limited(Ledger ledger,String player,String offer,String mode,int max,Instant now){return !period(mode,now).isEmpty()&&ledger.balance(purchaseKey(player,offer,mode,now))>=Math.max(1,max);}
}
