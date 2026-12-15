import com.whotevatech.questshop.*;
import java.time.Instant;
public class ProgressionTest {
 public static void main(String[] args){
  Ledger l=new Ledger();Instant a=Instant.parse("2026-12-13T23:59:59Z"),b=Instant.parse("2026-12-14T00:00:00Z");
  assert Progression.period("daily",a).equals("2026-12-13");
  assert Progression.period("weekly",a).equals("2026-12-07");
  assert Progression.period("weekly",b).equals("2026-12-14");
  assert Progression.locked(l,"p","phase1");
  l.restore(Progression.unlockKey("p","phase1"),1);
  assert !Progression.locked(l,"p","phase1");
  assert Progression.locked(l,"q","phase1");
  for(String mode:new String[]{"daily","weekly","once"}){
   String key=Progression.purchaseKey("p","bee",mode,a);
   l.restore(key,1);
   assert Progression.limited(l,"p","bee",mode,1,a);
   assert !Progression.limited(l,"q","bee",mode,1,a);
   assert Progression.limited(l,"p","bee",mode,1,b)==mode.equals("once");
  }
  assert !Progression.limited(l,"p","bee","unlimited",1,b);
  Ledger restored=new Ledger();l.snapshot().forEach(restored::restore);
  assert !Progression.locked(restored,"p","phase1");
  assert Progression.limited(restored,"p","bee","once",1,b);
  System.out.println("Progression tests passed");
 }
}
