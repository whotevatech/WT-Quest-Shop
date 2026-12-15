package com.whotevatech.questshop;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
@Mod("wtquestshop") public class NeoEntry {
 public NeoEntry(IEventBus bus){
  if(FMLEnvironment.dist==Dist.CLIENT)NeoClient.init();
  bus.addListener(this::registerPayload);
  bus.addListener(this::commonSetup);
  ShopNetwork.available=p->true;
  ShopNetwork.send=PacketDistributor::sendToPlayer;
  NeoForge.EVENT_BUS.addListener(this::commands);
  NeoForge.EVENT_BUS.addListener(this::login);
 }
 private void commonSetup(net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent event){
  event.enqueueWork(()->{
   var ftb=net.neoforged.fml.ModList.get().getModContainerById("ftbquests");
   if(ftb.isPresent()&&ftb.get().getModInfo().getVersion().toString().equals("2101.1.41"))com.whotevatech.questshop.ftb.NativeCurrencyReward.register();
  });
 }
 private void registerPayload(RegisterPayloadHandlersEvent event){
  event.registrar("2").playToClient(ShopPayload.TYPE,ShopPayload.CODEC,(payload,ctx)->{ctx.enqueueWork(()->ShopNetwork.receive.accept(payload));});
 }
 private void login(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent e){if(e.getEntity() instanceof net.minecraft.server.level.ServerPlayer p)ShopCommands.syncCurrencyPresentation(p);}
 private void commands(RegisterCommandsEvent e){ShopCommands.register(e.getDispatcher());}
}
