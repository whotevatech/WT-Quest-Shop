package com.whotevatech.questshop;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
@Mod("wtquestshop") public class NeoEntry {
 public NeoEntry() { NeoForge.EVENT.addListener(this::commands); }
 private void commands(RegisterCommandsEvent e) { ShopCommands.register(e.getDispatcher()); }
}
