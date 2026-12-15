package com.whotevatech.questshop.ftb;

import com.whotevatech.questshop.*;
import dev.ftb.mods.ftblibrary.config.ConfigGroup;
import dev.ftb.mods.ftblibrary.icon.Icon;
import dev.ftb.mods.ftbquests.quest.*;
import dev.ftb.mods.ftbquests.quest.task.*;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public final class NativeCurrencyTask extends Task {
 private static TaskType submission,balance;
 private final boolean spend;
 private String currency="coins";
 private long amount=100;
 public static void register(){
  submission=TaskTypes.register(ResourceLocation.fromNamespaceAndPath("wtquestshop","currency_submission"),(id,q)->new NativeCurrencyTask(id,q,true),()->Icon.getIcon("minecraft:item/gold_ingot"));
  balance=TaskTypes.register(ResourceLocation.fromNamespaceAndPath("wtquestshop","currency_balance"),(id,q)->new NativeCurrencyTask(id,q,false),()->Icon.getIcon("minecraft:item/gold_nugget"));
  QuestRequirements.installTeam(p->{var file=ServerQuestFile.INSTANCE;return file==null?null:file.getTeamData(p).map(TeamData::getTeamId).orElse(null);});
  QuestRequirements.install((p,id)->{
   ServerQuestFile file=ServerQuestFile.INSTANCE;
   if(file==null)return false;
   Quest quest=file.getQuest(id);
   return quest!=null&&quest.isValid()&&file.getTeamData(p).map(t->t.isCompleted(quest)).orElse(false);
  });
  System.out.println("WT Quest Shop: registered native FTB currency tasks and quest locks");
 }
 private NativeCurrencyTask(long id,Quest q,boolean spend){super(id,q);this.spend=spend;}
 @Override public TaskType getType(){return spend?submission:balance;}
 @Override public long getMaxProgress(){return 1;}
 @Override public boolean consumesResources(){return spend;}
 @Override public boolean checkOnLogin(){return false;}
 @Override public void writeData(CompoundTag nbt,HolderLookup.Provider provider){super.writeData(nbt,provider);nbt.putString("currency",currency);nbt.putLong("amount",amount);}
 @Override public void readData(CompoundTag nbt,HolderLookup.Provider provider){super.readData(nbt,provider);currency=nbt.getString("currency");amount=nbt.getLong("amount");}
 @Override public void writeNetData(RegistryFriendlyByteBuf buffer){super.writeNetData(buffer);buffer.writeUtf(currency,48);buffer.writeVarLong(amount);}
 @Override public void readNetData(RegistryFriendlyByteBuf buffer){super.readNetData(buffer);currency=buffer.readUtf(48);amount=buffer.readVarLong();}
 @Override public void fillConfigGroup(ConfigGroup config){
  super.fillConfigGroup(config);
  config.addString("currency",currency,v->{if(v.matches("[a-z0-9_]{1,48}"))currency=v;},"coins").setNameKey("wtquestshop.reward.currency");
  config.addLong("amount",amount,v->amount=v,100,1,Ledger.MAX).setNameKey("wtquestshop.reward.amount");
 }
 @Override public Component getAltTitle(){return Component.literal((spend?"Submit ":"Hold ")+amount+" "+CurrencyPresentation.name(currency)).withStyle(st->st.withColor(CurrencyPresentation.color(currency)));}
 @Override public net.minecraft.network.chat.MutableComponent getButtonText(){return Component.literal(Long.toString(amount));}
 @Override public Icon getAltIcon(){return CurrencyPresentation.definition(currency).map(c->dev.ftb.mods.ftblibrary.icon.ItemIcon.getItemIcon(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse(c.icon()))))).orElseGet(()->getType().getIconSupplier());}
 @Override public void submitTask(TeamData data,ServerPlayer player,ItemStack crafted){
  ServerQuestFile file=ServerQuestFile.INSTANCE;
  if(file==null||!isValid()||file.getTask(getId())!=this||data.getFile()!=file||file.getTeamData(player).orElse(null)!=data||data.isLocked()||data.getProgress(this)>=getMaxProgress()||data.isCompleted(this)||!data.canStartTasks(getQuest(),false)||!checkTaskSequence(data))return;
  if(amount<1||amount>Ledger.MAX)return;
  if(spend&&getQuest().canBeRepeated()){
   player.sendSystemMessage(Component.literal("WT Quest Shop: currency submission is not supported for repeatable quests"));return;
  }
  boolean accepted=spend?ShopCommands.submitQuestCurrency(player,currency,amount,data.getTeamId(),getId()):ShopCommands.questBalance(player,currency,amount);
  if(accepted){data.setProgress(this,getMaxProgress());file.saveNow();}
  else if(!spend)player.sendSystemMessage(Component.literal("WT Quest Shop: required balance not available"));
 }
}
