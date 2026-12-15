package com.whotevatech.questshop.client;
import com.google.gson.Gson;
import com.whotevatech.questshop.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import java.util.*;
import java.util.stream.Collectors;

/** FTB-inspired layout, independent of FTB Library internals. */
public final class ShopScreen extends Screen {
 private static final int PANEL=0xF024272D, EDGE=0xFF50565F, TILE=0xFF343940, GOLD=0xFFFFD27A, LIGHT=0xFFECEFF1, MUTED=0xFFA9B0B9;
 private static final Gson GSON=new Gson();
 private ShopView view;
 private final Screen previous;
 private String category="",query="";
 private boolean buying=true,editing=false,availableOnly=false;
 private int sort=0;
 private int page=0,categoryPage=0,left,top,w,h,sidebar,columns,rows,perPage,tileW,tileH=64,gridX,gridY;
 private EditBox search;
 private List<ShopCommands.Offer> visible=List.of();
 private List<String> categories=List.of();
 private String pending="";
 private ShopScreen(ShopView view,Screen previous){super(Component.literal("WT Quest Shop"));this.view=view;this.previous=previous;}
 public static void receive(ShopPayload packet){
  Minecraft mc=Minecraft.getInstance();
  ShopView data;
  try{data=GSON.fromJson(packet.json(),ShopView.class);if(data==null||data.offers()==null||data.balances()==null)return;}catch(RuntimeException e){return;}
  CurrencyPresentation.update(data.currencies());
  if("currency_metadata".equals(data.status()))return;
  if(mc.screen instanceof ShopScreen shop){shop.view=data;shop.pending="";shop.rebuild();}
  else if(data.open() && mc.player!=null)mc.setScreen(new ShopScreen(data,mc.screen));
 }
 ShopSettings settings(){return view.settings()==null?ShopSettings.defaults():view.settings();}
 long balance(String id){return view.balances().getOrDefault(id,0L);}
 private boolean affordable(ShopCommands.Offer o){try{return PurchaseRules.costs(o.currency(),o.buy(),settings().rule(o.id())).entrySet().stream().allMatch(e->balance(e.getKey())>=e.getValue());}catch(RuntimeException e){return false;}}
 private ItemStack icon(String id){var key=ResourceLocation.tryParse(id);return key!=null&&BuiltInRegistries.ITEM.containsKey(key)?new ItemStack(BuiltInRegistries.ITEM.get(key)):ItemStack.EMPTY;}
 private int tint(String color){try{return 0xFF000000|Integer.parseInt(color.substring(1),16);}catch(RuntimeException e){return GOLD;}}
 java.util.List<EconomyConfig.Currency> currencies(){return view.currencies()==null?List.of():view.currencies();}
 String uniqueOfferId(String item){String base=item.substring(item.indexOf(':')+1).toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_]","_");if(base.length()>40)base=base.substring(0,40);if(base.isEmpty())base="offer";Set<String> ids=new HashSet<>();for(var o:view.offers())ids.add(o.id());String id=base;int n=2;while(ids.contains(id))id=base+"_"+n++;return id;}
 ItemStack currencyIcon(String id){return currencies().stream().filter(c->c.id().equals(id)).findFirst().map(c->{var key=ResourceLocation.tryParse(c.icon());return key!=null&&BuiltInRegistries.ITEM.containsKey(key)?new ItemStack(BuiltInRegistries.ITEM.get(key)):ItemStack.EMPTY;}).orElse(ItemStack.EMPTY);}
 private String restriction(ShopCommands.Offer o){return view.restrictions()==null?"":view.restrictions().getOrDefault(o.id(),"");}
 private boolean blocked(ShopCommands.Offer o){return !restriction(o).isEmpty()&&(buying||restriction(o).startsWith("Locked:"));}
 int currencyColor(String id){try{return 0xFF000000|Integer.parseInt(view.currencies().stream().filter(c->c.id().equals(id)).findFirst().orElseThrow().color().substring(1),16);}catch(Exception e){return GOLD;}}
 String currencyName(String id){return view.currencies()==null?id:view.currencies().stream().filter(c->c.id().equals(id)).map(EconomyConfig.Currency::name).findFirst().orElse(id);}
 private Component text(String s){return Component.literal(s);}
 void submit(String cmd){action(cmd);}
 private void action(String cmd){if(minecraft!=null&&minecraft.getConnection()!=null){pending="Waiting for server...";minecraft.getConnection().sendCommand(cmd);}}
 private void rebuild(){clearWidgets();init();}
 private List<ShopCommands.Offer> filter(){
  String q=query.toLowerCase(Locale.ROOT);
  var stream=view.offers().stream().filter(o->(category.isEmpty()||category.equals(o.category())) && (editing||(buying?o.buy()>0:o.sell()>0)) && (q.isEmpty()||o.item().toLowerCase(Locale.ROOT).contains(q)||stack(o).getHoverName().getString().toLowerCase(Locale.ROOT).contains(q)||o.id().contains(q)||settings().category(o.category()).name().toLowerCase(Locale.ROOT).contains(q)||currencyName(o.currency()).toLowerCase(Locale.ROOT).contains(q))).filter(o->editing||!availableOnly||(!blocked(o)&&(!buying||affordable(o))));
  if(sort==1)stream=stream.sorted(Comparator.comparing(o->stack(o).getHoverName().getString(),String.CASE_INSENSITIVE_ORDER));
  if(sort==2)stream=stream.sorted(Comparator.comparing((ShopCommands.Offer o)->o.currency()).thenComparingLong(o->buying?o.buy():o.sell()));
  return stream.toList();
 }
 private ItemStack stack(ShopCommands.Offer o){ResourceLocation id=ResourceLocation.tryParse(o.item());return id!=null&&BuiltInRegistries.ITEM.containsKey(id)?new ItemStack(BuiltInRegistries.ITEM.get(id),o.count()):ItemStack.EMPTY;}
 private Button button(int x,int y,int bw,int bh,String label,Runnable action){return addRenderableWidget(Button.builder(text(label),b->action.run()).bounds(x,y,bw,bh).build());}
 @Override protected void init(){
  w=Math.min(width-12,620);h=Math.min(height-12,360);left=(width-w)/2;top=(height-h)/2;
  sidebar=Math.min(116,Math.max(72,w/4));gridX=left+sidebar+10;gridY=top+92;
  int available=Math.max(1,w-sidebar-20);columns=Math.max(1,Math.min(4,available/96));tileW=available/columns;
  rows=Math.max(1,(h-123)/tileH);perPage=columns*rows;
  categories=view.offers().stream().map(ShopCommands.Offer::category).distinct().sorted().toList();
  int catRows=Math.max(1,(h-96)/22);int maxCatPage=Math.max(0,(categories.size()-1)/catRows);categoryPage=Math.min(categoryPage,maxCatPage);
  button(left+7,top+48,sidebar-10,20,"All items",()->{category="";page=0;rebuild();}).active=!category.isEmpty();
  for(int i=0;i<catRows&&categoryPage*catRows+i<categories.size();i++){
   String cat=categories.get(categoryPage*catRows+i);
   button(left+7,top+70+i*22,sidebar-10,20,font.plainSubstrByWidth(settings().category(cat).name(),sidebar-38),()->{category=cat;page=0;rebuild();}).active=!category.equals(cat);
  }
  button(left+7,top+h-25,(sidebar-12)/2,18,"<",()->{categoryPage--;rebuild();}).active=categoryPage>0;
  button(left+9+(sidebar-12)/2,top+h-25,(sidebar-12)/2,18,">",()->{categoryPage++;rebuild();}).active=categoryPage<maxCatPage;
  button(gridX,top+25,45,20,"Buy",()->{editing=false;buying=true;page=0;rebuild();}).active=editing||!buying;
  button(gridX+47,top+25,45,20,"Sell",()->{editing=false;buying=false;page=0;rebuild();}).active=editing||buying;
  button(left+w-27,top+5,20,18,"X",this::onClose);
  button(left+w-78,top+25,71,20,editing?"Currencies":"Refresh",()->{if(editing)minecraft.setScreen(new CurrencyListScreen(this,view.currencies()));else action("wtshop refresh");});
  if(view.admin()){button(left+7,top+25,sidebar-10,19,editing?"Done":"Edit mode",()->{editing=!editing;page=0;rebuild();});if(editing){button(gridX+94,top+25,40,20,"New",()->minecraft.setScreen(new EditorScreen(this,(ShopCommands.Offer)null)));}}
  button(gridX,top+70,Math.min(75,available/3),18,new String[]{"Default","Name","Price"}[sort],()->{sort=(sort+1)%3;page=0;rebuild();});
  button(gridX+Math.min(75,available/3)+2,top+70,Math.min(80,available/3),18,availableOnly?"Available":"All",()->{availableOnly=!availableOnly;page=0;rebuild();});
  button(left+w-Math.min(72,available/3)-8,top+70,Math.min(72,available/3),18,editing?"Settings":"Options",()->minecraft.setScreen(new ShopOptionsScreen(this,null,category,editing&&view.admin())));
  search=new EditBox(font,gridX,top+48,Math.max(30,available-2),18,text("Search items"));search.setMaxLength(80);search.setValue(query);search.setHint(text("Search items..."));addRenderableWidget(search);
  search.setResponder(s->{query=s;page=0;refreshOffers();});
  refreshOffers();
 }
 private final List<Button> tradeButtons=new ArrayList<>();
 private void refreshOffers(){
  for(Button b:tradeButtons)removeWidget(b);tradeButtons.clear();
  List<ShopCommands.Offer> all=filter();
  int pages=Math.max(1,(all.size()+perPage-1)/perPage);page=Math.max(0,Math.min(page,pages-1));
  visible=all.subList(Math.min(all.size(),page*perPage),Math.min(all.size(),(page+1)*perPage));
  for(int i=0;i<visible.size();i++){
   ShopCommands.Offer o=visible.get(i);int x=gridX+i%columns*tileW,y=gridY+i/columns*tileH;
   Button b=button(x+3,y+41,tileW-8,19,editing?"Edit":blocked(o)?(restriction(o).startsWith("Locked:")?"Locked":restriction(o).startsWith("Cooldown:")?"Cooldown":restriction(o).equals("Team unavailable")?"No team":"Sold out"):buying?"Buy":"Sell",()->{if(editing)minecraft.setScreen(new EditorScreen(this,o));else action("wtshop "+(buying?"buy ":"sell ")+o.id());});
   b.active=editing||(!blocked(o)&&(!buying||affordable(o)));tradeButtons.add(b);
  }
  Button prev=button(gridX,top+h-25,24,18,"<",()->{page--;refreshOffers();});prev.active=page>0;tradeButtons.add(prev);
  Button next=button(left+w-31,top+h-25,24,18,">",()->{page++;refreshOffers();});next.active=page+1<pages;tradeButtons.add(next);
 }
 @Override public void render(GuiGraphics g,int mouseX,int mouseY,float delta){
  g.fill(0,0,width,height,0xA0101114);
  g.fill(left,top,left+w,top+h,PANEL);g.renderOutline(left,top,w,h,EDGE);
  g.fill(left+1,top+1,left+w-1,top+23,0xFF30353D);
  g.fill(left+sidebar+2,top+24,left+sidebar+3,top+h-2,EDGE);
  g.renderItem(icon(settings().icon()),left+6,top+3);
  g.drawString(font,font.plainSubstrByWidth(settings().title(),95),left+24,top+8,LIGHT,false);
  int bx=left+122;
  for(var entry:new TreeMap<>(view.balances()).entrySet()){
   String label=entry.getValue()+" "+currencyName(entry.getKey());
   int remainingWidth=left+w-30-bx;
   if(remainingWidth<25)break;
   g.renderItem(currencyIcon(entry.getKey()),bx,top+3);
   String fitted=font.plainSubstrByWidth(label,remainingWidth-18);
   g.drawString(font,fitted,bx+18,top+8,currencyColor(entry.getKey()),false);
   bx+=18+font.width(fitted)+8;
  }
  if(!view.admin())g.drawString(font,"Categories",left+8,top+32,MUTED,false);
  ItemStack hovered=ItemStack.EMPTY;ShopCommands.Offer hoveredOffer=null;
  for(int i=0;i<visible.size();i++){
   ShopCommands.Offer o=visible.get(i);int x=gridX+i%columns*tileW,y=gridY+i/columns*tileH;ItemStack item=stack(o);
   g.fill(x,y,x+tileW-2,y+tileH-2,TILE);g.renderOutline(x,y,tileW-2,tileH-2,EDGE);
   g.renderItem(item,x+4,y+4);g.renderItemDecorations(font,item,x+4,y+4);
   g.drawString(font,font.plainSubstrByWidth(item.isEmpty()?o.item():item.getHoverName().getString(),tileW-27),x+24,y+7,LIGHT,false);
   g.drawString(font,font.plainSubstrByWidth((buying?o.buy():o.sell())+" "+currencyName(o.currency()),tileW-29),x+23,y+26,currencyColor(o.currency()),false);
   g.renderItem(currencyIcon(o.currency()),x+4,y+22);
   if(blocked(o))g.drawString(font,font.plainSubstrByWidth(restriction(o),tileW-10),x+5,y+34,0xFFFF9999,false);
   else if(buying&&!settings().rule(o.id()).costs().isEmpty())g.drawString(font,"+ extra costs",x+5,y+34,MUTED,false);
   if(mouseX>=x+4&&mouseX<x+tileW-2&&mouseY>=y+4&&mouseY<y+21){hovered=item;hoveredOffer=o;}
   if(mouseX>=x&&mouseX<x+tileW-2&&mouseY>=y+21&&mouseY<y+41)hoveredOffer=o;
  }
  if(visible.isEmpty())g.drawString(font,"No matching offers",gridX+5,gridY+10,MUTED,false);
  String status=pending.isEmpty()?view.status():pending;
  int pages=Math.max(1,(filter().size()+perPage-1)/perPage);
  g.drawCenteredString(font,(page+1)+"/"+pages+"  "+font.plainSubstrByWidth(status==null?"":status,Math.max(20,w-sidebar-100)),gridX+(w-sidebar-20)/2,top+h-20,MUTED);
  super.render(g,mouseX,mouseY,delta);
  int catRows=Math.max(1,(h-96)/22);for(int i=0;i<catRows&&categoryPage*catRows+i<categories.size();i++){var c=settings().category(categories.get(categoryPage*catRows+i));g.renderItem(icon(c.icon()),left+9,top+72+i*22);g.fill(left+sidebar-10,top+74+i*22,left+sidebar-5,top+86+i*22,tint(c.color()));}
  if(hoveredOffer!=null){var lines=new ArrayList<Component>();lines.add(hoveredOffer==null?Component.empty():stack(hoveredOffer).getHoverName());var o=hoveredOffer;var rule=settings().rule(o.id());Map<String,Long> prices=buying?PurchaseRules.costs(o.currency(),o.buy(),rule):Map.of(o.currency(),o.sell());for(var e:prices.entrySet())lines.add(Component.literal(e.getValue()+" "+currencyName(e.getKey())).withStyle(st->st.withColor(currencyColor(e.getKey())&0xFFFFFF)));if(!restriction(o).isEmpty())lines.add(Component.literal(restriction(o)));if(buying)lines.add(Component.literal("Limit scope: "+rule.scopeOrDefault()+" | Cooldown: "+rule.cooldown()+"s"));g.renderComponentTooltip(font,lines,mouseX,mouseY);}
  else if(!hovered.isEmpty())g.renderTooltip(font,hovered,mouseX,mouseY);
  else if(mouseY>=top&&mouseY<top+23&&mouseX>=left+122&&mouseX<left+w-28){var lines=new ArrayList<Component>();for(var e:new TreeMap<>(view.balances()).entrySet())lines.add(Component.literal(e.getValue()+" "+currencyName(e.getKey())).withStyle(st->st.withColor(currencyColor(e.getKey())&0xFFFFFF)));g.renderComponentTooltip(font,lines,mouseX,mouseY);}
 }
 @Override public void renderBackground(GuiGraphics g,int mx,int my,float dt){}
 @Override public boolean isPauseScreen(){return false;}
 @Override public void onClose(){if(minecraft!=null)minecraft.setScreen(previous);}
}
