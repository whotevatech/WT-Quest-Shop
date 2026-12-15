package com.whotevatech.questshop;
import com.google.gson.*;
import java.nio.file.*;
import java.util.*;
public record ShopTemplate(int schema,List<ShopCommands.Offer> offers,List<EconomyConfig.Currency> currencies) {
 public static Path path(){return Path.of("config","wtquestshop","template.json");}
 public static ShopTemplate read()throws Exception{
  Path p=path();if(Files.size(p)>524288)throw new IllegalArgumentException("Template exceeds 512 KiB");
  ShopTemplate t=new Gson().fromJson(Files.readString(p),ShopTemplate.class);validate(t);return t;
 }
 public static void validate(ShopTemplate t){
  if(t==null||t.schema()!=1||t.offers()==null||t.currencies()==null||t.offers().size()>256||t.currencies().size()>64)throw new IllegalArgumentException("Invalid template schema or size");
  Set<String> currencies=new HashSet<>(),offers=new HashSet<>();
  for(var c:t.currencies()){EconomyConfig.validate(c);if(!currencies.add(c.id()))throw new IllegalArgumentException("Duplicate currency: "+c.id());}
  for(var o:t.offers()){EconomyConfig.validate(o);if(!offers.add(o.id()))throw new IllegalArgumentException("Duplicate offer: "+o.id());if(!currencies.contains(o.currency()))throw new IllegalArgumentException("Missing currency: "+o.currency());}
 }
 public static void export(List<ShopCommands.Offer> offers,List<EconomyConfig.Currency> currencies)throws Exception{
  ShopTemplate t=new ShopTemplate(1,offers,currencies);validate(t);Files.createDirectories(path().getParent());EconomyConfig.write(path(),t);
 }
 public static void seed(Path dir)throws Exception{
  if(!Files.exists(path())||Files.exists(dir.resolve("shop.json"))||Files.exists(dir.resolve("currencies.json"))||Files.exists(dir.resolve("balances.json")))return;
  ShopTemplate t=read();EconomyConfig.write(dir.resolve("currencies.json"),t.currencies());try{EconomyConfig.write(dir.resolve("shop.json"),t.offers());}catch(Exception e){Files.deleteIfExists(dir.resolve("currencies.json"));throw e;}
 }
}
