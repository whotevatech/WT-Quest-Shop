package com.whotevatech.questshop;
import com.google.gson.*;
import java.nio.file.*;
import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
public final class EconomyConfig {
 public record Currency(String id,String name,String icon,String color,long startingBalance){}
 private static final Gson GSON=new GsonBuilder().setPrettyPrinting().create();
 public static boolean id(String v){return v!=null&&v.matches("[a-z0-9_]{1,48}");}
 public static boolean item(String v){if(v==null||v.length()>256)return false;var r=ResourceLocation.tryParse(v);return r!=null&&BuiltInRegistries.ITEM.containsKey(r)&&BuiltInRegistries.ITEM.get(r)!=Items.AIR;}
 public static void write(Path p,Object v)throws Exception{Path t=Files.createTempFile(p.getParent(),"economy",".tmp");try{Files.writeString(t,GSON.toJson(v));Files.move(t,p,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}finally{Files.deleteIfExists(t);}}
 public static List<Currency> currencies(Path dir)throws Exception{Path p=dir.resolve("currencies.json");if(!Files.exists(p))write(p,List.of(new Currency("coins","Quest Coins","minecraft:gold_nugget","#FFD27A",0)));Currency[] a=GSON.fromJson(Files.readString(p),Currency[].class);if(a==null||a.length>64)throw new IllegalArgumentException("Invalid currency list");Set<String> ids=new HashSet<>();for(Currency c:a){validate(c);if(!ids.add(c.id()))throw new IllegalArgumentException("Duplicate currency");}return new ArrayList<>(List.of(a));}
 public static void validate(Currency c){
  if(c==null||!id(c.id()))throw new IllegalArgumentException("Currency ID: use lowercase letters, digits and underscores (1-48)");
  if(c.name()==null||c.name().isBlank()||c.name().length()>48)throw new IllegalArgumentException("Currency name: 1-48 characters");
  if(!item(c.icon()))throw new IllegalArgumentException("Select a valid currency icon");
  if(c.color()==null||!c.color().matches("#[0-9a-fA-F]{6}"))throw new IllegalArgumentException("Colour must be #RRGGBB");
  if(c.startingBalance()<0||c.startingBalance()>Ledger.MAX)throw new IllegalArgumentException("Starting balance out of range");
 }
 public static void validate(ShopCommands.Offer o){
  if(o==null||!id(o.id()))throw new IllegalArgumentException("Offer ID: use lowercase letters, digits and underscores (1-48)");
  if(!item(o.item()))throw new IllegalArgumentException("Select a valid item");
  if(!id(o.currency()))throw new IllegalArgumentException("Select a valid currency");
  if(o.category()==null||o.category().isBlank()||o.category().length()>64)throw new IllegalArgumentException("Category: 1-64 characters");
  if(o.count()<1||o.count()>64)throw new IllegalArgumentException("Quantity must be 1-64");
  if(o.buy()<0||o.sell()<0||o.buy()>Ledger.MAX||o.sell()>Ledger.MAX)throw new IllegalArgumentException("Price out of range");
  if(o.buy()>0&&o.sell()>o.buy())throw new IllegalArgumentException("Sell price exceeds buy price");
  if(!QuestEconomy.validRequirement(o.unlock()))throw new IllegalArgumentException("Use an unlock key or quest:<hex ID>");
  if(!Set.of("unlimited","once","daily","weekly").contains(o.mode()))throw new IllegalArgumentException("Select a valid purchase limit");
  if(!o.mode().equals("unlimited")&&(o.limitCount()<1||o.limitCount()>1000000))throw new IllegalArgumentException("Limit count must be 1-1000000");
 }
 public static Currency currency(Path dir,String id)throws Exception{return currencies(dir).stream().filter(c->c.id().equals(id)).findFirst().orElse(new Currency(id,id,"minecraft:gold_nugget","#FFD27A",0));}
}
