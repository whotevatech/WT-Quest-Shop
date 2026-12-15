package com.whotevatech.questshop;
import java.util.*;
import java.util.function.*;
public final class ShopSearch {
 private ShopSearch(){}
 public static boolean matches(String query,String... fields){
  String q=query.strip().toLowerCase(Locale.ROOT);if(q.isEmpty())return true;
  for(String field:fields)if(field!=null&&field.toLowerCase(Locale.ROOT).contains(q))return true;
  return false;
 }
 public static boolean visible(boolean editing,boolean tradeEnabled,boolean availableOnly,boolean available){
  return editing||(tradeEnabled&&(!availableOnly||available));
 }
 public static <T> Comparator<T> order(int mode,Function<T,String> name,Function<T,String> currency,ToLongFunction<T> price){
  return switch(mode){
   case 1->Comparator.comparing(name,String.CASE_INSENSITIVE_ORDER);
   case 2->Comparator.comparing(currency).thenComparingLong(price);
   default->(a,b)->0;
  };
 }
}
