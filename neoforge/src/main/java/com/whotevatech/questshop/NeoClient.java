package com.whotevatech.questshop;
import com.whotevatech.questshop.client.ShopScreen;
final class NeoClient {
 static void init(){ShopNetwork.receive=ShopScreen::receive;}
}
