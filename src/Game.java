import java.util.HashMap;
import java.util.Map;

public class Game {
    private Room currentRoom;
    private final Map<String, Item> inventory;
    private boolean running;
    private int playerHealth;
    private final int playerMaxHealth = 100;
    private final int basePlayerAttack = 10;
    private final int basePlayerDefense = 0;
    private Item equippedWeapon = null;
    private Item equippedArmor = null;

    // Game world objects needed for puzzles/conditions
    private Room hall;
    private Room pit;
    private Item treasure;
    private boolean hallDoorLocked = true;

    public Game() {
        inventory = new HashMap<>();
        playerHealth = playerMaxHealth;
        createWorld();
        this.running = true;
    }

    private void createWorld() {
        // Create rooms
        Room entrance = new Room("You are at the entrance of a dark cave.");
        hall = new Room("You are in a long hallway. A door is to the east.");
        Room guardRoom = new Room("You are in a small guard room. The air is foul.");
        Room treasureRoom = new Room("You found the treasure room!");
        pit = new Room("You fell into a pit. Game over!");

        // Create items
        Item key = new Item("Key", "A small rusty key.", true, 0, 0);
        treasure = new Item("Treasure", "A chest full of gold!", false, 0, 0);
        Item rustySword = new Item("Rusty Sword", "A dull, rusty sword. Better than nothing.", false, 5, 0);
        Item leatherArmor = new Item("Leather Armor", "A sturdy set of leather armor.", false, 0, 5);

        // Create NPCs
        NPC oldMan = new OldMan();

        // Create Enemies
        // The Goblin now drops armor instead of a sword
        Enemy goblin = new Goblin(leatherArmor);
        // Set exits
        entrance.setExit("north", hall);
        hall.setExit("south", entrance);
        hall.setExit("east", guardRoom); // Hall leads to guard room
        hall.setExit("west", pit);
        guardRoom.setExit("west", hall);
        guardRoom.setExit("east", treasureRoom); // Guard room leads to treasure
        treasureRoom.setExit("west", guardRoom);

        // Place items
        entrance.addItem(key);
        guardRoom.addItem(rustySword); // The sword is now found in the guard room
        treasureRoom.addItem(treasure);

        // Place NPCs
        hall.addNpc(oldMan);

        // Place Enemies
        guardRoom.addEnemy(goblin);

        // Set starting room
        currentRoom = entrance;
    }

    public String getInitialDescription() {
        StringBuilder sb = new StringBuilder();
        sb.append("Welcome to the Alpha Adventure Game!\n");
        sb.append("Type commands like 'equip <item>' or 'unequip <item>'.\n\n");
        sb.append(getCurrentStateDescription());
        return sb.toString();
    }

    private String getCurrentStateDescription() {
        StringBuilder sb = new StringBuilder();
        sb.append(currentRoom.description).append("\n");
        sb.append(currentRoom.getItemsString());
        sb.append(currentRoom.getNpcsString());
        sb.append(currentRoom.getEnemiesString());
        sb.append(currentRoom.getExitsString());
        return sb.toString();
    }

    public String processCommand(String input) {
        if (!running) {
            return "The game is over. Please restart to play again.";
        }

        String[] parts = input.split(" ", 2);
        String command = parts[0];
        String argument = parts.length > 1 ? parts[1] : null;

        switch (command) {
            case "quit":
                return handleQuit();
            case "look":
                return handleLook();
            case "go":
                return handleGo(argument);
            case "inventory":
                return handleInventory();
            case "take":
                return handleTake(argument);
            case "drop":
                return handleDrop(argument);
            case "talk":
                return handleTalk(argument);
            case "use":
                return handleUse(argument);
            case "attack":
                return handleAttack(argument);
            case "equip":
                return handleEquip(argument);
            case "unequip":
                return handleUnequip(argument);
            case "status":
                return handleStatus();
            default:
                return "I don't understand that command.";
        }
    }

    private String handleQuit() {
        running = false;
        return "Thanks for playing! You can close the window now.";
    }

    private String handleLook() {
        return getCurrentStateDescription();
    }

