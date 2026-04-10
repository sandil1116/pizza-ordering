package model;

import java.util.List;

public class VegPizza extends Pizza {

    public VegPizza(Size size, Spiciness spiciness, List<String> left, List<String> right) {
        super(size, spiciness, left, right);
    }

    @Override
    protected double basePrice() {
        switch (getSize()) {
            case SMALL:  return 1200;
            case MEDIUM: return 1800;
            case LARGE:  return 2400;
            default:     return 1800;
        }
    }
}
