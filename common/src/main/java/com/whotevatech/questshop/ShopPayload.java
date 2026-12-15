package com.whotevatech.questshop;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
public record ShopPayload(String json) implements CustomPacketPayload {
 public static final int MAX_JSON=120000;
 public static final Type<ShopPayload> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("wtquestshop","shop_view_v3"));
 public static final StreamCodec<RegistryFriendlyByteBuf,ShopPayload> CODEC=new StreamCodec<>() {
  public ShopPayload decode(RegistryFriendlyByteBuf buf){return new ShopPayload(buf.readUtf(MAX_JSON));}
  public void encode(RegistryFriendlyByteBuf buf,ShopPayload payload){buf.writeUtf(payload.json(),MAX_JSON);}
 };
 @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
}
