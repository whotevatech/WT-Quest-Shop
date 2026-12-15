package com.whotevatech.questshop;
import java.util.UUID;
public final class QuestEconomy {
 private QuestEconomy(){}
 public static boolean validRequirement(String value){
  if(value==null||value.isEmpty())return true;
  if(value.matches("[a-z0-9_]{1,48}"))return true;
  try{questId(value);return true;}catch(IllegalArgumentException e){return false;}
 }
 public static long questId(String value){
  if(value==null||!value.matches("quest:[0-9a-fA-F]{1,16}"))throw new IllegalArgumentException("Quest ID must be quest:<hex ID>");
  long id=Long.parseUnsignedLong(value.substring(6),16);
  if(id==0)throw new IllegalArgumentException("Quest ID cannot be zero");
  return id;
 }
 public static String receipt(UUID team,long task){return "ftb:submission:"+team+":"+Long.toUnsignedString(task,16);}
 public static boolean enough(Ledger l,String wallet,long amount){return amount>0&&amount<=Ledger.MAX&&l.balance(wallet)>=amount;}
 public static boolean submit(Ledger l,String wallet,String receipt,long amount){
  if(l.balance(receipt)!=0||!enough(l,wallet,amount))return false;
  if(!l.change(wallet,-amount))return false;
  l.restore(receipt,1);return true;
 }
}
