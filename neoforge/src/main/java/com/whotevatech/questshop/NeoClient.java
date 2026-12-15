package com.whotevatech.questshop;
import com.whotevatech.questshop.client.ShopScreen;
final class NeoClient {
 static void init(){
  ShopNetwork.receive=ShopScreen::receive;
  var ftb=net.neoforged.fml.ModList.get().getModContainerById("ftbquests");
  if(ftb.isPresent()&&ftb.get().getModInfo().getVersion().toString().equals("2101.1.41"))com.whotevatech.questshop.ftb.FtbCurrencyClient.install();
  net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(NeoClient::logout);
 }
 private static void logout(net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut event){CurrencyPresentation.update(java.util.List.of());}
}
