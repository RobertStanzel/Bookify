package ro.bookify.model;

public class Service {
    private long id;
    private String name;
    private int durationMinutes;
    private double price;

    public Service(long id, String name, int durationMinutes, double price) {
        validateInputs(name, durationMinutes, price);
        this.id = id;
        this.name = name;
        this.durationMinutes = durationMinutes;
        this.price = price;
    }

    private void validateInputs(String name, int durationMinutes, double price) {
        if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Service name cannot be empty");
        if (durationMinutes <= 0 || durationMinutes > 600) throw new IllegalArgumentException("Duration must be between 1 and 600 minutes");
        if (price <= 0 || price > 10000) throw new IllegalArgumentException("Price must be between 1 and 10000 RON");
    }

    public long getId() { return id; }
    public String getName() { return name; }
    public int getDurationMinutes() { return durationMinutes; }
    public double getPrice() { return price; }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Service name cannot be empty");
        this.name = name;
    }

    public void setDurationMinutes(int durationMinutes) {
        if (durationMinutes <= 0 || durationMinutes > 600) throw new IllegalArgumentException("Duration must be between 1 and 600 minutes");
        this.durationMinutes = durationMinutes;
    }

    public void setPrice(double price) {
        if (price <= 0 || price > 10000) throw new IllegalArgumentException("Price must be between 1 and 10000 RON");
        this.price = price;
    }

    @Override
    public String toString() {
        return "[" + id + "] " + name + " - " + durationMinutes + " min - " + price + " RON";
    }
}
