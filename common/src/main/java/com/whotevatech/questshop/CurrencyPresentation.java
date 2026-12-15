package com.whotevatech.questshop;
import java.util.*;
public final class CurrencyPresentation {
 private CurrencyPresentation(){}
 // Client snapshot only; never used to authorize balances or transactions.
 private static Runnable refresh=()->{};
 public static void onChange(Runnable callback){refresh=Objects.requireNonNull(callback);}
 private static volatile Map<String,EconomyConfig.Currency> definitions=Map.of();
 public static void update(List<EconomyConfig.Currency> values){
  Map<String,EconomyConfig.Currency> map=new HashMap<>();
  if(values!=null)for(var c:values)if(c!=null&&c.id()!=null)map.put(c.id(),c);
  var next=Map.copyOf(map);
  if(!next.equals(definitions)){definitions=next;refresh.run();}
 }
 public static Optional<EconomyConfig.Currency> definition(String id){return id==null?Optional.empty():Optional.ofNullable(definitions.get(id));}
 public static String name(String id){return definition(id).map(EconomyConfig.Currency::name).orElse(id);}
 public static int color(String id){try{return Integer.parseInt(definition(id).orElseThrow().color().substring(1),16);}catch(RuntimeException e){return 0xFFD27A;}}
}
