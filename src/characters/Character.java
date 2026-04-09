package characters;

import items.Inventory;
import items.Item;

import java.util.List;
import java.util.Scanner;

public abstract class Character {
    protected String name;
    protected int hp;
    protected int defense;
    protected int stamina = 0;
    protected boolean alive = true;
    protected Inventory inventory = new Inventory();
    protected int bonusDamage = 0;
    protected int xp = 0;
    protected int level = 1;
    protected boolean ai;
    protected boolean defend;
    protected boolean isStuck = false;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getHp() {
        return hp;
    }

    public void setHp(int hp) {
        this.hp = hp;
    }

    public int getStamina() {
        return stamina;
    }

    public void clearStamina() {
        stamina = 0;
    }

    public void clearXp() {
        xp = 0;
    }

    public void clearLevel() {
        level = 1;
    }

    public void addStamina() {
        stamina = stamina + 10;
    }

    public void removeStamina() {
        stamina = Math.max((stamina - 50), 0);
    }

    public boolean alive() {
        return alive;
    }

    public void setAlive(boolean alive) {
        this.alive = alive;
    }

    public Inventory getInventory() { return inventory; }

    public boolean isAI() {
        return ai;
    }

    public boolean getDefended() {
        return defend;
    }

    public void setDefended(boolean defend) {
        this.defend = defend;
    }

    public boolean isStuck() {
        return isStuck;
    }

    public void setIsStuck(boolean isStuck) {
        this.isStuck = isStuck;
    }

    public Character(String name, int hp, boolean ai) {
        this.name = name;
        this.hp = hp;
        this.ai = ai;
    }

    public abstract void setupCharacter();

    public void showStats() {
        System.out.println(this.name + ": ");
        System.out.println("      hp: " + this.hp);
        System.out.println("      stamina: " + this.stamina);
        System.out.println("      level: " + this.level);
        System.out.println("      xp: " + this.xp);
    }

    public abstract void attack(Character underAttack);

    public abstract boolean useItem(Item item, List<Character> aliveCharacters, Scanner scanner);

    public static void printCharactersToAttack(Character actingCharacter, String attack, List<Character> aliveCharacters) {
        System.out.println("Who do you want to " + attack + "?");
        int j = 1;
        for (Character CharactersToAttack : aliveCharacters) {
            if (CharactersToAttack == actingCharacter) continue;
            System.out.println(j + ") " + CharactersToAttack.getName());
            j++;
        }
    }

    protected void die(Character died) {
        System.out.println(died.name + " died");
        died.alive = false;
        lootOnDeath(died);
        gainLevelsAndXP();
    }

    private void gainLevelsAndXP() {
        xp = xp + 50;
        System.out.println(name + " gained " + 50 + " XP (Now " + xp + " XP)");
        if(xp >= 100) {
            level++;
            xp = 0;
            bonusDamage = bonusDamage + (level - 1) * 5;
            hp = hp + (level - 1) * 10;
            System.out.println(name + " leveled up to level " + level +
                    "! (HP: " + hp + ", Damage Bonus: " + bonusDamage + ")");
        }
    }

    private void lootOnDeath(Character died) {
        for (Item item: died.inventory.getItems()) {
            inventory.addItem(item);
            System.out.println(name + " picked up a " + item.getName() + " from " + died.name);
        }
        died.inventory.clearItems();
    }

    public void win() {
        System.out.println(this.name + " Won!");
    }

}
