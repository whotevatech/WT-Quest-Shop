package com.whotevatech.questshop;
import com.google.gson.*;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.*;
import net.minecraft.commands.*;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.*;
import net.minecraft.world.level.storage.LevelResource;
import java.nio.file.*;
import java.util.*;
import static net.minecraft.commands.Commands.*;
public final class ShopCommands {
 private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
 public record Offer(String id,String item,int count,String currency,long buy,long sell,String category,String unlock,String limitMode,int limitCount) {
 public Offer(String id,String item,int count,String currency,long buy,long sell,String category){this(id,item,count,currency,buy,sell,category,"","unlimited",1);}
 public String mode(){return limitMode==null?"unlimited":limitMode;}
 }
 private static final Offer[] DEFAULT = {new Offer("iron","minecraft:iron_ingot",16,"coins",50,20,"Resources"),new Offer("diamond","minecraft:diamond",4,"coins",250,100,"Resources"),new Offer("oak","minecraft:oak_log",16,"coins",20,8,"Blocks")};
 private static Path folder(CommandSourceStack s) throws Exception { Path p=s.getServer().getWorldPath(LevelResource.ROOT).resolve("wtquestshop"); Files.createDirectories(p); ShopTemplate.seed(p); return p; }
 private static Ledger load(Path p) throws Exception { Ledger l=new Ledger(); if(Files.exists(p)){ JsonObject o=JsonParser.parseString(Files.readString(p)).getAsJsonObject(); for(var e:o.entrySet()) l.restore(e.getKey(),e.getValue().getAsLong()); } return l; }
 private static void save(Path p,Ledger l) throws Exception { Path tmp=Files.createTempFile(p.getParent(),"ledger",".tmp"); try { Files.writeString(tmp,GSON.toJson(l.snapshot())); try(var channel=java.nio.channels.FileChannel.open(tmp,StandardOpenOption.WRITE)){channel.force(true);} Files.move(tmp,p,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE); } finally { Files.deleteIfExists(tmp); } }
 private static Offer[] offers(Path dir) throws Exception { Path p=dir.resolve("shop.json"); if(!Files.exists(p)) EconomyConfig.write(p,DEFAULT); Offer[] a=GSON.fromJson(Files.readString(p),Offer[].class); if(a==null || a.length>256) throw new IllegalArgumentException("Shop must contain at most 256 offers"); Set<String> ids=new HashSet<>(); for(Offer o:a) { EconomyConfig.validate(o); if(o==null || o.item==null || o.item.length()>256 || o.category==null || o.category.length()>64 || !valid(o.id)||!valid(o.currency)||!ids.add(o.id)||o.count<1||o.count>64||o.buy<0||o.sell<0||o.buy>Ledger.MAX||o.sell>Ledger.MAX) throw new IllegalArgumentException("Invalid offer configuration"); } return a; }
 private static boolean valid(String s){return s!=null && s.matches("[a-z0-9_]{1,48}");}
 private static String key(ServerPlayer p,String c){if(!valid(c)) throw new IllegalArgumentException("Invalid currency"); return p.getUUID()+":"+c;}
 @FunctionalInterface private interface Work { int run() throws Exception; }
 private static int run(CommandSourceStack s,Work w){try{return w.run();}catch(Exception e){s.sendFailure(Component.literal("WT Quest Shop: "+e.getMessage()));return 0;}}
 private static int fail(CommandSourceStack s,String msg){s.sendFailure(Component.literal(msg));return 0;}
 private static void say(CommandSourceStack s,String msg){s.sendSuccess(()->Component.literal(msg),false);}
 public static void register(CommandDispatcher<CommandSourceStack> d){
  var root=literal("wtshop").executes(c->run(c.getSource(),()->open(c.getSource(),true)));
  root.then(literal("chat").executes(c->run(c.getSource(),()->list(c.getSource()))));
  root.then(literal("refresh").executes(c->run(c.getSource(),()->open(c.getSource(),false))));
  root.then(literal("balance").executes(c->run(c.getSource(),()->allBalances(c.getSource()))).then(argument("currency",StringArgumentType.word()).suggests(ShopCommands::suggestCurrencies).executes(c->run(c.getSource(),()->{
   var s=c.getSource(); var p=s.getPlayerOrException(); String cur=StringArgumentType.getString(c,"currency");
   Path dir=folder(s);Ledger l=load(dir.resolve("balances.json"));initialize(dir,l,p,cur);say(s,EconomyConfig.currency(dir,cur).name()+": "+l.balance(key(p,cur))); return 1;
  }))));
  root.then(literal("buy").then(argument("offer",StringArgumentType.word()).suggests(ShopCommands::suggestOffers).executes(c->transact(c.getSource(),StringArgumentType.getString(c,"offer"),true))));
  root.then(literal("sell").then(argument("offer",StringArgumentType.word()).suggests(ShopCommands::suggestOffers).executes(c->transact(c.getSource(),StringArgumentType.getString(c,"offer"),false))));
  root.then(literal("grant").requires(s->s.hasPermission(2)).then(argument("player",EntityArgument.player()).then(argument("currency",StringArgumentType.word()).suggests(ShopCommands::suggestCurrencies).then(argument("amount",LongArgumentType.longArg(1,Ledger.MAX)).executes(c->run(c.getSource(),()->{
   var s=c.getSource(); Path path=folder(s).resolve("balances.json"); TradeJournal.requireClear(path.getParent()); Ledger l=load(path);
   initialize(folder(s),l,EntityArgument.getPlayer(c,"player"),StringArgumentType.getString(c,"currency"));
   if(!l.change(key(EntityArgument.getPlayer(c,"player"),StringArgumentType.getString(c,"currency")),LongArgumentType.getLong(c,"amount")))return fail(s,"Balance limit exceeded");
   save(path,l);say(s,"Currency granted");return 1;
  }))))));
  var admin=literal("admin").requires(s->s.hasPermission(2));
  admin.then(literal("offer").then(argument("data",StringArgumentType.greedyString()).executes(c->run(c.getSource(),()->editOffer(c.getSource(),StringArgumentType.getString(c,"data"))))));
  admin.then(literal("delete").then(argument("id",StringArgumentType.word()).executes(c->run(c.getSource(),()->deleteOffer(c.getSource(),StringArgumentType.getString(c,"id"))))));
  admin.then(literal("currency").then(argument("data",StringArgumentType.greedyString()).executes(c->run(c.getSource(),()->editCurrency(c.getSource(),StringArgumentType.getString(c,"data"))))));
  admin.then(literal("export").executes(c->run(c.getSource(),()->{
   var s=c.getSource();Path dir=folder(s);ShopTemplate.export(List.of(offers(dir)),EconomyConfig.currencies(dir),ShopSettings.read(dir));say(s,"Exported config/wtquestshop/template.json (no player data)");return 1;
  })));
  admin.then(literal("validate_template").executes(c->run(c.getSource(),()->{ShopTemplate t=ShopTemplate.read();say(c.getSource(),"Valid template: "+t.offers().size()+" offers, "+t.currencies().size()+" currencies");return 1;})));
  admin.then(literal("recovery_status").executes(c->run(c.getSource(),()->{
   Path dir=folder(c.getSource());say(c.getSource(),TradeJournal.pending(dir)?"Economy paused: inspect world/wtquestshop/pending-trade.json before restarting trades":"No pending trade");return 1;
  })));
  admin.then(literal("settings").then(argument("kind",StringArgumentType.word()).then(argument("data",StringArgumentType.greedyString()).executes(c->run(c.getSource(),()->editSettings(c.getSource(),StringArgumentType.getString(c,"kind"),StringArgumentType.getString(c,"data")))))));
  root.then(literal("exchange").then(argument("rate",StringArgumentType.word()).executes(c->run(c.getSource(),()->exchange(c.getSource(),StringArgumentType.getString(c,"rate"))))));
  root.then(literal("history").executes(c->run(c.getSource(),()->history(c.getSource(),c.getSource().getPlayerOrException().getUUID(),10))));
  admin.then(literal("history").then(argument("player",EntityArgument.player()).executes(c->run(c.getSource(),()->history(c.getSource(),EntityArgument.getPlayer(c,"player").getUUID(),20)))));
  root.then(admin);
  root.then(literal("charge").requires(s->s.hasPermission(2)).then(argument("player",EntityArgument.player()).then(argument("currency",StringArgumentType.word()).suggests(ShopCommands::suggestCurrencies).then(argument("amount",LongArgumentType.longArg(1,Ledger.MAX)).executes(c->run(c.getSource(),()->adjust(c.getSource(),EntityArgument.getPlayer(c,"player"),StringArgumentType.getString(c,"currency"),-LongArgumentType.getLong(c,"amount"))))))));
  var unlock=literal("unlock").requires(s->s.hasPermission(2));
  unlock.then(argument("player",EntityArgument.player()).then(argument("key",StringArgumentType.word()).executes(c->run(c.getSource(),()->setUnlock(c.getSource(),EntityArgument.getPlayer(c,"player"),StringArgumentType.getString(c,"key"),true)))));
  root.then(unlock);
  var lock=literal("lock").requires(s->s.hasPermission(2));
  lock.then(argument("player",EntityArgument.player()).then(argument("key",StringArgumentType.word()).executes(c->run(c.getSource(),()->setUnlock(c.getSource(),EntityArgument.getPlayer(c,"player"),StringArgumentType.getString(c,"key"),false)))));
  root.then(lock);
  d.register(root);
 }
 private static java.util.concurrent.CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> suggestCurrencies(com.mojang.brigadier.context.CommandContext<CommandSourceStack> c,com.mojang.brigadier.suggestion.SuggestionsBuilder b){
  try{return SharedSuggestionProvider.suggest(EconomyConfig.currencies(folder(c.getSource())).stream().map(EconomyConfig.Currency::id),b);}catch(Exception e){return b.buildFuture();}
 }
 private static java.util.concurrent.CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> suggestOffers(com.mojang.brigadier.context.CommandContext<CommandSourceStack> c,com.mojang.brigadier.suggestion.SuggestionsBuilder b){
  try{return SharedSuggestionProvider.suggest(Arrays.stream(offers(folder(c.getSource()))).map(Offer::id),b);}catch(Exception e){return b.buildFuture();}
 }
 private static int allBalances(CommandSourceStack s)throws Exception{
  ServerPlayer p=s.getPlayerOrException();Path dir=folder(s);Ledger l=load(dir.resolve("balances.json"));
  Set<String> ids=new TreeSet<>();for(var c:EconomyConfig.currencies(dir))ids.add(c.id());for(var o:offers(dir))ids.add(o.currency());
  for(String id:ids){initialize(dir,l,p,id);say(s,EconomyConfig.currency(dir,id).name()+": "+l.balance(key(p,id))+" ("+id+")");}return 1;
 }
 private static int setUnlock(CommandSourceStack s,ServerPlayer p,String unlock,boolean enabled)throws Exception{
  if(!valid(unlock))return fail(s,"Invalid unlock ID");Path path=folder(s).resolve("balances.json");TradeJournal.requireClear(path.getParent());Ledger l=load(path);
  l.restore(Progression.unlockKey(p.getUUID().toString(),unlock),enabled?1:0);save(path,l);say(s,enabled?"Shop access unlocked":"Shop access revoked");return 1;
 }
 private static String restriction(Ledger l,ServerPlayer p,Offer o,ShopSettings settings,java.time.Instant now){
  String player=p.getUUID().toString();
  if(o.unlock()!=null&&o.unlock().startsWith("quest:")){if(!QuestRequirements.unlocked(p,o.unlock()))return "Locked: complete FTB quest "+o.unlock().substring(6);}
  else if(Progression.locked(l,player,o.unlock()))return "Locked: "+o.unlock();
  var rule=settings.rule(o.id());return PurchaseRules.restriction(l,PurchaseRules.owner(rule,p.getUUID(),QuestRequirements.team(p)),o.id(),o.mode(),o.limitCount(),rule,now);
 }
 private static void initialize(Path dir,Ledger l,ServerPlayer p,String currency)throws Exception{
  String k=key(p,currency);
  var definition=EconomyConfig.currencies(dir).stream().filter(c->c.id().equals(currency)).findFirst().orElseThrow(()->new IllegalArgumentException("Unknown currency: "+currency));
  if(!l.snapshot().containsKey(k)){TradeJournal.requireClear(dir);l.restore(k,definition.startingBalance());save(dir.resolve("balances.json"),l);}
 }
 /** Trusted server-side integration entry point; never exposed as a client packet. */
 public static boolean grantQuestReward(ServerPlayer player,String currency,long amount){
  if(!player.server.isSameThread()||amount<1||amount>Ledger.MAX||!valid(currency))return false;
  var source=player.createCommandSourceStack();
  return run(source,()->adjust(source,player,currency,amount))==1;
 }
 public static boolean questBalance(ServerPlayer p,String cur,long amount){
  if(!p.server.isSameThread())return false;
  try{Path dir=folder(p.createCommandSourceStack());TradeJournal.requireClear(dir);Ledger l=load(dir.resolve("balances.json"));initialize(dir,l,p,cur);return QuestEconomy.enough(l,key(p,cur),amount);}
  catch(Exception e){return false;}
 }
 public static boolean submitQuestCurrency(ServerPlayer p,String cur,long amount,UUID team,long task){
  if(!p.server.isSameThread())return false;
  var source=p.createCommandSourceStack();
  return run(source,()->{
   Path dir=folder(source);TradeJournal.requireClear(dir);Path path=dir.resolve("balances.json");Ledger l=load(path);initialize(dir,l,p,cur);
   if(!QuestEconomy.submit(l,key(p,cur),QuestEconomy.receipt(team,task),amount))return fail(source,"Insufficient currency or submission already recorded");
   save(path,l);return 1;
  })==1;
 }
 public static EconomyConfig.Currency questCurrency(ServerPlayer p,String cur)throws Exception{return EconomyConfig.currency(folder(p.createCommandSourceStack()),cur);}
 private static int adjust(CommandSourceStack s,ServerPlayer p,String cur,long delta)throws Exception{
  Path dir=folder(s);TradeJournal.requireClear(dir);Ledger l=load(dir.resolve("balances.json"));initialize(dir,l,p,cur);
  if(!l.change(key(p,cur),delta))return fail(s,"Insufficient funds or balance limit");
  save(dir.resolve("balances.json"),l);say(s,"Balance updated");return 1;
 }
 private static int editOffer(CommandSourceStack s,String data)throws Exception{
  if(data.length()>2048)return fail(s,"Offer too large");Path dir=folder(s);TradeJournal.requireClear(dir);
  Offer o=GSON.fromJson(data,Offer.class);EconomyConfig.validate(o);
  if(EconomyConfig.currencies(dir).stream().noneMatch(c->c.id().equals(o.currency())))return fail(s,"Create the currency first");
  List<Offer> all=new ArrayList<>(List.of(offers(dir)));all.removeIf(a->a.id().equals(o.id()));all.add(o);
  if(all.size()>256)return fail(s,"Offer limit reached");
  ShopSettings.read(dir).validateReferences(all,EconomyConfig.currencies(dir));
  EconomyConfig.write(dir.resolve("shop.json"),all);say(s,"Offer saved");if(s.getEntity() instanceof ServerPlayer)snapshot(s,true,"Offer saved");return 1;
 }
 private static int deleteOffer(CommandSourceStack s,String id)throws Exception{
  Path dir=folder(s);TradeJournal.requireClear(dir);List<Offer> all=new ArrayList<>(List.of(offers(dir)));
  if(!all.removeIf(a->a.id().equals(id)))return fail(s,"Unknown offer");
  EconomyConfig.write(dir.resolve("shop.json"),all);say(s,"Offer deleted");if(s.getEntity() instanceof ServerPlayer)snapshot(s,true,"Offer deleted");return 1;
 }
 private static int editCurrency(CommandSourceStack s,String data)throws Exception{
  if(data.length()>1024)return fail(s,"Currency too large");Path dir=folder(s);TradeJournal.requireClear(dir);
  EconomyConfig.Currency c=GSON.fromJson(data,EconomyConfig.Currency.class);EconomyConfig.validate(c);
  var all=EconomyConfig.currencies(dir);all.removeIf(a->a.id().equals(c.id()));all.add(c);
  if(all.size()>64)return fail(s,"Currency limit reached");
  EconomyConfig.write(dir.resolve("currencies.json"),all);say(s,"Currency saved");for(ServerPlayer player:s.getServer().getPlayerList().getPlayers())syncCurrencyPresentation(player);if(s.getEntity() instanceof ServerPlayer)snapshot(s,true,"Currency saved");return 1;
 }
 private static int transact(CommandSourceStack s,String id,boolean buy){
  int result=run(s,()->trade(s,id,buy));
  run(s,()->snapshot(s,false,result==1?(buy?"Purchase complete":"Sale complete"):"Trade failed - see chat")?1:0);
  return result;
 }
 public static void syncCurrencyPresentation(ServerPlayer player){
  if(!ShopNetwork.available.test(player))return;
  try{
   var currencies=EconomyConfig.currencies(folder(player.createCommandSourceStack()));
   String json=GSON.toJson(new ShopView(List.of(),Map.of(),"currency_metadata",false,false,currencies,Map.of()));
   ShopNetwork.send.accept(player,new ShopPayload(json));
  }catch(Exception e){System.err.println("WT Quest Shop: currency sync failed: "+e.getMessage());}
 }
 private static int open(CommandSourceStack s,boolean open) throws Exception {
  if(!snapshot(s,open,"")) return open?list(s):0;
  return 1;
 }
 private static boolean snapshot(CommandSourceStack s,boolean open,String status) throws Exception {
  ServerPlayer player=s.getPlayerOrException();
  if(!ShopNetwork.available.test(player))return false;
  Path dir=folder(s); Ledger l=load(dir.resolve("balances.json")); Offer[] offers=offers(dir);
  Map<String,Long> balances=new TreeMap<>();
  var currencies=EconomyConfig.currencies(dir);for(var c:currencies){initialize(dir,l,player,c.id());balances.put(c.id(),l.balance(key(player,c.id())));}for(Offer o:offers){initialize(dir,l,player,o.currency);balances.put(o.currency,l.balance(key(player,o.currency)));}
  ShopSettings settings=ShopSettings.read(dir);settings.validateReferences(List.of(offers),currencies);
  Map<String,String> restrictions=new TreeMap<>();java.time.Instant now=java.time.Instant.now();for(Offer o:offers){String reason=restriction(l,player,o,settings,now);if(!reason.isEmpty())restrictions.put(o.id(),reason);}
  String json=GSON.toJson(new ShopView(List.of(offers),balances,status,open,s.hasPermission(2),currencies,restrictions,s.hasPermission(2)?settings:settings.publicView()));
  if(json.length()>ShopPayload.MAX_JSON)throw new IllegalArgumentException("Shop configuration exceeds screen data limit");
  ShopNetwork.send.accept(player,new ShopPayload(json));return true;
 }
 private static int list(CommandSourceStack s) throws Exception {
  s.getPlayerOrException();Path dir=folder(s);ShopSettings settings=ShopSettings.read(dir);say(s,"=== "+settings.title()+" ===");
  for(Offer o:offers(dir)){
   MutableComponent line=Component.literal(settings.category(o.category()).name()+" | "+o.count()+" x "+o.item()+" ");
   if(o.buy()>0){List<String> price=new ArrayList<>();for(var entry:PurchaseRules.costs(o.currency(),o.buy(),settings.rule(o.id())).entrySet())price.add(entry.getValue()+" "+EconomyConfig.currency(dir,entry.getKey()).name());line.append(Component.literal("[Buy "+String.join(" + ",price)+"] ").withStyle(st->st.withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND,"/wtshop buy "+o.id()))));}
   if(o.sell()>0)line.append(Component.literal("[Sell "+o.sell()+" "+EconomyConfig.currency(dir,o.currency()).name()+"]").withStyle(st->st.withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND,"/wtshop sell "+o.id()))));
   s.sendSuccess(()->line,false);
  }return 1;
 }
 private static int trade(CommandSourceStack s,String id,boolean buy) throws Exception {
  ServerPlayer p=s.getPlayerOrException();if(!s.getServer().isSameThread())return fail(s,"Server thread required");Path dir=folder(s);TradeJournal.requireClear(dir);ShopSettings settings=ShopSettings.read(dir);Offer o=Arrays.stream(offers(dir)).filter(a->a.id.equals(id)).findFirst().orElseThrow(()->new IllegalArgumentException("Unknown offer"));
  var rule=settings.rule(o.id());long price=buy?o.buy:o.sell;if(price<=0)return fail(s,"Trade disabled");ResourceLocation rid=ResourceLocation.tryParse(o.item);if(rid==null||!BuiltInRegistries.ITEM.containsKey(rid))return fail(s,"Unknown item");Item item=BuiltInRegistries.ITEM.get(rid);if(item==Items.AIR)return fail(s,"Invalid item");
  var inv=p.getInventory();Path path=dir.resolve("balances.json");Ledger l=load(path);String k=key(p,o.currency);initialize(dir,l,p,o.currency);java.time.Instant now=java.time.Instant.now();String reason=restriction(l,p,o,settings,now);if(reason.startsWith("Locked:")||(buy&&!reason.isEmpty()))return fail(s,reason);
  Map<String,Long> costs=buy?PurchaseRules.costs(o.currency(),price,rule):Map.of(o.currency(),price);
  Map<String,Long> deltas=new TreeMap<>(),beforeBalances=new TreeMap<>(),afterBalances=new TreeMap<>();
  for(var e:costs.entrySet()){initialize(dir,l,p,e.getKey());String wallet=key(p,e.getKey());beforeBalances.put(e.getKey(),l.balance(wallet));deltas.put(wallet,buy?-e.getValue():e.getValue());}
  long balanceBefore=beforeBalances.get(o.currency());
  List<ItemStack> after=new ArrayList<>();for(int i=0;i<36;i++)after.add(inv.getItem(i).copy());
  int remaining=o.count;ItemStack sample=new ItemStack(item);
  int itemsBefore=after.stream().filter(stack->ItemStack.isSameItemSameComponents(stack,sample)).mapToInt(ItemStack::getCount).sum();
  if(buy){for(int i=0;i<36&&remaining>0;i++){ItemStack stack=after.get(i);if(!stack.isEmpty()&&ItemStack.isSameItemSameComponents(stack,sample)){int n=Math.min(remaining,Math.max(0,stack.getMaxStackSize()-stack.getCount()));stack.grow(n);remaining-=n;}}for(int i=0;i<36&&remaining>0;i++)if(after.get(i).isEmpty()){int n=Math.min(remaining,sample.getMaxStackSize());after.set(i,new ItemStack(item,n));remaining-=n;}}
  else {for(int i=0;i<36&&remaining>0;i++){ItemStack stack=after.get(i);if(ItemStack.isSameItemSameComponents(stack,sample)){int n=Math.min(remaining,stack.getCount());stack.shrink(n);remaining-=n;}}}
  if(remaining!=0)return fail(s,buy?"Not enough inventory space":"Not enough matching items");
  String owner=PurchaseRules.owner(rule,p.getUUID(),QuestRequirements.team(p));
  String counter=!buy||Progression.period(o.mode(),now).isEmpty()?"":Progression.purchaseKey(owner,o.id(),o.mode(),now);
  long counterBefore=counter.isEmpty()?0:l.balance(counter);
  String cooldown=buy&&rule.cooldown()>0?PurchaseRules.cooldownKey(owner,o.id()):"";
  long cooldownBefore=cooldown.isEmpty()?0:l.balance(cooldown);
  if(buy?!PurchaseRules.purchase(l,owner,o.id(),o.mode(),o.limitCount(),rule,now,deltas):!l.changeAll(deltas))return fail(s,"Insufficient funds, limit or cooldown");
  for(String currency:costs.keySet())afterBalances.put(currency,l.balance(key(p,currency)));
  Map<String,Object> evidence=new LinkedHashMap<>();
  evidence.put("schema",2);evidence.put("transactionId",UUID.randomUUID().toString());evidence.put("costs",costs);evidence.put("balancesBefore",beforeBalances);evidence.put("balancesAfter",afterBalances);evidence.put("scope",owner);evidence.put("reward",buy?rule.command():"");evidence.put("timestamp",now.toString());evidence.put("player",p.getUUID().toString());evidence.put("offer",o.id());evidence.put("direction",buy?"BUY":"SELL");evidence.put("item",o.item());evidence.put("quantity",o.count());evidence.put("currency",o.currency());evidence.put("balanceBefore",balanceBefore);evidence.put("balanceAfter",l.balance(k));evidence.put("matchingItemsBefore",itemsBefore);evidence.put("matchingItemsAfter",itemsBefore+(buy?o.count():-o.count()));evidence.put("counterKey",counter);evidence.put("counterBefore",counterBefore);evidence.put("cooldownKey",cooldown);evidence.put("cooldownBefore",cooldownBefore);evidence.put("cooldownAfter",cooldown.isEmpty()?0:l.balance(cooldown));evidence.put("counterAfter",counter.isEmpty()?0:l.balance(counter));
  TradeJournal.begin(dir,GSON.toJson(evidence));
  try {
   restore(p,after);
   save(path,l);
   // Checkpoint Minecraft player/world data before clearing the unresolved marker.
   if(!s.getServer().saveEverything(true,true,true))throw new IllegalStateException("Minecraft save did not complete");
   // Never retry a command reward automatically; an interruption leaves the marker for review.
   if(buy&&!rule.command().isEmpty()){
    try{s.getServer().getCommands().performPrefixedCommand(p.createCommandSourceStack().withPermission(2),rule.command());evidence.put("rewardStatus","dispatched");}
    catch(Exception ex){evidence.put("rewardStatus","failed: "+ex.getClass().getSimpleName());}
    if(!s.getServer().saveEverything(true,true,true))throw new IllegalStateException("Reward checkpoint did not complete");
   }
   TransactionHistory.append(dir,p.getUUID(),new Gson().toJson(evidence));
   TradeJournal.finish(dir);
  }catch(Exception e){
   System.err.println("WT Quest Shop: unresolved trade for "+p.getUUID()+": "+e);
   throw new IllegalStateException("Trade outcome uncertain; economy paused for administrator review",e);
  }
  try{Files.writeString(dir.resolve("transactions.log"),now+" "+p.getUUID()+" "+(buy?"BUY":"SELL")+" "+o.id()+" "+o.count()+" "+price+" "+o.currency()+"\n",StandardOpenOption.CREATE,StandardOpenOption.APPEND);}catch(Exception e){System.err.println("WT Quest Shop: audit log write failed: "+e.getMessage());}
  say(s,(buy?"Purchased ":"Sold ")+o.count+" x "+o.item+" | Balance: "+l.balance(k)+" "+EconomyConfig.currency(dir,o.currency()).name());return 1;
 }
 private static int history(CommandSourceStack s,UUID player,int count)throws Exception{
  Path dir=folder(s);say(s,"Recent WT Quest Shop transactions");
  for(String line:TransactionHistory.recent(dir,player,count)){
   try{JsonObject entry=JsonParser.parseString(line).getAsJsonObject();say(s,entry.get("timestamp").getAsString()+" "+entry.get("direction").getAsString()+" "+entry.get("offer").getAsString()+" "+entry.get("costs")+(entry.has("credit")?" -> "+entry.get("credit"):""));}catch(RuntimeException e){say(s,"Unreadable history entry (see server log file)");}
  }return 1;
 }
 private static int exchange(CommandSourceStack s,String id)throws Exception{
  ServerPlayer p=s.getPlayerOrException();if(!s.getServer().isSameThread())return fail(s,"Server thread required");Path dir=folder(s);TradeJournal.requireClear(dir);
  var rate=ShopSettings.read(dir).rates().get(id);if(rate==null)return fail(s,"Unknown exchange rate");
  Path path=dir.resolve("balances.json");Ledger l=load(path);initialize(dir,l,p,rate.from());initialize(dir,l,p,rate.to());
  String from=key(p,rate.from()),to=key(p,rate.to());Map<String,Long> before=Map.of(rate.from(),l.balance(from),rate.to(),l.balance(to));
  if(!PurchaseRules.exchange(l,from,to,rate.debit(),rate.credit()))return fail(s,"Insufficient funds or balance limit");
  Map<String,Object> evidence=new LinkedHashMap<>();evidence.put("schema",2);evidence.put("transactionId",UUID.randomUUID().toString());evidence.put("timestamp",java.time.Instant.now().toString());evidence.put("player",p.getUUID().toString());evidence.put("direction","EXCHANGE");evidence.put("offer",id);evidence.put("costs",Map.of(rate.from(),rate.debit()));evidence.put("credit",Map.of(rate.to(),rate.credit()));evidence.put("balancesBefore",before);evidence.put("balancesAfter",Map.of(rate.from(),l.balance(from),rate.to(),l.balance(to)));
  TradeJournal.begin(dir,GSON.toJson(evidence));save(path,l);TransactionHistory.append(dir,p.getUUID(),new Gson().toJson(evidence));TradeJournal.finish(dir);
  say(s,"Exchanged "+rate.debit()+" "+EconomyConfig.currency(dir,rate.from()).name()+" for "+rate.credit()+" "+EconomyConfig.currency(dir,rate.to()).name());snapshot(s,false,"Exchange complete");return 1;
 }
 private static int editSettings(CommandSourceStack s,String kind,String raw)throws Exception{
  if(!s.hasPermission(2))return fail(s,"Permission denied");if(raw.length()>2048)return fail(s,"Settings too large");
  Path dir=folder(s);TradeJournal.requireClear(dir);ShopSettings old=ShopSettings.read(dir);JsonObject json=JsonParser.parseString(raw).getAsJsonObject();
  Map<String,ShopSettings.Category> cats=new HashMap<>(old.categories());Map<String,PurchaseRules.Rule> rules=new HashMap<>(old.rules());Map<String,ShopSettings.Rate> rates=new HashMap<>(old.rates());
  String title=old.title(),icon=old.icon();
  switch(kind){
   case "theme"->{title=json.get("title").getAsString();icon=json.get("icon").getAsString();}
   case "category"->{String id=json.get("id").getAsString();cats.put(id,GSON.fromJson(json,ShopSettings.Category.class));}
   case "rate"->{String id=json.get("id").getAsString();rates.put(id,GSON.fromJson(json,ShopSettings.Rate.class));}
   case "remove_rate"->rates.remove(json.get("id").getAsString());
   case "scope","cooldown","cost","reward"->{
    String id=json.get("id").getAsString();if(Arrays.stream(offers(dir)).noneMatch(o->o.id().equals(id)))return fail(s,"Unknown offer");
    var rule=old.rule(id);String scope=rule.scopeOrDefault(),reward=rule.command();long cooldown=rule.cooldown();Map<String,Long> extra=new HashMap<>(rule.costs());
    switch(kind){
     case "scope"->scope=json.get("value").getAsString();
     case "cooldown"->cooldown=json.get("value").getAsLong();
     case "reward"->reward=json.get("value").getAsString();
     case "cost"->{String cur=json.get("currency").getAsString();long amount=json.get("amount").getAsLong();if(amount==0)extra.remove(cur);else extra.put(cur,amount);}
    }
    rules.put(id,new PurchaseRules.Rule(scope,cooldown,extra,reward));
   }
   default->{return fail(s,"Unknown setting kind");}
  }
  ShopSettings next=new ShopSettings(title,icon,cats,rules,rates);ShopSettings.validate(next);next.validateReferences(List.of(offers(dir)),EconomyConfig.currencies(dir));EconomyConfig.write(dir.resolve("settings.json"),next);
  say(s,"Shop settings saved");if(s.getEntity() instanceof ServerPlayer)snapshot(s,true,"Settings saved");return 1;
 }
 private static void restore(ServerPlayer p,List<ItemStack> old){for(int i=0;i<old.size();i++)p.getInventory().setItem(i,old.get(i));p.getInventory().setChanged();p.containerMenu.broadcastChanges();}
}
