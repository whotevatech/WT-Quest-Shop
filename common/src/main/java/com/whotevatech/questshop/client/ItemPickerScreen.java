package com.whotevatech.questshop.client;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import java.util.*;
public final class ItemPickerScreen extends Screen {
 private final EditorScreen parent;private final int field;
 private String query="";private int page,x,y,w,rows,cols;private boolean inventory=false;
 private List<Entry> items=List.of(),catalog=List.of();
 private Button prev,next;
 private record Entry(Item item,String id,String name){}
 public ItemPickerScreen(EditorScreen parent,int field){super(Component.literal("Select item"));this.parent=parent;this.field=field;}
 @Override protected void init(){
  w=Math.min(width-16,520);x=(width-w)/2;y=12;cols=Math.max(1,w/22);rows=Math.max(1,(height-92)/22);
  catalog=BuiltInRegistries.ITEM.stream().filter(i->i!=Items.AIR).map(i->new Entry(i,BuiltInRegistries.ITEM.getKey(i).toString(),new ItemStack(i).getHoverName().getString())).toList();
  EditBox q=new EditBox(font,x,y+18,w,18,Component.literal("Search"));q.setValue(query);q.setHint(Component.literal("Search name or @mod"));addRenderableWidget(q);q.setResponder(v->{query=v;page=0;refresh();});
  button(x,y+39,80,inventory?"All items":"Inventory",()->{inventory=!inventory;page=0;clearWidgets();init();});
  prev=button(x,height-24,40,"<",()->{page--;refresh();});
  next=button(x+w-40,height-24,40,">",()->{page++;refresh();});
  button(x+w/2-30,height-24,60,"Back",this::onClose);refresh();
 }
 private Button button(int x,int y,int w,String name,Runnable r){return addRenderableWidget(Button.builder(Component.literal(name),b->r.run()).bounds(x,y,w,19).build());}
 private int pages(){return Math.max(1,(items.size()+rows*cols-1)/(rows*cols));}
 private void refresh(){
  String q=query.trim().toLowerCase(Locale.ROOT);
  Set<Item> held=new HashSet<>();if(inventory&&minecraft.player!=null)for(int i=0;i<minecraft.player.getInventory().getContainerSize();i++)held.add(minecraft.player.getInventory().getItem(i).getItem());
  items=catalog.stream().filter(e->!inventory||held.contains(e.item())).filter(e->{for(String term:q.split("\\s+")){if(term.startsWith("@")){if(!e.id().split(":",2)[0].contains(term.substring(1)))return false;}else if(!e.id().contains(term)&&!e.name().toLowerCase(Locale.ROOT).contains(term))return false;}return true;}).sorted(Comparator.<Entry>comparingInt(e->e.name().equalsIgnoreCase(q)?0:e.name().toLowerCase(Locale.ROOT).startsWith(q)?1:2).thenComparing(Entry::name).thenComparing(Entry::id)).toList();
  page=Math.max(0,Math.min(page,pages()-1));prev.active=page>0;next.active=page+1<pages();
 }
 private int index(double mx,double my){if(mx<x||my<y+62||mx>=x+cols*22||my>=y+62+rows*22)return -1;int i=page*rows*cols+(int)((my-y-62)/22)*cols+(int)((mx-x)/22);return i<items.size()?i:-1;}
 @Override public boolean mouseClicked(double mx,double my,int button){int i=index(mx,my);if(button==0&&i>=0){parent.picked(field,items.get(i).id());return true;}return super.mouseClicked(mx,my,button);}
 @Override public boolean mouseScrolled(double mx,double my,double dx,double dy){if(dy==0)return false;page+=dy<0?1:-1;refresh();return true;}
 @Override public void render(GuiGraphics g,int mx,int my,float dt){
  g.fill(0,0,width,height,0xE024272D);g.drawString(font,title,x,y,0xFFFFD27A,false);
  g.drawString(font,items.size()+" items | "+(page+1)+"/"+pages(),x+86,y+44,0xFFECEFF1,false);
  int hovered=index(mx,my);
  for(int i=0;i<rows*cols&&page*rows*cols+i<items.size();i++){int idx=page*rows*cols+i,px=x+i%cols*22,py=y+62+i/cols*22;g.fill(px,py,px+21,py+21,idx==hovered?0xFF66717D:0xFF343940);g.renderOutline(px,py,21,21,0xFF50565F);g.renderItem(new ItemStack(items.get(idx).item()),px+2,py+2);}
  super.render(g,mx,my,dt);
  if(hovered>=0)g.renderTooltip(font,new ItemStack(items.get(hovered).item()),mx,my);
 }
 @Override public void renderBackground(GuiGraphics g,int mx,int my,float dt){}
 @Override public void onClose(){minecraft.setScreen(parent);}
 @Override public boolean isPauseScreen(){return false;}
}
