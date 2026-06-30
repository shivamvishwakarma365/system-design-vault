package CoffeOrderingExample;

//base class for the coffee that will be used to create the base coffee and
//  thus it will be used as a concrete class
public class BaseSimpleCoffee implements coffee {
    @Override
    public double getCost() {
        System.out.println("Base Coffee Cost: 1.0");
        return 1.0;
    }
    
}
