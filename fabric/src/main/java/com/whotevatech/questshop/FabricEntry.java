package com.whotevatech.questshop;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
public class FabricEntry implements ModInitializer {
 public void onInitialize(){
  PayloadTypeRegistry.playS2C().register(ShopPayload.TYPE,ShopPayload.CODEC);
  ShopNetwork.available=p->ServerPlayNetworking.canSend(p,ShopPayload.TYPE);
  ShopNetwork.send=ServerPlayNetworking::send;
  CommandRegistrationCallback.EVENT.register((dispatcher,access,environment)->ShopCommands.register(dispatcher));
 }
}
