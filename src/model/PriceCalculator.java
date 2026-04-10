package model;

import java.util.Set;

public final class PriceCalculator {

    private PriceCalculator() {}

    public static double toppingsCost(Pizza pizza) {
        // Half-and-half: charge per UNIQUE topping used across both halves
        Set<String> unique = pizza.getAllUniqueToppings();
        double perTopping = (pizza instanceof VegPizza) ? 200 : 300;
        return unique.size() * perTopping;
    }

    public static double spicinessCost(Pizza.Spiciness s) {
        if (s == null) return 0;
        switch (s) {
            case NONE:   return 0;
            case MILD:   return 50;
            case MEDIUM: return 100;
            case HOT:    return 150;
            default:     return 0;
        }
    }
}
