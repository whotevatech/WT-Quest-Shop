package com.whotevatech.questshop;
import net.minecraft.server.level.ServerPlayer;
import java.util.function.BiPredicate;
public final class QuestRequirements {
 private QuestRequirements(){}
 private static java.util.function.Function<ServerPlayer,java.util.UUID> team=p->null;
 public static void installTeam(java.util.function.Function<ServerPlayer,java.util.UUID> resolver){team=resolver;}
 public static java.util.UUID team(ServerPlayer p){try{return team.apply(p);}catch(RuntimeException e){return null;}}
 private static BiPredicate<ServerPlayer,Long> completed=(player,id)->false;
 public static void install(BiPredicate<ServerPlayer,Long> check){completed=check;}
 public static boolean unlocked(ServerPlayer p,String requirement){
  if(!requirement.startsWith("quest:"))return false;
  try{return completed.test(p,QuestEconomy.questId(requirement));}
  catch(RuntimeException e){return false;}
 }
}
