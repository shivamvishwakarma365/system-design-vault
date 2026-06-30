package CoffeOrderingExample;

public abstract class DecoraterCoffee implements coffee {
    coffee coffeeWrapper;

    public DecoraterCoffee(coffee coffeeWrapper) {
        this.coffeeWrapper = coffeeWrapper;
    }

    @Override
    public double getCost() {
        return coffeeWrapper.getCost();
    }
    
}
