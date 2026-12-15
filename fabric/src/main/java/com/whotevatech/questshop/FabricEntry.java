package com.whotevatech.questshop;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
public class FabricEntry implements ModInitializer {
 public void onInitialize(){
  var ftb=net.fabricmc.loader.api.FabricLoader.getInstance().getModContainer("ftbquests");
  if(ftb.isPresent()&&ftb.get().getMetadata().getVersion().getFriendlyString().equals("2101.1.41"))com.whotevatech.questshop.ftb.NativeCurrencyReward.register();
  PayloadTypeRegistry.playS2C().register(ShopPayload.TYPE,ShopPayload.CODEC);
  ShopNetwork.available=p->ServerPlayNetworking.canSend(p,ShopPayload.TYPE);
  ShopNetwork.send=ServerPlayNetworking::send;
  net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents.JOIN.register((handler,sender,server)->ShopCommands.syncCurrencyPresentation(handler.player));
  CommandRegistrationCallback.EVENT.register((dispatcher,access,environment)->ShopCommands.register(dispatcher));
 }
}
