public class EagerWay {
    private static final EagerWay instance = new EagerWay();

    private EagerWay() {
        // private constructor to prevent instantiation
    }

    public static EagerWay getInstance() {
        System.out.println("EagerWay instance created");
        return instance;
    }
}
