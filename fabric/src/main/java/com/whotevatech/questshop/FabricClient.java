package com.whotevatech.questshop;
import com.whotevatech.questshop.client.ShopScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
public class FabricClient implements ClientModInitializer {
 public void onInitializeClient(){
  var ftb=net.fabricmc.loader.api.FabricLoader.getInstance().getModContainer("ftbquests");
  if(ftb.isPresent()&&ftb.get().getMetadata().getVersion().getFriendlyString().equals("2101.1.41"))com.whotevatech.questshop.ftb.FtbCurrencyClient.install();
  net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.DISCONNECT.register((handler,client)->client.execute(()->CurrencyPresentation.update(java.util.List.of())));
  ClientPlayNetworking.registerGlobalReceiver(ShopPayload.TYPE,(payload,context)->context.client().execute(()->ShopScreen.receive(payload)));}
}
