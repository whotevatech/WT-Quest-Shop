package com.whotevatech.questshop;
import com.whotevatech.questshop.client.ShopScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
public class FabricClient implements ClientModInitializer {
 public void onInitializeClient(){ClientPlayNetworking.registerGlobalReceiver(ShopPayload.TYPE,(payload,context)->context.client().execute(()->ShopScreen.receive(payload)));}
}
