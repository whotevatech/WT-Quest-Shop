package com.whotevatech.questshop;
import net.minecraft.server.level.ServerPlayer;
import java.util.function.BiPredicate;
public final class QuestRequirements {
 private QuestRequirements(){}
 private static BiPredicate<ServerPlayer,Long> completed=(player,id)->false;
 public static void install(BiPredicate<ServerPlayer,Long> check){completed=check;}
 public static boolean unlocked(ServerPlayer p,String requirement){
  if(!requirement.startsWith("quest:"))return false;
  try{return completed.test(p,QuestEconomy.questId(requirement));}
  catch(RuntimeException e){return false;}
 }
}
