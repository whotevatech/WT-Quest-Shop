package com.whotevatech.questshop.client;
import com.whotevatech.questshop.EconomyConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.*;
public final class CurrencyListScreen extends Screen {
 private final ShopScreen parent;private final List<EconomyConfig.Currency> currencies;private int page=0;
 public CurrencyListScreen(ShopScreen p,List<EconomyConfig.Currency> c){super(Component.literal("Currency Manager"));parent=p;currencies=c==null?List.of():c;}
 private Button button(int x,int y,int w,String s,Runnable r){return addRenderableWidget(Button.builder(Component.literal(s),b->r.run()).bounds(x,y,w,20).build());}
 @Override protected void init(){int w=Math.min(300,width-16),x=(width-w)/2,rows=Math.max(1,(height-75)/22);for(int i=0;i<rows&&page*rows+i<currencies.size();i++){var c=currencies.get(page*rows+i);button(x,28+i*22,w,font.plainSubstrByWidth(c.name()+" ("+c.id()+")",w-50),()->minecraft.setScreen(new EditorScreen(parent,c)));}button(x,height-45,w,"New currency",()->minecraft.setScreen(new EditorScreen(parent,(EconomyConfig.Currency)null)));button(x,height-23,50,"<",()->{page--;clearWidgets();init();}).active=page>0;button(x+w-50,height-23,50,">",()->{page++;clearWidgets();init();}).active=(page+1)*rows<currencies.size();button(x+w/2-35,height-23,70,"Back",this::onClose);}
 @Override public void render(GuiGraphics g,int mx,int my,float dt){g.fill(0,0,width,height,0xE024272D);g.drawCenteredString(font,title,width/2,9,0xFFFFD27A);super.render(g,mx,my,dt);int w=Math.min(300,width-16),x=(width-w)/2,rows=Math.max(1,(height-75)/22);for(int i=0;i<rows&&page*rows+i<currencies.size();i++){var c=currencies.get(page*rows+i);g.renderItem(parent.currencyIcon(c.id()),x+3,30+i*22);g.fill(x+w-12,33+i*22,x+w-5,43+i*22,parent.currencyColor(c.id()));}}
 @Override public void onClose(){minecraft.setScreen(parent);}
 @Override public void renderBackground(GuiGraphics g,int mx,int my,float dt){}
 @Override public boolean isPauseScreen(){return false;}
}