    private String handleGo(String direction) {
        if (direction == null) {
            return "Go where?";
        }

        // Puzzle: Locked door
        if (currentRoom == hall && direction.equals("east")) { // Door from hall to guard room
            if (hallDoorLocked) {
                return "The door is locked. You might need to use something on it.";
            }
        }

        Room nextRoom = currentRoom.getExit(direction);
        if (nextRoom != null) {
            currentRoom = nextRoom;
            if (currentRoom == pit) {
                running = false; // End the game
                return currentRoom.description;
            }
            return getCurrentStateDescription();
        } else {
            return "You can't go that way.";
        }
    }

    private String handleInventory() {
        StringBuilder sb = new StringBuilder();
        if (inventory.isEmpty()) {
            sb.append("You are not carrying anything.\n");
        } else {
            sb.append("You are carrying: ");
            inventory.values().forEach(item -> sb.append(item.name).append(" "));
            sb.append("\n");
        }
        if (equippedWeapon != null) {
            sb.append("Equipped: ").append(equippedWeapon.name).append("\n");
        }
        if (equippedArmor != null) {
            sb.append("Wearing: ").append(equippedArmor.name).append("\n");
        }
        return sb.toString();
    }

    private String handleTake(String itemName) {
        if (itemName == null) {
            return "Take what?";
        }
        Item item = currentRoom.removeItem(itemName);
        if (item != null) {
            inventory.put(item.name.toLowerCase(), item);
            if (item == treasure) {
                running = false;
                return "You took the " + item.name + ".\nYou found the treasure! You win!";
            }
            return "You took the " + item.name + ".";
        } else {
            return "There is no '" + itemName + "' here.";
        }
    }

    private String handleDrop(String itemName) {
        if (itemName == null) {
            return "Drop what?";
        }
        Item item = inventory.remove(itemName);
        if (item != null) {
            currentRoom.addItem(item);
            return "You dropped the " + item.name + ".";
        } else {
            return "You don't have a '" + itemName + "'.";
        }
    }

    private String handleTalk(String npcName) {
        if (npcName == null) {
            return "Talk to whom?";
        }
        NPC npc = currentRoom.getNpc(npcName);
        if (npc != null) {
            return npc.talk(this); // Pass the game state to the NPC and return the dialogue
        } else {
            return "There is no one named '" + npcName + "' here.";
        }
    }

    private String handleUse(String argument) {
        if (argument == null) {
            return "Use what on what?";
        }

        String[] parts = argument.split(" on ", 2);
        if (parts.length < 2) {
            return "Please use the format: use <item> on <target>";
        }

        String itemName = parts[0].trim();
        String targetName = parts[1].trim();

        // Get the item from inventory to check its properties
        Item itemToUse = inventory.get(itemName);

        if (itemToUse == null) {
            return "You don't have a '" + itemName + "'.";
        }

        // Specific puzzle logic for the door in the hall
        if (currentRoom == hall && targetName.equals("door")) { // Using item on door in the hall
            if (itemToUse.name.equalsIgnoreCase("key")) {
                if (hallDoorLocked) {
                    hallDoorLocked = false;
                    String response = "You use the key on the door. With a satisfying click, it unlocks!";

                    // If the item is consumable, remove it from inventory
                    if (itemToUse.isConsumable) {
                        inventory.remove(itemName);
                        response += "\nThe " + itemToUse.name + " crumbles to dust.";
                    }
                    return response;
                } else {
                    return "The door is already unlocked.";
                }
            } else {
                return "That doesn't seem to work on the door.";
            }
        } else {
            return "You can't use the '" + itemToUse.name + "' on the '" + targetName + "' here.";
        }
    }

    private String handleStatus() {
        StringBuilder sb = new StringBuilder();
        sb.append("Health: ").append(playerHealth).append("/").append(playerMaxHealth).append("\n");
        sb.append("Defense: ").append(getPlayerDefense()).append("\n");
        sb.append("Attack Power: ").append(getPlayerAttack()).append("\n");
        if (equippedWeapon != null) {
            sb.append("Equipped Weapon: ").append(equippedWeapon.name).append(" (+").append(equippedWeapon.attackBonus).append(" Attack)\n");
        }
        if (equippedArmor != null) {
            sb.append("Equipped Armor: ").append(equippedArmor.name).append(" (+").append(equippedArmor.defenseBonus).append(" Defense)\n");
        }
        return sb.toString();
    }

