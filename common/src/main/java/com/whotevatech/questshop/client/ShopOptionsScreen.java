package com.whotevatech.questshop.client;
import com.google.gson.JsonObject;
import com.whotevatech.questshop.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.*;
public final class ShopOptionsScreen extends Screen {
 private final ShopScreen parent;
 private final String offer,category;
 private final boolean admin;
 private String status="";
 private String kind="";
 private String[] labels={},values={},keys={};
 private int page;
 public ShopOptionsScreen(ShopScreen parent,String offer,String category,boolean admin){
  super(Component.literal(offer==null?"Shop options":"Advanced product settings"));this.parent=parent;this.offer=offer;this.category=category;this.admin=admin;
 }
 private Button button(int x,int y,int w,String text,Runnable r){return addRenderableWidget(Button.builder(Component.literal(text),b->r.run()).bounds(x,y,w,20).build());}
 private void form(String kind,String[] keys,String[] labels,String[] values){this.kind=kind;this.keys=keys;this.labels=labels;this.values=values;clearWidgets();init();}
 private void menu(){kind="";status="";clearWidgets();init();}
 private void send(String cmd){
  if(cmd.length()>256){status="Too long for chat transport; shorten entry";return;}
  minecraft.setScreen(parent);parent.submit(cmd);
 }
 private void save(){
  try{JsonObject o=new JsonObject();if(offer!=null)o.addProperty("id",offer);
   for(int i=0;i<keys.length;i++){if(keys[i].equals("amount")||keys[i].equals("debit")||keys[i].equals("credit")||kind.equals("cooldown"))o.addProperty(keys[i],Long.parseLong(values[i]));else o.addProperty(keys[i],values[i]);}
   send("wtshop admin settings "+kind+" "+o);
  }catch(RuntimeException e){status="Invalid number or setting";}
 }
 @Override protected void init(){
  int w=Math.min(360,width-16),x=(width-w)/2,y=26;
  var settings=parent.settings();
  if(!kind.isEmpty()){
   for(int i=0;i<labels.length;i++){final int n=i;EditBox b=new EditBox(font,x+105,y+i*24,w-105,20,Component.literal(labels[i]));b.setMaxLength(160);b.setValue(values[i]);b.setResponder(v->values[n]=v);addRenderableWidget(b);}
   button(x,height-27,70,"Cancel",this::menu);button(x+w-70,height-27,70,"Save",this::save);return;
  }
  if(offer!=null&&admin){
   var rule=settings.rule(offer);
   button(x,y,w,"Scope: "+rule.scopeOrDefault(),()->form("scope",new String[]{"value"},new String[]{"player/team/global"},new String[]{rule.scopeOrDefault()}));
   button(x,y+23,w,"Cooldown: "+rule.cooldown()+" seconds",()->form("cooldown",new String[]{"value"},new String[]{"Seconds"},new String[]{""+rule.cooldown()}));
   button(x,y+46,w,"Extra costs: "+rule.costs().size(),()->form("cost",new String[]{"currency","amount"},new String[]{"Currency ID","Amount (0 removes)"},new String[]{"tokens","0"}));
   button(x,y+69,w,"Purchase reward",()->form("reward",new String[]{"value"},new String[]{"Command"},new String[]{rule.command()}));
  }else{
   if(admin){
    button(x,y,w,"Shop title and icon",()->form("theme",new String[]{"title","icon"},new String[]{"Title","Icon item"},new String[]{settings.title(),settings.icon()}));y+=23;
    var c=settings.category(category.isEmpty()?"Resources":category);
    button(x,y,w,"Category name, icon and colour",()->form("category",new String[]{"id","name","icon","color"},new String[]{"Category key","Display name","Icon item","Colour"},new String[]{category.isEmpty()?"Resources":category,c.name(),c.icon(),c.color()}));y+=23;
    button(x,y,w,"Add or edit exchange rate",()->form("rate",new String[]{"id","from","to","debit","credit"},new String[]{"Rate ID","From currency","To currency","Cost","Credit"},new String[]{"coins_to_tokens","coins","tokens","100","1"}));y+=23;
    button(x,y,w,"Remove exchange rate",()->form("remove_rate",new String[]{"id"},new String[]{"Rate ID"},new String[]{"coins_to_tokens"}));y+=23;
   }
   button(x,y,w,"Recent transactions (chat)",()->{parent.onClose();if(minecraft.getConnection()!=null)minecraft.getConnection().sendCommand("wtshop history");});y+=23;
   var rates=new ArrayList<>(new TreeMap<>(settings.rates()).entrySet());int rows=Math.max(0,(height-y-48)/23);
   if(rows>0){page=Math.min(page,Math.max(0,(rates.size()-1)/rows));for(int i=0;i<rows&&page*rows+i<rates.size();i++){var e=rates.get(page*rows+i);var rate=e.getValue();String label=rate.debit()+" "+parent.currencyName(rate.from())+" > "+rate.credit()+" "+parent.currencyName(rate.to());button(x,y+i*23,w,font.plainSubstrByWidth(label,w-10),()->send("wtshop exchange "+e.getKey())).active=parent.balance(rate.from())>=rate.debit()&&parent.balance(rate.to())<=Ledger.MAX-rate.credit();}
    button(x,height-48,50,"<",()->{page--;clearWidgets();init();}).active=page>0;
    button(x+w-50,height-48,50,">",()->{page++;clearWidgets();init();}).active=(page+1)*rows<rates.size();
   }
  }
  button(x,height-25,w,"Back",this::onClose);
 }
 @Override public void render(GuiGraphics g,int mx,int my,float dt){
  g.fill(0,0,width,height,0xF024272D);g.drawCenteredString(font,title,width/2,9,0xFFFFD27A);
  int x=(width-Math.min(360,width-16))/2;
  if(!kind.isEmpty())for(int i=0;i<labels.length;i++)g.drawString(font,font.plainSubstrByWidth(labels[i],101),x,32+i*24,0xFFECEFF1,false);
  if(offer!=null&&kind.isEmpty()){int yy=126;for(var e:new TreeMap<>(parent.settings().rule(offer).costs()).entrySet()){if(yy>height-38)break;g.drawString(font,parent.currencyName(e.getKey())+" ("+e.getKey()+"): "+e.getValue(),x,yy,parent.currencyColor(e.getKey()),false);yy+=11;}}
  super.render(g,mx,my,dt);g.drawCenteredString(font,status,width/2,height-39,0xFFFF8888);
 }
 @Override public void onClose(){minecraft.setScreen(parent);}
 @Override public void renderBackground(GuiGraphics g,int mx,int my,float dt){}
 @Override public boolean isPauseScreen(){return false;}
}
