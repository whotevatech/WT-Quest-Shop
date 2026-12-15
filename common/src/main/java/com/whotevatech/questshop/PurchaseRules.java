package com.whotevatech.questshop;
import java.time.Instant;
import java.util.*;
public final class PurchaseRules {
 private PurchaseRules(){}
 public static final long MAX_COOLDOWN=2592000;
 public record Rule(String scope,long cooldown,Map<String,Long> extraCosts,String reward){
  public String scopeOrDefault(){return scope==null?"player":scope;}
  public Map<String,Long> costs(){return extraCosts==null?Map.of():extraCosts;}
  public String command(){return reward==null?"":reward;}
 }
 public static final Rule DEFAULT=new Rule("player",0,Map.of(),"");
 public static void validate(Rule r){
  if(r==null||!Set.of("player","team","global").contains(r.scopeOrDefault())||r.cooldown()<0||r.cooldown()>MAX_COOLDOWN||r.costs().size()>8)throw new IllegalArgumentException("Invalid purchase rule");
  for(var e:r.costs().entrySet())if(e.getKey()==null||!e.getKey().matches("[a-z0-9_]{1,48}")||e.getValue()==null||e.getValue()<1||e.getValue()>Ledger.MAX)throw new IllegalArgumentException("Invalid additional currency cost");
  if(!validReward(r.command()))throw new IllegalArgumentException("Reward must be give, effect give or experience add targeting @s");
 }
 // Restricted grammar, no nested commands, selectors other than @s, or arbitrary execution.
 public static boolean validReward(String s){
  return s!=null&&s.length()<=160&&(s.isEmpty()||s.matches("give @s [a-z0-9_.-]+:[a-z0-9_./-]+( [1-9][0-9]{0,3})?")||s.matches("effect give @s [a-z0-9_.-]+:[a-z0-9_./-]+ [1-9][0-9]{0,5}( [0-9]{1,2})?( (true|false))?")||s.matches("experience add @s [1-9][0-9]{0,5}( (points|levels))?"));
 }
 public static String owner(Rule r,UUID player,UUID team){
  return switch(r.scopeOrDefault()){case "global"->"scope:global";case "team"->team==null?null:"scope:team:"+team;default->player.toString();};
 }
 public static String cooldownKey(String owner,String offer){return owner+":cooldown:"+offer;}
 public static String restriction(Ledger l,String owner,String offer,String mode,int max,Rule r,Instant now){
  if(owner==null)return "Team unavailable";
  if(Progression.limited(l,owner,offer,mode,max,now))return "Purchase limit reached";
  long last=l.balance(cooldownKey(owner,offer));
  if(r.cooldown()>0&&last>0&&now.getEpochSecond()-last<r.cooldown())return "Cooldown: "+Math.max(1,r.cooldown()-(now.getEpochSecond()-last))+"s";
  return "";
 }
 public static Map<String,Long> costs(String currency,long price,Rule rule){
  Map<String,Long> out=new TreeMap<>();out.put(currency,price);
  for(var e:rule.costs().entrySet()){long combined=Math.addExact(out.getOrDefault(e.getKey(),0L),e.getValue());if(combined>Ledger.MAX)throw new IllegalArgumentException("Combined price exceeds balance limit");out.put(e.getKey(),combined);}
  return out;
 }
 /** Called on the server thread after inventory preflight; all wallets and counters commit together. */
 public static boolean purchase(Ledger ledger,String owner,String offer,String mode,int max,Rule rule,Instant now,Map<String,Long> walletDebits){
  if(!restriction(ledger,owner,offer,mode,max,rule,now).isEmpty()||walletDebits.isEmpty())return false;
  Map<String,Long> changes=new HashMap<>();
  for(var e:walletDebits.entrySet()){if(e.getValue()>=0||e.getValue() < -Ledger.MAX)return false;changes.put(e.getKey(),e.getValue());}
  if(!Progression.period(mode,now).isEmpty()){
   String key=Progression.purchaseKey(owner,offer,mode,now);if(changes.putIfAbsent(key,1L)!=null)return false;
  }
  if(rule.cooldown()>0){
   String key=cooldownKey(owner,offer);long last=ledger.balance(key),time=now.getEpochSecond();
   if(time<0||time>Ledger.MAX||changes.putIfAbsent(key,time-last)!=null)return false;
  }
  return ledger.changeAll(changes);
 }
 public record Edge(String from,String to,long debit,long credit){}
 private record Ratio(java.math.BigInteger n,java.math.BigInteger d){
  Ratio multiply(Edge e){return new Ratio(n.multiply(java.math.BigInteger.valueOf(e.credit())),d.multiply(java.math.BigInteger.valueOf(e.debit())));}
  boolean greater(Ratio other){return n.multiply(other.d()).compareTo(other.n().multiply(d))>0;}
 }
 /** Exact multiplicative Bellman-Ford: reject configured profitable conversion cycles. */
 public static boolean noProfitableCycle(Collection<Edge> edges){
  Set<String> ids=new HashSet<>();for(var e:edges){if(e.from()==null||e.to()==null||e.from().equals(e.to())||e.debit()<1||e.credit()<1)return false;ids.add(e.from());ids.add(e.to());}
  Map<String,Ratio> best=new HashMap<>();for(String id:ids)best.put(id,new Ratio(java.math.BigInteger.ONE,java.math.BigInteger.ONE));
  for(int i=0;i<ids.size();i++){
   Map<String,Ratio> next=new HashMap<>(best);boolean changed=false;
   for(var e:edges){Ratio candidate=best.get(e.from()).multiply(e);if(candidate.greater(next.get(e.to()))){next.put(e.to(),candidate);changed=true;}}
   if(!changed)return true;best=next;
  }
  return ids.isEmpty();
 }
 public static boolean exchange(Ledger l,String from,String to,long debit,long credit){
  return !from.equals(to)&&debit>0&&credit>0&&l.changeAll(Map.of(from,-debit,to,credit));
 }
}
