package CoffeOrderingExample;

//concrete class for the cream decorater that will be used to add the cream to 
// the coffee and thus it will be used as a wrapper for the coffee class and thus it will be used as a decorator class
public class MilkDecorater extends DecoraterCoffee {
    public MilkDecorater(coffee coffeWrapper){
        super(coffeWrapper);
    }
    @Override
    public double getCost() {
        System.out.println("Adding Milk Cost: 0.2");
        return super.getCost() + 0.2;
    }
    
}
