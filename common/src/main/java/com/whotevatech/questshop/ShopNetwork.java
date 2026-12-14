package com.whotevatech.questshop;
import java.util.function.*;
import net.minecraft.server.level.ServerPlayer;
public final class ShopNetwork {
 private ShopNetwork(){}
 public static Predicate<ServerPlayer> available=p->false;
 public static BiConsumer<ServerPlayer,ShopPayload> send=(p,data)->{};
 public static Consumer<ShopPayload> receive=data->{};
}
