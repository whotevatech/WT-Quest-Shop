import com.whotevatech.questshop.ShopSearch;
import java.util.*;
public class ShopSearchTest{
 record Item(String name,String currency,long price){}
 public static void main(String[] args){
  assert ShopSearch.matches(" DIA ","minecraft:diamond","Diamond","Resources");
  assert ShopSearch.matches("coins","Quest Coins");
  assert ShopSearch.matches("","anything");
  assert !ShopSearch.matches("token","diamond","coins");
  assert ShopSearch.visible(true,false,true,false);
  assert !ShopSearch.visible(false,false,false,true);
  assert !ShopSearch.visible(false,true,true,false);
  assert ShopSearch.visible(false,true,false,false);
  var a=new Item("Zinc","coins",20);var b=new Item("Apple","tokens",1);var c=new Item("Copper","coins",10);
  var items=List.of(a,b,c);
  assert items.stream().sorted(ShopSearch.order(0,Item::name,Item::currency,Item::price)).toList().equals(items);
  assert items.stream().sorted(ShopSearch.order(1,Item::name,Item::currency,Item::price)).toList().equals(List.of(b,c,a));
  assert items.stream().sorted(ShopSearch.order(2,Item::name,Item::currency,Item::price)).toList().equals(List.of(c,a,b));
  System.out.println("Shop search tests passed");
 }
}
