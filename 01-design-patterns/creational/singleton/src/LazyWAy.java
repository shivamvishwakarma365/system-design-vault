public class LazyWAy {
    //now there was a aissue witht he eager way that is we create the object or the isntance if the class
    //as we load the class that means even if we dont use the instance of the class we are creating the instance of the class
    //so to avoid that we can use the lazy way of creating the instance of the class
    private static LazyWAy instance;

    private LazyWAy() {
        // private constructor to prevent instantiation
    }
    public static LazyWAy getInstance() {
        if (instance == null) {
            instance = new LazyWAy();
            System.out.println("LazyWay instance created");
        }
        return instance;
    }

    //now this solves trhe issue with the eager but this creates another issue 
    //this code would work fine in a single threaded environment but in a multi threaded environment this would create multiple instances of the class
    //so to avoid that we can use the synchronized keyword to make sure that only one thread can access the getInstance method at a time
    
}
