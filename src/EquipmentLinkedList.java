public class EquipmentLinkedList {

    // Each node stores a reference to an Equipment object and the next node.
    private static class Node {
        private Equipment data;
        private Node next;

        private Node(Equipment equipment) {
            this.data = equipment;
            this.next = null;
        }
    }

    private Node head;
    private int size;

    public EquipmentLinkedList() {
        head = null;
        size = 0;
    }

    // Adds a new node at the end of the list.
    public void addLast(Equipment equipment) {
        if (equipment == null) {
            throw new IllegalArgumentException("Equipment cannot be null.");
        }

        Node newNode = new Node(equipment);

        if (head == null) {
            head = newNode;
        } else {
            Node current = head;
            while (current.next != null) {
                current = current.next;
            }
            current.next = newNode;
        }

        size++;
    }

    // Searches by trimmed, case-insensitive equipment ID.
    public Equipment findById(String equipmentId) {
        if (equipmentId == null) {
            return null;
        }

        String target = equipmentId.trim();
        Node current = head;

        while (current != null) {
            if (current.data.getId().trim().equalsIgnoreCase(target)) {
                return current.data;
            }
            current = current.next;
        }

        return null;
    }

    // Removes only the matching node and returns its Equipment object.
    // Availability is deliberately managed by the application class.
    public Equipment removeById(String equipmentId) {
        if (equipmentId == null || head == null) {
            return null;
        }

        String target = equipmentId.trim();

        if (head.data.getId().trim().equalsIgnoreCase(target)) {
            Equipment removedEquipment = head.data;
            head = head.next;
            size--;
            return removedEquipment;
        }

        Node previous = head;
        Node current = head.next;

        while (current != null) {
            if (current.data.getId().trim().equalsIgnoreCase(target)) {
                Equipment removedEquipment = current.data;
                previous.next = current.next;
                size--;
                return removedEquipment;
            }

            previous = current;
            current = current.next;
        }

        return null;
    }

    public boolean isEmpty() {
        return head == null;
    }

    public int size() {
        return size;
    }

    // Returns a JSON array representation without exposing internal nodes.
    public String toJsonArray() {
        StringBuilder json = new StringBuilder("[");
        Node current = head;
        while (current != null) {
            if (current != head) json.append(',');
            Equipment item = current.data;
            json.append("{\"id\":\"").append(escapeJson(item.getId()))
                .append("\",\"name\":\"").append(escapeJson(item.getName()))
                .append("\",\"available\":").append(item.isAvailable()).append('}');
            current = current.next;
        }
        return json.append(']').toString();
    }

    private String escapeJson(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"")
                    .replace("\n", "\\n").replace("\r", "\\r");
    }

    public void display() {
        if (isEmpty()) {
            System.out.println("No equipment found in this list.");
            return;
        }

        Node current = head;
        while (current != null) {
            System.out.println(current.data.toString());
            current = current.next;
        }
    }
}
