package com.whotevatech.questshop.client;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.List;
public final class ChoiceScreen extends Screen {
 private final EditorScreen parent; private final int field; private final List<String> choices; private int page;
 public ChoiceScreen(EditorScreen parent,int field,List<String> choices){super(Component.literal(field==3&&choices.stream().allMatch(v->v.startsWith("#"))?"Select colour":field==3?"Select currency":"Select purchase limit"));this.parent=parent;this.field=field;this.choices=List.copyOf(choices);}
 private Button button(int x,int y,int w,String label,Runnable run){return addRenderableWidget(Button.builder(Component.literal(label),b->run.run()).bounds(x,y,w,20).build());}
 @Override protected void init(){int w=Math.min(300,width-16),x=(width-w)/2,rows=Math.max(1,(height-65)/22);page=Math.max(0,Math.min(page,Math.max(0,(choices.size()-1)/rows)));for(int i=0;i<rows&&page*rows+i<choices.size();i++){String value=choices.get(page*rows+i);button(x,26+i*22,w,font.plainSubstrByWidth(parent.caption(field,value),w-48),()->parent.choose(field,value));}button(x,height-24,45,"<",()->{page--;clearWidgets();init();}).active=page>0;button(x+w-45,height-24,45,">",()->{page++;clearWidgets();init();}).active=(page+1)*rows<choices.size();button(x+w/2-35,height-24,70,"Back",this::onClose);}
 @Override public void render(GuiGraphics g,int mx,int my,float dt){g.fill(0,0,width,height,0xF024272D);g.drawCenteredString(font,title,width/2,8,0xFFFFD27A);super.render(g,mx,my,dt);int w=Math.min(300,width-16),x=(width-w)/2,rows=Math.max(1,(height-65)/22);for(int i=0;i<rows&&page*rows+i<choices.size();i++){String value=choices.get(page*rows+i);if(parent.currencyChoice(field)){g.renderItem(parent.choiceIcon(value),x+3,28+i*22);g.fill(x+w-12,31+i*22,x+w-5,41+i*22,parent.choiceColor(value));}else if(value.matches("#[0-9a-fA-F]{6}"))g.fill(x+5,30+i*22,x+15,40+i*22,0xFF000000|Integer.parseInt(value.substring(1),16));}}
 @Override public void renderBackground(GuiGraphics g,int mx,int my,float dt){}
 @Override public void onClose(){minecraft.setScreen(parent);}
 @Override public boolean isPauseScreen(){return false;}
}
