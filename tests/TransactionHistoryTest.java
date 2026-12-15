import com.whotevatech.questshop.*;
import java.nio.file.*;
import java.util.*;
public class TransactionHistoryTest {
 public static void main(String[] args)throws Exception{
  Path root=Files.createTempDirectory("wt-history");UUID a=UUID.randomUUID(),b=UUID.randomUUID();
  try{
   assert TransactionHistory.recent(root,a,10).isEmpty();
   TradeJournal.begin(root,"{\"id\":1}");
   assert TradeJournal.pending(root);
   TransactionHistory.append(root,a,"{\"id\":1}");
   TransactionHistory.append(root,b,"{\"id\":2}");
   TransactionHistory.append(root,a,"{\"id\":3}");
   assert TransactionHistory.recent(root,a,1).equals(List.of("{\"id\":3}"));
   assert TransactionHistory.recent(root,a,2).equals(List.of("{\"id\":3}","{\"id\":1}"));
   assert TransactionHistory.recent(root,b,10).equals(List.of("{\"id\":2}"));
   boolean blocked=false;try{TradeJournal.requireClear(root);}catch(IllegalStateException e){blocked=true;}assert blocked;
   TradeJournal.finish(root);assert !TradeJournal.pending(root);
   boolean rejected=false;try{TransactionHistory.append(root,a,"bad\nline");}catch(IllegalArgumentException e){rejected=true;}assert rejected;
   System.out.println("Transaction history tests passed");
  }finally{try(var paths=Files.walk(root)){for(Path p:paths.sorted(Comparator.reverseOrder()).toList())Files.deleteIfExists(p);}}
 }
}
