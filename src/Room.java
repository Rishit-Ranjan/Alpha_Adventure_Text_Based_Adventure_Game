import java.util.HashMap;
import java.util.Map;

public class Room {
    String description;
    Map<String, Room> exits = new HashMap<>();
    Map<String, Item> items = new HashMap<>();
    Map<String, NPC> npcs = new HashMap<>();
    Map<String, Enemy> enemies = new HashMap<>();

    public Room(String description) {
        this.description = description;
    }

    void setExit(String direction, Room room) {
        exits.put(direction, room);
    }

    Room getExit(String direction) {
        return exits.get(direction);
    }

    String getExitsString() {
        StringBuilder sb = new StringBuilder("Exits: ");
        if (exits.isEmpty()) {
            sb.append("None");
        } else {
            for (String dir : exits.keySet()) {
                sb.append(dir).append(" ");
            }
        }
        sb.append("\n");
        return sb.toString();
    }

    void addItem(Item item) {
        items.put(item.name.toLowerCase(), item);
    }

    Item removeItem(String itemName) {
        return items.remove(itemName.toLowerCase());
    }

    String getItemsString() {
        if (!items.isEmpty()) {
            StringBuilder sb = new StringBuilder("You see: ");
            items.values().forEach(item -> sb.append(item.name).append(" "));
            sb.append("\n");
            return sb.toString();
        }
        return "";
    }

    void addNpc(NPC npc) {
        npcs.put(npc.name.toLowerCase(), npc);
    }

    NPC getNpc(String npcName) {
        return npcs.get(npcName.toLowerCase());
    }

    String getNpcsString() {
        if (!npcs.isEmpty()) {
            StringBuilder sb = new StringBuilder("You see someone here: ");
            npcs.values().forEach(npc -> sb.append(npc.name).append(" "));
            sb.append("\n");
            return sb.toString();
        }
        return "";
    }

    void addEnemy(Enemy enemy) {
        enemies.put(enemy.name.toLowerCase(), enemy);
    }

    Enemy getEnemy(String enemyName) {
        return enemies.get(enemyName.toLowerCase());
    }

    Enemy removeEnemy(String enemyName) {
        return enemies.remove(enemyName.toLowerCase());
    }

    String getEnemiesString() {
        if (!enemies.isEmpty()) {
            StringBuilder sb = new StringBuilder("You see enemies here: ");
            enemies.values().forEach(enemy -> sb.append(enemy.name).append(" (Health: ").append(enemy.getHealth()).append(") "));
            sb.append("\n");
            return sb.toString();
        }
        return "";
    }
}