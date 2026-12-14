public class Equipment {
    private final String id;
    private final String name;
    private boolean available;

    public Equipment(String id, String name) {
        this.id = id.trim();
        this.name = name.trim();
        this.available = true;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    @Override
    public String toString() {
        String status = available ? "Available" : "Checked Out";
        return id + " - " + name + " (" + status + ")";
    }
}
