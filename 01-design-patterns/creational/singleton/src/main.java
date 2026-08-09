import java.util.*;
import java.util.concurrent.*;

public class main {
  
    public static void main(String[] args) throws Exception {

        //eager way of creating the instance of the class
        EagerWay eagerWay = EagerWay.getInstance();
        EagerWay eagerWay1 = EagerWay.getInstance();
        System.out.println(eagerWay);
        System.out.println(eagerWay1);
        System.out.println(eagerWay == eagerWay1); // true, both references point to the same instance

        //lazy way of creating the instance of the class
        LazyWAy lazyWay = LazyWAy.getInstance();
        LazyWAy lazyWay1 = LazyWAy.getInstance();
        System.out.println(lazyWay);
        System.out.println(lazyWay1);   
        System.out.println(lazyWay == lazyWay1); // true, both references point to the same instance
        
       
        //synchronized way of creating the instance of the class
        SyncWay syncWay = SyncWay.getInstance();
        SyncWay syncWay1 = SyncWay.getInstance();
        System.out.println(syncWay);
        System.out.println(syncWay1);
        System.out.println(syncWay == syncWay1); // true, both references point to the

        //double lock way of creating the instance of the class
        DoubleLockWay doubleLockWay = DoubleLockWay.getInstance();  
        DoubleLockWay doubleLockWay1 = DoubleLockWay.getInstance();
        System.out.println(doubleLockWay);
        System.out.println(doubleLockWay1);
        System.out.println(doubleLockWay == doubleLockWay1); // true, both references point to the same instance


        //Bill Pugh way of creating the instance of the class
        BillPughWay billPughWay = BillPughWay.getInstance();        
        BillPughWay billPughWay1 = BillPughWay.getInstance();
        System.out.println(billPughWay);
        System.out.println(billPughWay1);
        System.out.println(billPughWay == billPughWay1); // true,
    }
}