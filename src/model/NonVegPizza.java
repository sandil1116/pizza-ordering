package model;

import java.util.List;

public class NonVegPizza extends Pizza {

    public NonVegPizza(Size size, Spiciness spiciness, List<String> left, List<String> right) {
        super(size, spiciness, left, right);
    }

    @Override
    protected double basePrice() {
        switch (getSize()) {
            case SMALL:  return 1500;
            case MEDIUM: return 2100;
            case LARGE:  return 2800;
            default:     return 2100;
        }
    }
}
