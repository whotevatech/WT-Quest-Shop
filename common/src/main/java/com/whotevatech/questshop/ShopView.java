package com.whotevatech.questshop;
import java.util.List;
import java.util.Map;
public record ShopView(List<ShopCommands.Offer> offers, Map<String,Long> balances,String status,boolean open,boolean admin,List<EconomyConfig.Currency> currencies,Map<String,String> restrictions,ShopSettings settings) {
 public ShopView(List<ShopCommands.Offer> offers,Map<String,Long> balances,String status,boolean open,boolean admin,List<EconomyConfig.Currency> currencies,Map<String,String> restrictions){this(offers,balances,status,open,admin,currencies,restrictions,null);}
}
