public class DoubleLockWay {
    private static volatile DoubleLockWay instance;
    //also we use volatile to overcome the memory issue that is in depth
    //volatile maintains the order of the instruction and also it will not cache the value in the thread local memory 
    // so that all the threads will see the same value of the variable

    //u can check the jvm doc we created


    private DoubleLockWay() {
        // private constructor to prevent instantiation
    }

    public static DoubleLockWay getInstance() {
        if (instance == null) {
            synchronized (DoubleLockWay.class) {
                if (instance == null) {
                    instance = new DoubleLockWay();
                    System.out.println("DoubleLockWay instance created");
                }
            }
        }
        return instance;
    }
    
}