    private String handleAttack(String enemyName) {
        StringBuilder sb = new StringBuilder();
        if (enemyName == null) {
            return "Attack what?";
        }

        Enemy enemy = currentRoom.getEnemy(enemyName);
        if (enemy == null) {
            return "There is no '" + enemyName + "' here to attack.";
        }

        // Player attacks enemy
        enemy.takeDamage(getPlayerAttack());
        sb.append("You attack the ").append(enemy.name).append(" for ").append(getPlayerAttack()).append(" damage. It has ").append(enemy.getHealth()).append(" health left.\n");

        if (enemy.getHealth() <= 0) {
            sb.append("You have defeated the ").append(enemy.name).append("!\n");
            if (enemy.droppedItem != null) {
                currentRoom.addItem(enemy.droppedItem);
                sb.append("The ").append(enemy.name).append(" dropped a ").append(enemy.droppedItem.name).append("!\n");
            }
            currentRoom.removeEnemy(enemyName);
            return sb.toString(); // Enemy is defeated, it doesn't attack back
        }

        // Enemy attacks player
        int damageTaken = enemy.getAttackPower() - getPlayerDefense();
        if (damageTaken < 0) {
            damageTaken = 0; // Defense is high enough to block all damage
        }
        playerHealth -= damageTaken;
        sb.append("The ").append(enemy.name).append(" attacks you for ").append(damageTaken).append(" damage.\n");

        if (playerHealth <= 0) {
            sb.append("\nYou have been defeated! Game over.\n");
            running = false;
        } else {
            sb.append("You have ").append(playerHealth).append(" health remaining.\n");
        }
        return sb.toString();
    }

    private int getPlayerAttack() {
        if (equippedWeapon != null) {
            return basePlayerAttack + equippedWeapon.attackBonus;
        }
        return basePlayerAttack;
    }

    private int getPlayerDefense() {
        if (equippedArmor != null) {
            return basePlayerDefense + equippedArmor.defenseBonus;
        }
        return basePlayerDefense;
    }

    private String handleEquip(String itemName) {
        if (itemName == null) {
            return "Equip what?";
        }

        Item itemToEquip = inventory.get(itemName);

        if (itemToEquip == null) {
            return "You don't have a '" + itemName + "'.";
        }

        // Is it a weapon?
        if (itemToEquip.attackBonus > 0) {
            if (equippedWeapon != null) {
                return "You already have a weapon equipped. Unequip it first.";
            }
            // Move item from inventory to equipped slot
            inventory.remove(itemName);
            equippedWeapon = itemToEquip;
            return "You have equipped the " + equippedWeapon.name + ".";
        }
        // Is it armor?
        else if (itemToEquip.defenseBonus > 0) {
            if (equippedArmor != null) {
                return "You are already wearing armor. Unequip it first.";
            }
            // Move item from inventory to equipped slot
            inventory.remove(itemName);
            equippedArmor = itemToEquip;
            return "You have equipped the " + equippedArmor.name + ".";
        }
        // Not equippable
        else {
            return "You can't equip that.";
        }
    }

    private String handleUnequip(String itemName) {
        if (itemName == null) {
            return "Unequip what? (e.g., unequip " + (equippedWeapon != null ? equippedWeapon.name.toLowerCase() : "sword") + ")";
        }

        // Check weapon
        if (equippedWeapon != null && equippedWeapon.name.equalsIgnoreCase(itemName)) {
            String response = "You have unequipped the " + equippedWeapon.name + ".";
            inventory.put(equippedWeapon.name.toLowerCase(), equippedWeapon);
            equippedWeapon = null;
            return response;
        }
        // Check armor
        else if (equippedArmor != null && equippedArmor.name.equalsIgnoreCase(itemName)) {
            String response = "You have unequipped the " + equippedArmor.name + ".";
            inventory.put(equippedArmor.name.toLowerCase(), equippedArmor);
            equippedArmor = null;
            return response;
        }
        // Nothing found
        else {
            return "You don't have '" + itemName + "' equipped.";
        }
    }

    public boolean playerHasItem(String itemName) {
        return inventory.containsKey(itemName.toLowerCase());
    }

    public boolean isHallDoorLocked() {
        return hallDoorLocked;
    }

    public boolean isRunning() {
        return running;
    }

    public void restart() {
        inventory.clear();
        playerHealth = playerMaxHealth;
        equippedWeapon = null;
        equippedArmor = null;
        hallDoorLocked = true;
        running = true;
        createWorld();
    }
}