public class BillPughWay {
    
    private BillPughWay() {
        // private constructor to prevent instantiation
    }

    private static class SingletonHelper {
        private static final BillPughWay INSTANCE = new BillPughWay();
    }

    public static BillPughWay getInstance() {
        return SingletonHelper.INSTANCE;
    }
    //we here use the the concept of java loading behaviour that guarantees that the static inner class will not be
    //  loaded until it is referenced, thus ensuring that the instance is created only when it is needed and also 
    // providing thread safety without the need for synchronized blocks.
    // This approach is considered the most efficient and widely used way to implement the 
    // Singleton pattern in Java.
}
