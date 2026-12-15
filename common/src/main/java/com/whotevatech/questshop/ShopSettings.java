package com.whotevatech.questshop;
import com.google.gson.Gson;
import java.nio.file.*;
import java.util.*;
public record ShopSettings(String title,String icon,Map<String,Category> categories,Map<String,PurchaseRules.Rule> rules,Map<String,Rate> rates){
 public record Category(String name,String icon,String color){}
 public record Rate(String from,String to,long debit,long credit){}
 public static ShopSettings defaults(){return new ShopSettings("WT Quest Shop","minecraft:emerald",Map.of(),Map.of(),Map.of());}
 public PurchaseRules.Rule rule(String offer){return rules.getOrDefault(offer,PurchaseRules.DEFAULT);}
 public Category category(String id){return categories.getOrDefault(id,new Category(id,"minecraft:chest","#FFD27A"));}
 public static ShopSettings read(Path dir)throws Exception{
  Path p=dir.resolve("settings.json");if(!Files.exists(p))return defaults();
  if(Files.size(p)>524288)throw new IllegalArgumentException("Shop settings too large");
  var result=new Gson().fromJson(Files.readString(p),ShopSettings.class);validate(result);return result;
 }
 public static void validate(ShopSettings s){
  if(s==null||s.title==null||s.title.isBlank()||s.title.length()>64||!EconomyConfig.item(s.icon)||s.categories==null||s.rules==null||s.rates==null||s.categories.size()>256||s.rules.size()>256||s.rates.size()>64)throw new IllegalArgumentException("Invalid shop settings");
  for(var e:s.categories.entrySet()){var c=e.getValue();if(e.getKey()==null||e.getKey().isBlank()||e.getKey().length()>64||c==null||c.name()==null||c.name().isBlank()||c.name().length()>64||!EconomyConfig.item(c.icon())||c.color()==null||!c.color().matches("#[0-9a-fA-F]{6}"))throw new IllegalArgumentException("Invalid category");}
  for(var e:s.rules.entrySet()){if(!EconomyConfig.id(e.getKey()))throw new IllegalArgumentException("Invalid rule offer ID");PurchaseRules.validate(e.getValue());}
  for(var e:s.rates.entrySet()){var v=e.getValue();if(!EconomyConfig.id(e.getKey())||v==null||!EconomyConfig.id(v.from())||!EconomyConfig.id(v.to())||v.from().equals(v.to())||v.debit()<1||v.debit()>Ledger.MAX||v.credit()<1||v.credit()>Ledger.MAX)throw new IllegalArgumentException("Invalid exchange rate");}
  if(!PurchaseRules.noProfitableCycle(s.rates.values().stream().map(v->new PurchaseRules.Edge(v.from(),v.to(),v.debit(),v.credit())).toList()))throw new IllegalArgumentException("Exchange rates form a profitable cycle");
 }
 public void validateReferences(List<ShopCommands.Offer> offers,List<EconomyConfig.Currency> currencies){
  Set<String> ids=new HashSet<>();for(var c:currencies)ids.add(c.id());
  for(var o:offers){if(!ids.contains(o.currency()))throw new IllegalArgumentException("Unknown offer currency");var rule=rule(o.id());if(!ids.containsAll(rule.costs().keySet()))throw new IllegalArgumentException("Unknown additional currency");if(!rule.costs().isEmpty()&&o.buy()<=0)throw new IllegalArgumentException("Additional costs require a buy price");PurchaseRules.costs(o.currency(),o.buy(),rule);}
  for(var rate:rates.values())if(!ids.contains(rate.from())||!ids.contains(rate.to()))throw new IllegalArgumentException("Unknown exchange currency");
 }
 public ShopSettings publicView(){
  Map<String,PurchaseRules.Rule> clean=new HashMap<>();
  for(var e:rules.entrySet()){var v=e.getValue();clean.put(e.getKey(),new PurchaseRules.Rule(v.scope(),v.cooldown(),v.costs(),""));}
  return new ShopSettings(title,icon,categories,clean,rates);
 }
}
