public abstract class NPC {
    String name;
    String description;

    public NPC(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public abstract String talk(Game game);
}