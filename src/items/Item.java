package items;

public enum Item {
    SWORD("\u001B[33mSword\u001B[0m", 20),
    HAMMER("\u001B[33mHammer\u001B[0m", 30),
    STAFF("\u001B[32mStaff\u001B[0m", 15),
    HEALTH_POTION("\u001B[32mHealth Potion\u001B[0m", 20),
    BOW("\u001B[34mBow\u001B[0m", 0),
    ARROWS("\u001B[34mArrows\u001B[0m", 17);

    private final String name;
    private final int power;

    Item(String name, int power) { this.name = name; this.power = power; }
    public String getName() { return name; }
    public int getPower() { return power; }
}