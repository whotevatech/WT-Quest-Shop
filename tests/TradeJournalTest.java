import com.whotevatech.questshop.TradeJournal;
import java.nio.file.*;
public class TradeJournalTest {
 public static void main(String[] args)throws Exception{
  Path dir=Files.createTempDirectory("wt-journal-test");
  try{
   assert !TradeJournal.pending(dir);
   TradeJournal.requireClear(dir);
   TradeJournal.begin(dir,"{\"trade\":1}");
   assert TradeJournal.pending(dir);
   assert Files.readString(TradeJournal.path(dir)).equals("{\"trade\":1}");
   boolean blocked=false;
   try{TradeJournal.begin(dir,"other");}catch(IllegalStateException e){blocked=true;}
   assert blocked;
   assert Files.readString(TradeJournal.path(dir)).equals("{\"trade\":1}");
   TradeJournal.finish(dir);
   assert !TradeJournal.pending(dir);
   // A crash during the write can leave empty or partial evidence: still pause.
   Files.writeString(TradeJournal.path(dir),"");
   assert TradeJournal.pending(dir);
   blocked=false;
   try{TradeJournal.requireClear(dir);}catch(IllegalStateException e){blocked=true;}
   assert blocked;
   TradeJournal.finish(dir);
   TradeJournal.requireClear(dir);
   System.out.println("Trade journal tests passed");
  }finally{Files.deleteIfExists(TradeJournal.path(dir));Files.deleteIfExists(dir);}
 }
}
