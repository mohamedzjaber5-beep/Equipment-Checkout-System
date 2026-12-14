EQUIPMENT CHECKOUT SYSTEM - PHASE TWO
=====================================

Files:
- Equipment.java
- EquipmentLinkedList.java
- EquipmentCheckoutSystem.java

Compile:
    javac Equipment.java EquipmentLinkedList.java EquipmentCheckoutSystem.java

Run:
    java EquipmentCheckoutSystem

Important design points:
1. EquipmentLinkedList contains a private static nested Node class.
2. Inventory and checkedOut are two separate linked lists.
3. Each checkout creates a NEW node that refers to the SAME Equipment object
   already stored in the inventory list.
4. removeById changes links and size only. It does not change availability.
   The main application updates availability after a successful return.
5. No Java collection classes or arrays are used to store equipment.

Before submitting:
- Compare Equipment.java with your Phase One version and preserve your original
  version's exact field/getter names if they differ.
- Compile and test the program yourself.
- Record your own demonstration video (maximum 10 minutes).
- Be ready to explain the Node class, traversal, insertion, removal, and shared
  Equipment object reference.
