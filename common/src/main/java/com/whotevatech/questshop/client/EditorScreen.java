package com.whotevatech.questshop.client;
import com.google.gson.Gson;
import com.whotevatech.questshop.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import java.util.*;
public final class EditorScreen extends Screen {
 private final ShopScreen parent;
 private final boolean currency;
 private final String[] labels,values;
 private final String original;
 private final List<EditBox> fields=new ArrayList<>();
 private int x,y,w,step;
 private String status="";
 private boolean confirmDelete;
 private static final Gson GSON=new Gson();
 public EditorScreen(ShopScreen parent,ShopCommands.Offer offer){
  super(Component.literal("Shop offer editor"));this.parent=parent;currency=false;original=offer==null?null:offer.id();
  labels=new String[]{"Offer ID","Item ID","Quantity","Currency ID","Buy price","Sell price","Category","Unlock / quest ID","Limit mode","Limit count"};
  values=offer==null?new String[]{"","minecraft:diamond","1","coins","100","0","Resources","","unlimited","1"}:new String[]{offer.id(),offer.item(),""+offer.count(),offer.currency(),""+offer.buy(),""+offer.sell(),offer.category(),offer.unlock()==null?"":offer.unlock(),offer.mode(),""+Math.max(1,offer.limitCount())};
 }
 public EditorScreen(ShopScreen parent,EconomyConfig.Currency c){
  super(Component.literal("Currency editor"));this.parent=parent;currency=true;original=c==null?null:c.id();
  labels=new String[]{"Currency ID","Display name","Icon item ID","Colour (#RRGGBB)","Starting balance"};
  values=c==null?new String[]{"","New Currency","minecraft:gold_nugget","#FFD27A","0"}:new String[]{c.id(),c.name(),c.icon(),c.color(),""+c.startingBalance()};
 }
 private Button button(int x,int y,int w,String name,Runnable r){return addRenderableWidget(Button.builder(Component.literal(name),b->r.run()).bounds(x,y,w,18).build());}
 @Override protected void init(){
  w=Math.min(width-16,390);x=(width-w)/2;step=Math.max(12,Math.min(19,(height-75)/labels.length));y=Math.max(4,(height-(65+labels.length*step))/2);fields.clear();
  for(int i=0;i<labels.length;i++){final int k=i;
   if(!currency&&(i==3||i==8)){
    List<String> options=i==3?parent.currencies().stream().map(EconomyConfig.Currency::id).toList():List.of("unlimited","once","daily","weekly");
    String caption=i==3?parent.currencies().stream().filter(c->c.id().equals(values[k])).map(EconomyConfig.Currency::name).findFirst().orElse(values[k]):values[k];
    button(x+112,y+24+i*step,w-120,font.plainSubstrByWidth(caption+"  >",w-130),()->minecraft.setScreen(new ChoiceScreen(this,k,options)));
    continue;
   }
   EditBox b=new EditBox(font,x+112,y+24+i*step,w-120,Math.min(17,step-1),Component.literal(labels[i]));b.setMaxLength(256);b.setValue(values[i]);if((currency&&i==4)||(!currency&&(i==2||i==4||i==5||i==9)))b.setFilter(v->v.matches("[0-9]*"));b.setResponder(v->values[k]=v);if(i==0&&original!=null)b.setEditable(false);fields.add(addRenderableWidget(b));}
  int bottom=y+25+labels.length*step;
  button(x+8,bottom,65,"Cancel",this::onClose);
  button(x+w-75,bottom,67,"Save",this::save);
  if(currency)button(x+80,bottom,75,"Colours",()->minecraft.setScreen(new ChoiceScreen(this,3,List.of("#FFD27A","#55FF55","#55FFFF","#FF5555","#FF55FF","#AAAAFF","#FFFFFF","#FFAA00"))));
  if(!currency&&original!=null)button(x+80,bottom,75,"Delete",()->{if(!confirmDelete){confirmDelete=true;status="Press Delete again to confirm";}else send("wtshop admin delete "+original);});
  if(!currency&&original!=null)button(x+238,bottom,65,"Advanced",()->minecraft.setScreen(new ShopOptionsScreen(parent,original,values[6],true)));
  button(x+160,bottom,75,"Pick item",()->minecraft.setScreen(new ItemPickerScreen(this,currency?2:1)));
 }
 void picked(int index,String id){values[index]=id;if(!currency&&index==1&&original==null)values[0]=parent.uniqueOfferId(id);minecraft.setScreen(this);}
 boolean currencyChoice(int index){return !currency&&index==3;}
 net.minecraft.world.item.ItemStack choiceIcon(String id){return parent.currencyIcon(id);}
 int choiceColor(String id){return parent.currencyColor(id);}
 String caption(int index,String value){return !currency&&index==3?parent.currencyName(value)+" ("+value+")":value;}
 void choose(int index,String value){values[index]=value;minecraft.setScreen(this);}
 private void save(){try{
  values[0]=values[0].trim().toLowerCase(Locale.ROOT).replaceAll("\\s+","_");if(!currency){values[7]=values[7].trim().toLowerCase(Locale.ROOT);if(values[0].isEmpty())values[0]=parent.uniqueOfferId(values[1]);if(values[8].equals("once"))values[9]="1";}
  if(currency){var c=new EconomyConfig.Currency(values[0],values[1],values[2],values[3],Long.parseLong(values[4]));EconomyConfig.validate(c);send("wtshop admin currency "+GSON.toJson(c));}
  else {var o=new ShopCommands.Offer(values[0],values[1],Integer.parseInt(values[2]),values[3],Long.parseLong(values[4]),Long.parseLong(values[5]),values[6],values[7],values[8],Integer.parseInt(values[9]));EconomyConfig.validate(o);send("wtshop admin offer "+GSON.toJson(o));}
 }catch(RuntimeException e){status="Invalid fields: "+e.getMessage();}}
 private void send(String cmd){if(cmd.length()>256){status="Entry too long; shorten fields";return;}if(minecraft.getConnection()!=null){minecraft.setScreen(parent);parent.submit(cmd);}}
 @Override public void render(GuiGraphics g,int mx,int my,float dt){g.fill(0,0,width,height,0xA0101114);g.fill(x,y,x+w,y+25+labels.length*step+40,0xFF24272D);g.renderOutline(x,y,w,25+labels.length*step+40,0xFF50565F);g.drawString(font,title,x+8,y+7,0xFFFFD27A,false);for(int i=0;i<labels.length;i++)g.drawString(font,labels[i],x+8,y+28+i*step,0xFFECEFF1,false);super.render(g,mx,my,dt);if(currency&&values[3].matches("#[0-9a-fA-F]{6}"))g.fill(x+w-22,y+5,x+w-8,y+19,0xFF000000|Integer.parseInt(values[3].substring(1),16));g.drawString(font,font.plainSubstrByWidth(status,w-16),x+8,y+48+labels.length*step,0xFFFF8888,false);}
 @Override public void onClose(){minecraft.setScreen(parent);}
 @Override public void renderBackground(GuiGraphics g,int mx,int my,float dt){}
 @Override public boolean isPauseScreen(){return false;}
}
