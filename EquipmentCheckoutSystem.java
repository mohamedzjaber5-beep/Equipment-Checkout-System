import java.util.Scanner;

public class EquipmentCheckoutSystem {
    private static final int MAX_INVENTORY = 5;
    private static final int MAX_CHECKOUTS = 3;

    private final EquipmentLinkedList inventory;
    private final EquipmentLinkedList checkedOut;
    private final Scanner input;

    public EquipmentCheckoutSystem() {
        inventory = new EquipmentLinkedList();
        checkedOut = new EquipmentLinkedList();
        input = new Scanner(System.in);
    }

    public static void main(String[] args) {
        EquipmentCheckoutSystem system = new EquipmentCheckoutSystem();
        system.run();
    }

    private void run() {
        boolean running = true;

        while (running) {
            displayMenu();
            System.out.print("Enter your choice: ");
            String choiceText = input.nextLine().trim();

            int choice;
            try {
                choice = Integer.parseInt(choiceText);
            } catch (NumberFormatException e) {
                System.out.println("Error: Please enter a numeric menu choice.");
                continue;
            }

            switch (choice) {
                case 1:
                    addEquipment();
                    break;
                case 2:
                    checkOutEquipment();
                    break;
                case 3:
                    returnEquipment();
                    break;
                case 4:
                    viewInventory();
                    break;
                case 5:
                    viewCheckedOut();
                    break;
                case 6:
                    System.out.println("Goodbye!");
                    running = false;
                    break;
                default:
                    System.out.println("Error: Invalid menu choice. Please select 1 through 6.");
            }

            System.out.println();
        }

        input.close();
    }

    private void displayMenu() {
        System.out.println("----- Equipment Checkout System -----");
        System.out.println("1. Add Equipment");
        System.out.println("2. Check Out Equipment");
        System.out.println("3. Return Equipment");
        System.out.println("4. View Equipment Inventory");
        System.out.println("5. View Checked-Out Equipment");
        System.out.println("6. Exit");
    }

    private void addEquipment() {
        if (inventory.size() >= MAX_INVENTORY) {
            System.out.println("Error: Maximum inventory capacity of 5 items reached.");
            return;
        }

        System.out.print("Equipment ID   : ");
        String id = input.nextLine().trim();

        if (id.isEmpty()) {
            System.out.println("Error: Equipment ID cannot be empty.");
            return;
        }

        if (inventory.findById(id) != null) {
            System.out.println("Error: An item with this equipment ID already exists.");
            return;
        }

        System.out.print("Equipment Name : ");
        String name = input.nextLine().trim();

        if (name.isEmpty()) {
            System.out.println("Error: Equipment name cannot be empty.");
            return;
        }

        Equipment equipment = new Equipment(id, name);
        inventory.addLast(equipment);
        System.out.println("Equipment added successfully.");
    }

    private void checkOutEquipment() {
        if (checkedOut.size() >= MAX_CHECKOUTS) {
            System.out.println("Error: Maximum of 3 active checkouts reached.");
            return;
        }

        System.out.print("Equipment ID: ");
        String id = input.nextLine().trim();

        if (id.isEmpty()) {
            System.out.println("Error: Equipment ID cannot be empty.");
            return;
        }

        Equipment equipment = inventory.findById(id);

        if (equipment == null) {
            System.out.println("Error: Equipment ID was not found in the inventory.");
            return;
        }

        if (!equipment.isAvailable()) {
            System.out.println("Error: This equipment is already checked out.");
            return;
        }

        // A new checkout node is created, but it references the same Equipment object.
        checkedOut.addLast(equipment);
        equipment.setAvailable(false);
        System.out.println("Equipment checked out successfully.");
    }

    private void returnEquipment() {
        System.out.print("Equipment ID: ");
        String id = input.nextLine().trim();

        if (id.isEmpty()) {
            System.out.println("Error: Equipment ID cannot be empty.");
            return;
        }

        Equipment equipment = checkedOut.removeById(id);

        if (equipment == null) {
            System.out.println("Error: This equipment is not currently checked out.");
            return;
        }

        // The list removes the node; the application updates equipment availability.
        equipment.setAvailable(true);
        System.out.println("Equipment returned successfully.");
    }

    private void viewInventory() {
        System.out.println("----- Equipment Inventory -----");
        inventory.display();
        System.out.println("Inventory size: " + inventory.size());
    }

    private void viewCheckedOut() {
        System.out.println("----- Checked-Out Equipment -----");
        if (checkedOut.isEmpty()) {
            System.out.println("No equipment is currently checked out.");
        } else {
            checkedOut.display();
        }
        System.out.println("Checked-out size: " + checkedOut.size());
    }
}
