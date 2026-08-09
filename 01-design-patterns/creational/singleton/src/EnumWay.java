public enum EnumWay {
    INSTANCE;

    // Add any methods you need for the singleton instance here
    public void someMethod() {
        // Implementation of the method
    }

    //so enum has a concept that each const has a sepreate instance and the enum constructor
    //  is called only once for each constant, 
    // thus ensuring that the singleton instance is created only once and is thread-safe by default
    // . This approach is considered the most effective and recommended way to implement the Singleton pattern in Java.
    // it is lazy but noit the bill pugh way as it doesn not provide a method to create the object
    // when u use it or refer it it is created and it is thread safe as well. 
    // It is also immune to serialization and reflection attacks.
}
