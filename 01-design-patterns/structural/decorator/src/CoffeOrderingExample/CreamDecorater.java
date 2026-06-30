package CoffeOrderingExample;

//concrete class
public class CreamDecorater extends DecoraterCoffee {
    public CreamDecorater(coffee coffeWrapper){
        super(coffeWrapper);
    }
    @Override
    public double getCost() {
        System.out.println("Adding Cream Cost: 0.5");
        return super.getCost() + 0.5;
    }
}
