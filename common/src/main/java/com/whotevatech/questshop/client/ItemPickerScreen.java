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
 private String query="";private int page,x,y,w,rows;private List<Item> items=List.of();private final List<Button> choices=new ArrayList<>();
 public ItemPickerScreen(EditorScreen parent,int field){super(Component.literal("Select item"));this.parent=parent;this.field=field;}
 @Override protected void init(){choices.clear();w=Math.min(width-16,360);x=(width-w)/2;y=12;rows=Math.max(1,(height-82)/21);EditBox q=new EditBox(font,x,y+19,w,18,Component.literal("Search"));q.setValue(query);q.setHint(Component.literal("Search item name or ID"));addRenderableWidget(q);q.setResponder(v->{query=v;page=0;refresh();});refresh();}
 private Button button(int x,int y,int w,String name,Runnable r){return addRenderableWidget(Button.builder(Component.literal(name),b->r.run()).bounds(x,y,w,19).build());}
 private void refresh(){for(Button b:choices)removeWidget(b);choices.clear();String q=query.toLowerCase(Locale.ROOT);items=BuiltInRegistries.ITEM.stream().filter(i->i!=Items.AIR).filter(i->BuiltInRegistries.ITEM.getKey(i).toString().contains(q)||new ItemStack(i).getHoverName().getString().toLowerCase(Locale.ROOT).contains(q)).sorted(Comparator.comparing(i->BuiltInRegistries.ITEM.getKey(i).toString())).toList();int pages=Math.max(1,(items.size()+rows-1)/rows);page=Math.min(page,pages-1);for(int i=0;i<rows&&page*rows+i<items.size();i++){Item item=items.get(page*rows+i);String id=BuiltInRegistries.ITEM.getKey(item).toString();choices.add(button(x+23,y+42+i*21,w-23,font.plainSubstrByWidth(id,w-35),()->parent.picked(field,id)));}Button prev=button(x,height-24,45,"<",()->{page--;refresh();});prev.active=page>0;choices.add(prev);Button next=button(x+w-45,height-24,45,">",()->{page++;refresh();});next.active=page+1<pages;choices.add(next);choices.add(button(x+w/2-30,height-24,60,"Back",this::onClose));}
 @Override public void render(GuiGraphics g,int mx,int my,float dt){g.fill(0,0,width,height,0xE024272D);g.drawString(font,title,x,y,0xFFFFD27A,false);super.render(g,mx,my,dt);for(int i=0;i<rows&&page*rows+i<items.size();i++)g.renderItem(new ItemStack(items.get(page*rows+i)),x+2,y+43+i*21);}
 @Override public void onClose(){minecraft.setScreen(parent);}
 @Override public boolean isPauseScreen(){return false;}
}
