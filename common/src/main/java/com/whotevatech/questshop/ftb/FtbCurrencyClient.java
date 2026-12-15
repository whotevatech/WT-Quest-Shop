package com.whotevatech.questshop.ftb;
import com.whotevatech.questshop.CurrencyPresentation;
import dev.ftb.mods.ftbquests.client.ClientQuestFile;
public final class FtbCurrencyClient {
 private FtbCurrencyClient(){}
 public static void install(){
  CurrencyPresentation.onChange(()->{if(ClientQuestFile.exists())ClientQuestFile.INSTANCE.clearCachedData();});
 }
}
