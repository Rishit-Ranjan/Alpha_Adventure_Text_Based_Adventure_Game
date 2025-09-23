public abstract class Enemy {
    String name;
    String description;
    int health;
    int attackPower;
    Item droppedItem;

    public Enemy(String name, String description, int health, int attackPower, Item droppedItem) {
        this.name = name;
        this.description = description;
        this.health = health;
        this.attackPower = attackPower;
        this.droppedItem = droppedItem;
    }

    public void takeDamage(int damage) {
        this.health -= damage;
    }

    public int getHealth() { return health; }
    public int getAttackPower() { return attackPower; }
}