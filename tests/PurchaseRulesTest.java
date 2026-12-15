import com.whotevatech.questshop.*;
import java.time.Instant;
import java.util.*;
public class PurchaseRulesTest {
 public static void main(String[] args){
  Ledger l=new Ledger();l.restore("coins",100);l.restore("tokens",5);
  assert !l.changeAll(Map.of("coins",-50L,"tokens",-6L));
  assert l.balance("coins")==100&&l.balance("tokens")==5;
  assert l.changeAll(Map.of("coins",-50L,"tokens",-5L));
  assert l.balance("coins")==50&&l.balance("tokens")==0;
  assert !l.changeAll(Map.of("coins",Long.MIN_VALUE,"tokens",1L));
  l.restore("tokens",Ledger.MAX);assert !PurchaseRules.exchange(l,"coins","tokens",1,1);assert l.balance("coins")==50;
  l.restore("tokens",0);assert PurchaseRules.exchange(l,"coins","tokens",10,3);assert l.balance("coins")==40&&l.balance("tokens")==3;
  assert !PurchaseRules.exchange(l,"coins","coins",1,2);
  var a=UUID.randomUUID();var b=UUID.randomUUID();var team=UUID.randomUUID();
  var rule=new PurchaseRules.Rule("team",60,Map.of("tokens",3L),"give @s minecraft:diamond 1");
  PurchaseRules.validate(rule);
  assert PurchaseRules.owner(rule,a,team).equals(PurchaseRules.owner(rule,b,team));
  assert PurchaseRules.owner(rule,a,null)==null;
  assert !PurchaseRules.owner(rule,a,team).equals(PurchaseRules.owner(rule,a,UUID.randomUUID()));
  assert PurchaseRules.owner(new PurchaseRules.Rule("global",0,null,null),a,null).equals(PurchaseRules.owner(new PurchaseRules.Rule("global",0,null,null),b,null));
  assert PurchaseRules.owner(PurchaseRules.DEFAULT,a,null).equals(a.toString());
  Instant now=Instant.parse("2026-12-16T00:00:00Z");String scope=PurchaseRules.owner(rule,a,team);
  assert PurchaseRules.restriction(l,null,"offer","daily",2,rule,now).equals("Team unavailable");
  l.restore(Progression.purchaseKey(scope,"offer","daily",now),1);
  l.restore(PurchaseRules.cooldownKey(scope,"offer"),now.getEpochSecond());
  assert PurchaseRules.restriction(l,scope,"offer","daily",2,rule,now.plusSeconds(59)).startsWith("Cooldown:");
  assert PurchaseRules.restriction(l,scope,"offer","daily",2,rule,now.plusSeconds(60)).isEmpty();
  l.restore(Progression.purchaseKey(scope,"offer","daily",now),2);
  assert PurchaseRules.restriction(l,scope,"offer","daily",2,rule,now.plusSeconds(60)).contains("limit");
  assert PurchaseRules.restriction(l,scope,"offer","daily",2,rule,now.plusSeconds(86400)).isEmpty();
  assert PurchaseRules.costs("coins",10,rule).equals(Map.of("coins",10L,"tokens",3L));
  assert PurchaseRules.costs("coins",10,new PurchaseRules.Rule("player",0,Map.of("coins",5L),"")).get("coins")==15;
  boolean failed=false;try{PurchaseRules.costs("coins",Ledger.MAX,new PurchaseRules.Rule("player",0,Map.of("coins",1L),""));}catch(IllegalArgumentException e){failed=true;}assert failed;
  assert PurchaseRules.validReward("give @s minecraft:diamond 1");
  assert PurchaseRules.validReward("experience add @s 5 levels");
  assert PurchaseRules.validReward("effect give @s minecraft:speed 10 1 true");
  for(String bad:List.of("op @s","execute as @a run give @s minecraft:diamond","give @a minecraft:diamond","give @s minecraft:diamond\nstop","wtshop grant @s coins 10","function test:reward"))assert !PurchaseRules.validReward(bad);
  assert PurchaseRules.noProfitableCycle(List.of(new PurchaseRules.Edge("a","b",2,3),new PurchaseRules.Edge("b","a",3,2)));
  assert !PurchaseRules.noProfitableCycle(List.of(new PurchaseRules.Edge("a","b",2,3),new PurchaseRules.Edge("b","a",3,3)));
  assert !PurchaseRules.noProfitableCycle(List.of(new PurchaseRules.Edge("a","b",1,2),new PurchaseRules.Edge("b","c",1,2),new PurchaseRules.Edge("c","a",3,1)));
  assert PurchaseRules.noProfitableCycle(List.of(new PurchaseRules.Edge("a","b",1,Ledger.MAX)));
  Ledger restored=new Ledger();l.snapshot().forEach(restored::restore);assert PurchaseRules.restriction(restored,scope,"offer","daily",2,rule,now).contains("limit");
  System.out.println("Purchase rules tests passed");
 }
}
