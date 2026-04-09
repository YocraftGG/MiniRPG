import characters.*;
import characters.Character;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import static characters.Character.printCharactersToAttack;

public class Main {
    static Character[] characters;
    static List<Character> aliveCharacters = new ArrayList<>(List.of());

    static boolean stop = false;

    static int turn = 0;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String name;
        do {
            System.out.println("Type your username:");
            name = scanner.nextLine();
        } while (name.replace(" ", "").isEmpty());

        Character character1 = getCharacter(scanner, name);
        Character character2 = new Warrior("JackMCGamer", 100, true);
        Character character3 = new Archer("BluebloxGG", 100, true);

        characters = new Character[]{character1, character2, character3};

        reset(characters ,new int[]{100, 100, 100});

        startGame(scanner);
    }

    private static void startGame(Scanner scanner) {
        while (!stop){
            Character characterTurn = getCharacterTurn();

            if(characterTurn.isAI()) {
                if (aliveCharacters.size() <= 1) return;
                aiActing(characterTurn);
            } else {
                playerActing(scanner, characterTurn);

            }
        }
    }

    private static Character getCharacterTurn() {
        if(turn < aliveCharacters.size() - 1) {
            turn++;
        }
        else {
            turn = 0;
        }
        if (aliveCharacters.get(turn).isStuck()) {
            aliveCharacters.get(turn).setIsStuck(false);
            return getCharacterTurn();
        }
        return aliveCharacters.get(turn);
    }

    private static void aiActing(Character ActingCharacter) {
        ActingCharacter.setDefended(false);
        System.out.println(ActingCharacter.getName() + "'s turn");
        if (ActingCharacter.getStamina() < 50) {
            if (Math.random() <= 0.80) attackRandomCharacter(ActingCharacter);
            else defend(ActingCharacter);
        } else {
            if (Math.random() <= 0.50) attackRandomCharacter(ActingCharacter);
            else specialAttackRandomCharacter(ActingCharacter);
        }
    }

    private static void playerActing(Scanner scanner, Character actingCharacter) {
        actingCharacter.setDefended(false);
        System.out.println("Your turn!");
        boolean acted = false;
        while (!acted) {
            printActs();
            String act = scanner.nextLine();
            acted = act(scanner, actingCharacter, act);
        }
    }

    private static boolean act(Scanner scanner, Character actingCharacter, String act) {
        boolean acted = false;
        switch (act) {
            case "1":
                acted = chooseWhoToAttack(scanner, actingCharacter);
                break;
            case "2":
                if (hasEnoughEnergy(actingCharacter)) return acted;
                acted = chooseWhoToSpacialAttack(scanner, actingCharacter);
                break;
            case "3":
                defend(actingCharacter);
                acted = true;
                break;
            case "4":
                acted = chooseItemToUse(scanner, actingCharacter);
                break;
            case "5":
                showStats();
                break;
            default:
                System.out.println(act + " is not an option!");
                break;
        }
        return acted;
    }

    private static void printActs() {
        System.out.println("1) Attack");
        System.out.println("2) Special attack");
        System.out.println("3) Defend");
        System.out.println("4) Use item");
        System.out.println("5) View Stats");
    }

    private static void showStats() {
        for (Character character : aliveCharacters) {
            character.showStats();
        }
    }

    private static boolean chooseItemToUse(Scanner scanner, Character actingCharacter) {
        if (hasNoItems(actingCharacter)) return false;
        printItems(actingCharacter);
        while (true) {
            String itemToUse = scanner.nextLine();
            for (int j = 0; j < actingCharacter.getInventory().getItems().size(); j++) {
                if (itemToUse.equals(Integer.toString(j + 1))) {
                    return actingCharacter.useItem(actingCharacter.getInventory().getItems().get(j), aliveCharacters, scanner);
                }
            }
            System.out.println(itemToUse + " is not an option!");
        }
    }

    private static boolean hasNoItems(Character actingCharacter) {
        if (actingCharacter.getInventory().getItems().isEmpty()) {
            System.out.println("You have no items in the inventory");
            return true;
        }
        return false;
    }

    private static void printItems(Character actingCharacter) {
        System.out.println("Which item do you want to use?");
        for (int j = 0; j < actingCharacter.getInventory().getItems().size(); j++) {
            System.out.println((j + 1) + ") " + actingCharacter.getInventory().getItems().get(j).getName());
        }
    }

    private static boolean hasEnoughEnergy(Character actingCharacter) {
        if (actingCharacter.getStamina() < 50) {
            System.out.println("You don't have enough stamina. You need 50 stamina for a special attack (you have " + actingCharacter.getStamina() + ")");
            return true;
        }
        return false;
    }

    private static boolean chooseWhoToSpacialAttack(Scanner scanner, Character actingCharacter) {
        while (true) {
            printCharactersToAttack(actingCharacter, "attack", aliveCharacters);
            String characterToAttack = scanner.nextLine();
            int index = 1;
            for (Character character : aliveCharacters) {
                if (character == actingCharacter) continue;
                if (characterToAttack.equals(Integer.toString(index))) {
                    specialAttack(actingCharacter, character);
                    return true;
                }
                index++;
            }
            System.out.println(characterToAttack + " is not an option!");
        }
    }

    private static boolean chooseWhoToAttack(Scanner scanner, Character actingCharacter) {
        while (true) {
            printCharactersToAttack(actingCharacter, "attack", aliveCharacters);
            String characterToAttack = scanner.nextLine();
            int index = 1;
            for (Character character : aliveCharacters) {
                if (character == actingCharacter) continue;
                if (characterToAttack.equals(Integer.toString(index))) {
                    attack(actingCharacter, character);
                    return true;
                }
                index++;
            }
            System.out.println(characterToAttack + " is not an option!");
        }
    }

    private static Character getCharacter(Scanner scanner, String name) {
        Character character;
        label:
        while (true){
            System.out.println("Choose your character type:");
            System.out.println("1) Warrior");
            System.out.println("2) Mage");
            System.out.println("3) Archer");
            String type = scanner.nextLine();

            switch (type) {
                case "1":
                    character = new Warrior(name, 100, false);
                    System.out.println("You chose Warrior (" + name + ")");
                    break label;
                case "2":
                    character = new Mage(name, 100, false);
                    System.out.println("You chose Mage (" + name + ")");
                    break label;
                case "3":
                    character = new Archer(name, 100, false);
                    System.out.println("You chose Archer (" + name + ")");
                    break label;
                default:
                    System.out.println(type + " is not an option!");
                    break;
            }
        }
        return character;
    }

    private static void defend(Character aliveCharacter) {
        aliveCharacter.setDefended(true);
        System.out.println(aliveCharacter.getName() + " defended");
    }

    private static void attackRandomCharacter(Character aliveCharacter) {
        int min = 0;
        int max = aliveCharacters.size() - 1;
        while(true) {
            Character randomAttacked = aliveCharacters.get((int)(Math.random() * (max - min + 1) + min));
            if (randomAttacked != aliveCharacter) {
                attack(aliveCharacter, randomAttacked);
                break;
            }
        }
    }

    private static void specialAttackRandomCharacter(Character aliveCharacter) {
        int min = 0;
        int max = aliveCharacters.size() - 1;
        while(true) {
            Character randomAttacked = aliveCharacters.get((int)(Math.random() * (max - min + 1) + min));
            if (randomAttacked != aliveCharacter) {
                specialAttack(aliveCharacter, randomAttacked);
                break;
            }
        }
    }

    static void attack(Character attacker, Character attacked) {
        if(attacker != attacked) {
            if (attacker.alive() && attacked.alive()) {
                attacker.attack(attacked);
                attacker.addStamina();
                isThereAWinner();
            }
        }
    }

    static void specialAttack(Character attacker, Character attacked) {
        if(attacker != attacked) {
            if (attacker.alive() && attacked.alive()) {
                if (attacker instanceof SpecialMove) {
                    ((SpecialMove) attacker).specialAttack(attacked);
                    attacker.removeStamina();
                    isThereAWinner();
                }
            }
        }
    }

    static void isThereAWinner() {
        aliveCharacters.removeIf(character -> !character.alive());

        if (aliveCharacters.size() == 1) {
            aliveCharacters.get(0).win();
            askToPlayAgain();
        }
    }

    private static void askToPlayAgain() {
        System.out.println("What do you want to do?");
        if(!aliveCharacters.get(0).isAI()) {
            System.out.println("1) Continue");
            System.out.println("2) New Game");
            System.out.println("3) Quit");
        } else {
            System.out.println("1) New Game");
            System.out.println("2) Quit");
        }
        Scanner scanner = new Scanner(System.in);
        String act = scanner.nextLine();

        if(!aliveCharacters.get(0).isAI()) {
            if(act.equals("1")) {
                continueGame(characters, new int[]{100, 100, 100});
            }
            else if (act.equals("2")) {
                reset(characters, new int[]{100, 100, 100});
            }
            else stop = true;
        } else {
            if (act.equals("1")) {
                reset(characters, new int[]{100, 100, 100});
            }
            else stop = true;
        }
    }

    static void continueGame(Character[] characters, int[] hp) {
        System.out.println("Battle begins!");
        aliveCharacters.clear();
        for (int i = 0; i < characters.length; i++) {
            if(!characters[i].alive()) {
                characters[i].setHp(hp[i]);
                characters[i].clearStamina();
                characters[i].setupCharacter();
                characters[i].setAlive(true);
            }
            aliveCharacters.add(characters[i]);
            characters[i].showStats();
            turn = -1;
        }
    }

    static void reset(Character[] characters, int[] hp) {
        System.out.println("Battle begins!");
        aliveCharacters.clear();
        for (int i = 0; i < characters.length; i++) {
            characters[i].setupCharacter();
            characters[i].setHp(hp[i]);
            characters[i].setAlive(true);
            aliveCharacters.add(characters[i]);
            characters[i].clearStamina();
            characters[i].clearXp();
            characters[i].clearLevel();
            characters[i].showStats();
            turn = -1;
        }
    }
}