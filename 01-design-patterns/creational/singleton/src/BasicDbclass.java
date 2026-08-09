public class BasicDbclass {
    String name;

    public BasicDbclass() {
        this.name = "Default";
        //we always add a no param constrcer as in to make sure other framework can use this class as well like for testing 
        // or for other framework which needs a no param constructor to create an instance of this class
    }
    public BasicDbclass(String name) {
        this.name = name;
    }
    public String getName() {
        return name;
    }
    

}
