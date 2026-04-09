package characters;

import items.Item;

import java.util.List;
import java.util.Scanner;


public class Archer extends Character implements SpecialMove{
    public Archer(String name, int hp, boolean ai) {
        super(name, hp, ai);
    }

    public static final String ANSI_RESET = "\u001B[0m";
    public static final String ANSI_BLUE= "\u001B[34m";
    public static final String ANSI_PURPLE = "\u001B[35m";
    public static final String ANSI_LIGHT_BLUE = "\u001B[37m";
    public static final String ANSI_BLACK = "\u001B[30m";
    public static final String ANSI_RED = "\u001B[31m";

    private Character lustAttacked = null;
    private int criticalHitLoad = 0;

    private String staffMessage = "";
    private int staffDamage = 0;

    @Override
    public void setupCharacter() {
        name = ANSI_BLUE + name + ANSI_RESET;
        criticalHitLoad = 0;
        inventory.clearItems();
        inventory.addItem(Item.BOW);
        inventory.addItem(Item.ARROWS);
        defense = 7;
    }

    @Override
    public void attack(Character underAttack) {
        if(lustAttacked != null && lustAttacked == underAttack) {
            criticalHitLoad++;
        } else {
            criticalHitLoad = 0;
        }

        int baseDamage = inventory.getItems().get(1).getPower();
        int randomVariance = (int) (Math.random() * 5) - 2; // -2 to +2
        int totalDamage;
        String hitColor;
        if (underAttack.defend) {
            totalDamage = baseDamage + bonusDamage + randomVariance - underAttack.defense;
            double totalDamageDouble = (double) totalDamage / 100 * 30;
            totalDamage = (int) totalDamageDouble;
            hitColor = ANSI_LIGHT_BLUE;
        } else if(criticalHitLoad < 3) {
            totalDamage = baseDamage + bonusDamage + randomVariance - underAttack.defense;
            hitColor = ANSI_PURPLE;
        } else {
            totalDamage = baseDamage + bonusDamage + randomVariance - (underAttack.defense / 100 * 20);
            criticalHitLoad = 0;
            hitColor = ANSI_RED;
        }

        System.out.println(name + " shot " + inventory.getItems().get(1).getName() + " at " + underAttack.name +
                " and dealt " + hitColor + totalDamage + ANSI_RESET + " damage" + staffMessage);
        underAttack.hp = Math.max(((underAttack.hp - totalDamage) - staffDamage), 0);
        if(underAttack.hp == 0) die(underAttack);

        staffMessage = "";
        staffDamage = 0;

        lustAttacked = underAttack;
    }

    @Override
    public void specialAttack(Character underAttack) {
        criticalHitLoad = 0;
        int baseDamage = 40;
        int randomVariance = (int) (Math.random() * 5) - 2; // -2 to +2
        int totalDamage = baseDamage + bonusDamage + randomVariance;

        System.out.println(name + " shot a shower of " + inventory.getItems().get(1).getName() + " at " + underAttack.name + " and dealt " + ANSI_BLACK + totalDamage + ANSI_RESET + " damage");
        underAttack.hp = Math.max((underAttack.hp - totalDamage), 0);
        if(underAttack.hp == 0) die(underAttack);
    }

    @Override
    public boolean useItem(Item item, List<Character> aliveCharacters, Scanner scanner) {
        return switch (item) {
            case SWORD -> {
                while (true) {
                    printCharactersToAttack(this, "to throw the " + item.getName() + " on", aliveCharacters);
                    String characterToAttack = scanner.nextLine();
                    int index = 1;
                    for (Character character : aliveCharacters) {
                        if (character == this) continue;
                        if (characterToAttack.equals(Integer.toString(index))) {
                            System.out.println(name + " threw the " + item.getName() + " on " + character.getName() + " and he got stuck");
                            character.setIsStuck(true);
                            inventory.removeItems(item);
                            yield false;
                        }
                        index++;
                    }
                    System.out.println(characterToAttack + " is not an option!");
                }
            }
            case HAMMER -> {
                System.out.println(name + " used the " + item.getName() + " to upgrade your armor, your defense increased by 5");
                defense = defense + 5;
                inventory.removeItems(item);
                yield true;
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
                System.out.println(name + " drank a " + item.getName() + " and your hp increased by" + item.getPower());
                hp = hp + item.getPower();
                inventory.removeItems(item);
                yield true;
            }
            case BOW, ARROWS -> {
                youCantUseThisItemMessage(item);
                yield false;
            }
        };
    }

    private static void youCantUseThisItemMessage(Item item) {
        System.out.println("You can't use the " + item.getName() + ", you need it to attack");
    }
}
