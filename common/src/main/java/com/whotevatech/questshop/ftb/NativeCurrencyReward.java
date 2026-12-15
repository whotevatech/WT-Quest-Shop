package com.whotevatech.questshop.ftb;

import com.whotevatech.questshop.Ledger;
import com.whotevatech.questshop.ShopCommands;
import dev.ftb.mods.ftblibrary.config.ConfigGroup;
import dev.ftb.mods.ftblibrary.icon.Icon;
import dev.ftb.mods.ftbquests.quest.Quest;
import dev.ftb.mods.ftbquests.quest.reward.Reward;
import dev.ftb.mods.ftbquests.quest.reward.RewardType;
import dev.ftb.mods.ftbquests.quest.reward.RewardTypes;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public final class NativeCurrencyReward extends Reward {
 private static RewardType type;
 private String currency="coins";
 private long amount=100;
 public static void register(){
  type=RewardTypes.register(ResourceLocation.fromNamespaceAndPath("wtquestshop","currency"),NativeCurrencyReward::new,()->Icon.getIcon("minecraft:item/gold_nugget"));
  NativeCurrencyTask.register();
  System.out.println("WT Quest Shop: registered native FTB currency reward");
 }
 public NativeCurrencyReward(long id,Quest quest){super(id,quest);}
 @Override public RewardType getType(){return type;}
 @Override public void writeData(CompoundTag tag,HolderLookup.Provider provider){
  super.writeData(tag,provider);tag.putString("currency",currency);tag.putLong("amount",amount);
 }
 @Override public void readData(CompoundTag tag,HolderLookup.Provider provider){
  super.readData(tag,provider);currency=tag.getString("currency");amount=tag.getLong("amount");
 }
 @Override public void writeNetData(RegistryFriendlyByteBuf buffer){
  super.writeNetData(buffer);buffer.writeUtf(currency,48);buffer.writeVarLong(amount);
 }
 @Override public void readNetData(RegistryFriendlyByteBuf buffer){
  super.readNetData(buffer);currency=buffer.readUtf(48);amount=buffer.readVarLong();
 }
 @Override public void fillConfigGroup(ConfigGroup group){
  super.fillConfigGroup(group);
  group.addString("currency",currency,v->{if(v.matches("[a-z0-9_]{1,48}"))currency=v;},"coins").setNameKey("wtquestshop.reward.currency");
  group.addLong("amount",amount,v->amount=v,100,1,Ledger.MAX).setNameKey("wtquestshop.reward.amount");
 }
 @Override public boolean claim(ServerPlayer player,boolean notify){
  // FTB owns reward eligibility and claim tracking; WT owns the validated ledger change.
  return ShopCommands.grantQuestReward(player,currency,amount);
 }
 @Override public Component getAltTitle(){return Component.literal("+"+amount+" "+com.whotevatech.questshop.CurrencyPresentation.name(currency)+" (WT Quest Shop)").withStyle(st->st.withColor(com.whotevatech.questshop.CurrencyPresentation.color(currency)));}
 @Override public Icon getAltIcon(){return com.whotevatech.questshop.CurrencyPresentation.definition(currency).map(c->dev.ftb.mods.ftblibrary.icon.ItemIcon.getItemIcon(new net.minecraft.world.item.ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse(c.icon()))))).orElseGet(()->getType().getIconSupplier());}
 @Override public String getButtonText(){return "+"+amount;}
}
