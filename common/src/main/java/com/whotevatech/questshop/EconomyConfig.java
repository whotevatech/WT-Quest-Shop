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
 public static void validate(Currency c){if(c==null||!id(c.id())||c.name()==null||c.name().isBlank()||c.name().length()>48||!item(c.icon())||c.color()==null||!c.color().matches("#[0-9a-fA-F]{6}")||c.startingBalance()<0||c.startingBalance()>Ledger.MAX)throw new IllegalArgumentException("Invalid currency");}
 public static void validate(ShopCommands.Offer o){if(o==null||!id(o.id())||!id(o.currency())||!item(o.item())||o.category()==null||o.category().isBlank()||o.category().length()>64||o.count()<1||o.count()>64||o.buy()<0||o.sell()<0||o.buy()>Ledger.MAX||o.sell()>Ledger.MAX||(o.buy()>0&&o.sell()>o.buy())||(o.unlock()!=null&&!o.unlock().isEmpty()&&!id(o.unlock()))||!Set.of("unlimited","once","daily","weekly").contains(o.mode())||(!o.mode().equals("unlimited")&&(o.limitCount()<1||o.limitCount()>1000000)))throw new IllegalArgumentException("Invalid offer or sell price exceeds buy price");}
 public static Currency currency(Path dir,String id)throws Exception{return currencies(dir).stream().filter(c->c.id().equals(id)).findFirst().orElse(new Currency(id,id,"minecraft:gold_nugget","#FFD27A",0));}
}
