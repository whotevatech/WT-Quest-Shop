import com.whotevatech.questshop.*;
import java.util.UUID;
public class QuestEconomyTest{
 public static void main(String[] args){
  assert QuestEconomy.validRequirement(null);
  assert QuestEconomy.validRequirement("");
  assert QuestEconomy.validRequirement("phase_1");
  assert QuestEconomy.validRequirement("quest:FFFFFFFFFFFFFFFF");
  assert QuestEconomy.questId("quest:FFFFFFFFFFFFFFFF")==-1L;
  assert !QuestEconomy.validRequirement("quest:0");
  assert !QuestEconomy.validRequirement("quest:12345678901234567");
  assert !QuestEconomy.validRequirement("quest:bad!");
  assert !QuestEconomy.validRequirement("quest:");
  Ledger l=new Ledger();String wallet="p:coins",other="q:coins";
  UUID team=UUID.fromString("00000000-0000-0000-0000-000000000001");
  String receipt=QuestEconomy.receipt(team,42);
  l.restore(wallet,100);l.restore(other,100);
  assert QuestEconomy.enough(l,wallet,100);
  assert l.balance(wallet)==100;
  assert !QuestEconomy.submit(l,wallet,receipt,101);
  assert !QuestEconomy.submit(l,wallet,receipt,0);
  assert !QuestEconomy.submit(l,wallet,receipt,-1);
  assert !QuestEconomy.submit(l,wallet,receipt,Long.MAX_VALUE);
  assert l.balance(wallet)==100&&l.balance(receipt)==0;
  assert QuestEconomy.submit(l,wallet,receipt,70);
  assert l.balance(wallet)==30&&l.balance(receipt)==1;
  assert !QuestEconomy.submit(l,other,receipt,70);
  assert l.balance(other)==100;
  Ledger reloaded=new Ledger();l.snapshot().forEach(reloaded::restore);
  assert !QuestEconomy.submit(reloaded,wallet,receipt,1);
  assert reloaded.balance(wallet)==30;
  assert QuestEconomy.submit(reloaded,other,QuestEconomy.receipt(team,43),100);
  assert reloaded.balance(other)==0;
  assert reloaded.balance(wallet)==30;
  System.out.println("Quest economy tests passed");
 }
}
