package characters;

import items.Item;

import java.util.List;
import java.util.Scanner;

public class Warrior extends Character implements SpecialMove{
    public Warrior(String name, int hp, boolean ai) {
        super(name, hp, ai);
    }

    public static final String ANSI_RESET = "\u001B[0m";
    public static final String ANSI_YELLOW = "\u001B[33m";
    public static final String ANSI_PURPLE = "\u001B[35m";
    public static final String ANSI_LIGHT_BLUE = "\u001B[37m";
    public static final String ANSI_BLACK = "\u001B[30m";
    public static final String ANSI_RED = "\u001B[31m";

    private Character lustAttacked = null;
    private int criticalHitLoad = 0;

    private String staffMessage = "";
    private int staffDamage = 0;
    private String arrowMessage = "";
    private int arrowDamage = 0;

    @Override
    public void setupCharacter() {
        name = ANSI_YELLOW + name + ANSI_RESET;
        criticalHitLoad = 0;
        inventory.clearItems();
        inventory.addItem(Item.SWORD);
        inventory.addItem(Item.HAMMER);
        defense = 10;
    }

    @Override
    public void attack(Character underAttack) {
        if(lustAttacked != null && lustAttacked == underAttack) {
            criticalHitLoad++;
        } else {
            criticalHitLoad = 0;
        }

        int baseDamage = inventory.getItems().get(0).getPower();
        int randomVariance = (int) (Math.random() * 5) - 2; // -2 to +2
        int totalDamage;
        String hitColor;
        if (underAttack.defend) {
            totalDamage = baseDamage + bonusDamage + randomVariance - underAttack.defense;
            double totalDamageDouble = (double) totalDamage / 100 * 30;
            totalDamage = (int) totalDamageDouble;
            hitColor = ANSI_LIGHT_BLUE;
        } else if (criticalHitLoad < 3) {
            totalDamage = baseDamage + bonusDamage + randomVariance - underAttack.defense;
            hitColor = ANSI_PURPLE;
        } else {
            totalDamage = baseDamage + bonusDamage + randomVariance - (underAttack.defense / 100 * 20);
            criticalHitLoad = 0;
            hitColor = ANSI_RED;
        }

        System.out.println(name + " attacked " + underAttack.name + " with a "
                + inventory.getItems().get(0).getName() + " and dealt " + hitColor + totalDamage + ANSI_RESET + " damage" + arrowMessage + staffMessage);
        underAttack.hp = Math.max((((underAttack.hp - totalDamage) - arrowDamage) - staffDamage), 0);
        if(underAttack.hp == 0) die(underAttack);

        staffMessage = "";
        staffDamage = 0;

        lustAttacked = underAttack;
    }

    @Override
    public void specialAttack(Character underAttack) {
        criticalHitLoad = 0;
        int baseDamage = inventory.getItems().get(1).getPower();
        int randomVariance = (int) (Math.random() * 5) - 2; // -2 to +2
        int totalDamage = baseDamage + bonusDamage + randomVariance;

        System.out.println(name + " smashed " + underAttack.name + " with a " + inventory.getItems().get(1).getName()
                + " and dealt " + ANSI_BLACK + totalDamage + ANSI_RESET + " damage");
        underAttack.hp = Math.max((underAttack.hp - totalDamage), 0);
        if(underAttack.hp == 0) die(underAttack);
    }

    @Override
    public boolean useItem(Item item, List<Character> aliveCharacters, Scanner scanner) {
        return switch (item) {
            case SWORD, HAMMER -> {
                youCantUseThisItemMessage(item);
                yield false;
            }
            case STAFF -> {
                System.out.println(name + " prepares the " + item.getName() + " for the next attack");
                staffDamage = (item.getPower() / 2);
                int randomVariance = (int) (Math.random() * 5) - 2;
                staffDamage = staffDamage + randomVariance;
                staffMessage = ", and threw a ball of energy and dealt " + ANSI_PURPLE + staffDamage + ANSI_RESET + " damage";
                inventory.removeItems(item);
                yield true;
            }
            case HEALTH_POTION -> {
                System.out.println(name + " drank a " + item.getName() + " and your hp increased by " + item.getPower());
                hp = hp + item.getPower();
                inventory.removeItems(item);
                yield true;
            }
            case BOW, ARROWS -> {
                System.out.println(name + " prepares the " + item.getName() + " for the next attack");
                arrowDamage = (int) (Math.round(Math.random()) + 1);
                arrowMessage = ", and shot an arrow and dealt " + ANSI_PURPLE + arrowDamage + ANSI_RESET + " damage";
                inventory.removeItems(Item.BOW);
                inventory.removeItems(Item.ARROWS);
                yield true;
            }
        };
    }

    private static void youCantUseThisItemMessage(Item item) {
        System.out.println("You can't use the " + item.getName() + ", you need it to attack");
    }
}
