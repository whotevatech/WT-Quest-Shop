package com.whotevatech.questshop;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
public class FabricEntry implements ModInitializer {
 public void onInitialize() { CommandRegistrationCallback.EVENT.register((dispatcher, access, environment) -> ShopCommands.register(dispatcher)); }
}
