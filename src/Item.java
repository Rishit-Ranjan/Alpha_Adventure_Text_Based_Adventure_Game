public class Item {
    String name;
    String description;
    boolean isConsumable;
    int attackBonus;
    int defenseBonus;

    public Item(String name, String description, boolean isConsumable, int attackBonus, int defenseBonus) {
        this.name = name;
        this.description = description;
        this.isConsumable = isConsumable;
        this.attackBonus = attackBonus;
        this.defenseBonus = defenseBonus;
    }
}