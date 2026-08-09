public class SyncWay {
    private static SyncWay instance;

    private SyncWay() {
        // private constructor to prevent instantiation
    }

    public static synchronized SyncWay getInstance() {
        if (instance == null) {
            instance = new SyncWay();
            System.out.println("SyncWay instance created");
        }
        return instance;
    }
    //now the issue with sync is even thugh the object is created still it would lock the mehtod for other thread s
    //too and htat is not good for performance so we can use double check locking to avoid that
    
}
