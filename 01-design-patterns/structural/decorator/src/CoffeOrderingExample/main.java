package CoffeOrderingExample;

public class main {
    public static void main(String[] args) {
        coffee baseCoffee = new BaseSimpleCoffee();
        System.out.println("Total Cost: " + baseCoffee.getCost());

        coffee milkCoffee = new MilkDecorater(baseCoffee);
        System.out.println("Total Cost: " + milkCoffee.getCost());

        coffee creamMilkCoffee = new CreamDecorater(milkCoffee);
        System.out.println("Total Cost: " + creamMilkCoffee.getCost());
    }
    
}
