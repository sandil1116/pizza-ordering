package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public abstract class Pizza implements Orderable {

    public enum Size { SMALL, MEDIUM, LARGE }
    public enum Spiciness { NONE, MILD, MEDIUM, HOT }

    private Size size;
    private Spiciness spiciness;
    private List<String> leftHalfToppings;
    private List<String> rightHalfToppings;

    protected Pizza(Size size, Spiciness spiciness,
                    List<String> leftHalfToppings,
                    List<String> rightHalfToppings) {

        if (size == null) throw new IllegalArgumentException("Size cannot be null");
        if (spiciness == null) throw new IllegalArgumentException("Spiciness cannot be null");

        this.size = size;
        this.spiciness = spiciness;
        this.leftHalfToppings = leftHalfToppings != null ? new ArrayList<String>(leftHalfToppings) : new ArrayList<String>();
        this.rightHalfToppings = rightHalfToppings != null ? new ArrayList<String>(rightHalfToppings) : new ArrayList<String>();
    }

    public Size getSize() { return size; }
    public void setSize(Size size) {
        if (size == null) throw new IllegalArgumentException("Size cannot be null");
        this.size = size;
    }

    public Spiciness getSpiciness() { return spiciness; }
    public void setSpiciness(Spiciness spiciness) {
        if (spiciness == null) throw new IllegalArgumentException("Spiciness cannot be null");
        this.spiciness = spiciness;
    }

    public List<String> getLeftHalfToppings() { return Collections.unmodifiableList(leftHalfToppings); }
    public List<String> getRightHalfToppings() { return Collections.unmodifiableList(rightHalfToppings); }

    public void setLeftHalfToppings(List<String> toppings) {
        this.leftHalfToppings = toppings != null ? new ArrayList<String>(toppings) : new ArrayList<String>();
    }

    public void setRightHalfToppings(List<String> toppings) {
        this.rightHalfToppings = toppings != null ? new ArrayList<String>(toppings) : new ArrayList<String>();
    }

    public Set<String> getAllUniqueToppings() {
        Set<String> s = new HashSet<String>();
        s.addAll(leftHalfToppings);
        s.addAll(rightHalfToppings);
        return s;
    }

    // Base price depends on pizza type + size
    protected abstract double basePrice();

    @Override
    public double calculatePrice() {
        return basePrice()
                + PriceCalculator.toppingsCost(this)
                + PriceCalculator.spicinessCost(getSpiciness());
    }

    private static String joinOrNone(List<String> list) {
        if (list == null || list.isEmpty()) return "None";
        return String.join(", ", list);
    }

    @Override
    public String displayOrder() {
        return String.format(
            "%s Pizza (%s, %s)%nLeft: %s%nRight: %s%nPrice: LKR %.2f",
            getClass().getSimpleName(),
            size.name(),
            spiciness.name(),
            joinOrNone(leftHalfToppings),
            joinOrNone(rightHalfToppings),
            calculatePrice()
        );
    }
}
