public class OldMan extends NPC {
    private boolean hasGivenHint = false;

    public OldMan() {
        super("Old Man", "A wise-looking old man sits in the corner, observing you.");
    }

    @Override
    public String talk(Game game) {
        if (game.playerHasItem("key")) { // Key is now consumable, so this might not trigger if used.
            return name + " says: 'Ah, the key! That will get you past the first door, but be warned, a foul creature guards the path to the treasure.'";
        } else if (!game.isHallDoorLocked()) {
            return name + " says: 'You unlocked the door! Be wary of what lies beyond.'";
        } else if (!hasGivenHint) {
            hasGivenHint = true;
            return name + " says: 'Greetings, traveler. I saw something shiny near the entrance. You should look there.'";
        } else {
            return name + " says: 'Be wary of the pit to the west. It has claimed many adventurers.'";
        }
    }
}