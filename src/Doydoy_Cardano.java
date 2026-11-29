/*
 * Autores: Kyle Cardano y Al Frances Doydoy
 *
 * Nuestro juego es un RPG por turnos en una mazmorra de cinco plantas.
 * El jugador elige guerrero, mago o arquero y se enfrenta a un enemigo por planta.
 *
 * En cada turno decide si atacar, defenderse, beber una poción o usar el
 * ataque especial que desbloquea con un golpe crítico. Entre las plantas
 * puede gastar el oro ganado en armas y pociones o guardarlo para después.
 *
 * Se gana al derrotar a Lucifer en la quinta planta. Se pierde si la vida
 * del héroe llega a cero en cualquier combate.
 */

import java.util.Scanner;

public class Doydoy_Cardano {

    static Scanner sc = new Scanner(System.in);

    static final int POTION_HEAL = 30;

    // Shared player variables, used by playGame() and fight()
    static int hp;
    static int potions;
    static boolean specialReady;

    // Main menu: repeats until the player quits
    public static void main(String[] args) {
        int option;
        do {
            System.out.println("\n===== DUNGEON RPG =====");
            System.out.println("1. Play");
            System.out.println("2. How to play");
            System.out.println("3. Quit");
            System.out.print("Choose: ");
            option = askOption(1, 3);

            if (option == 1) {
                playGame();
            } else if (option == 2) {
                System.out.println("Beat the enemy on all 5 floors.");
                System.out.println("Spend your gold in the shop.");
                System.out.println("If your HP reaches 0, you lose.");
            } else if (option == 3) {
                System.out.println("Bye!");
            }
        } while (option != 3);
    }

    // One full game: create the player and play the 5 floors
    static void playGame() {
        String name = askName();
        String type = askClass();

        int maxHP = startHP(type);
        hp = maxHP;
        potions = 2;
        specialReady = false;
        int weapon = 0; // 0 = no weapon, 1 to 3 = weapon level
        int gold = 0;

        System.out.println("Welcome, " + name + " the " + type + "!");

        // Floors loop
        for (int floor = 1; floor <= 5; floor++) {
            System.out.println("\n===== FLOOR " + floor + " =====");

            fight(floor, maxHP, weapon, type);

            // Game over
            if (hp <= 0) {
                System.out.println("You died on floor " + floor + ".");
                System.out.println("GAME OVER");
                return;
            }

            // No gold or shop after the boss
            if (floor == 5) {
                break;
            }

            // Gold reward
            int reward = randomNumber(50, 100);
            gold = gold + reward;
            System.out.println("You found " + reward + " gold!");

            // Shop: repeats until the player continues
            int choice;
            do {
                System.out.println("\n--- SHOP ---");
                System.out.println("Gold: " + gold);
                System.out.println("HP: " + hp + "/" + maxHP);
                System.out.println("Potions: " + potions);
                for (int i = 1; i <= 3; i++) {
                    System.out.print(i + ". " + weaponName(type, i));
                    System.out.print(" +" + weaponDamage(i) + " dmg");
                    System.out.print(", " + critChance(type, i) + "% crit");
                    System.out.print(", " + specialDamage(i) + " special dmg");
                    System.out.print(" - " + weaponPrice(i) + "g");
                    // Shows which weapon the player is using
                    if (i == weapon) {
                        System.out.print(" (EQUIPPED)");
                    }
                    System.out.println();
                }
                System.out.println("4. Buy 1 potion (heal " + POTION_HEAL + " HP in combat) - 30g");
                System.out.println("5. Next floor");
                System.out.print("Choose: ");
                choice = askOption(1, 5);

                // Buy a weapon
                if (choice <= 3) {
                    if (choice <= weapon) {
                        System.out.println("You already have a better weapon.");
                    } else if (gold < weaponPrice(choice)) {
                        System.out.println("Not enough gold.");
                    } else {
                        gold = gold - weaponPrice(choice);
                        weapon = choice;
                        String w = weaponName(type, choice);
                        System.out.println("You bought " + w + "!");
                        System.out.println(w + " is now equipped.");
                    }
                }

                // Buy a potion
                if (choice == 4) {
                    if (gold < 30) {
                        System.out.println("Not enough gold.");
                    } else {
                        gold -= 30;
                        potions++;
                        System.out.println("Bought 1 potion.");
                    }
                }
            } while (choice != 5);
        }

        // Victory
        System.out.println("\n*************************************");
        System.out.println("  Lucifer falls. Silence returns.");
        System.out.println("  " + name + ", you conquered all 5 floors!");
        System.out.println("  Your legend begins today.");
        System.out.println("*************************************");
    }

    static void fight(int floor, int maxHP, int weapon, String type) {
        int attack = startDamage(type) + weaponDamage(weapon);
        // Enemy of this floor
        String enemy = "Slime";
        String special = "Slime Splash";
        int enemyHP = 50;
        int enemyAttack = 5;
        int interval = 4; // special attack every X turns

        if (floor == 2) {
            enemy = "Goblin";
            special = "Savage Strike";
            enemyHP = 75;
            enemyAttack = 8;
            interval = 3;
        } else if (floor == 3) {
            enemy = "Skeleton";
            special = "Bone Crusher";
            enemyHP = 80;
            enemyAttack = 12;
            interval = 4;
        } else if (floor == 4) {
            enemy = "Orc";
            special = "Crushing Blow";
            enemyHP = 100;
            enemyAttack = 15;
            interval = 3;
        } else if (floor == 5) {
            enemy = "Lucifer, Keeper of Hell";
            special = "Hellfire";
            enemyHP = 120;
            enemyAttack = 20;
            interval = 3;
        }

        int enemyMaxHP = enemyHP;
        int bonus = 0;   // extra damage after defending
        int turn = 1;
        boolean phaseTwo = false;

        System.out.println("A wild " + enemy + " appears!");

        // Combat loop: until someone reaches 0 HP
        while (hp > 0 && enemyHP > 0) {

            // Lucifer gets stronger below half HP
            if (floor == 5 && enemyHP <= 60 && !phaseTwo) {
                phaseTwo = true;
                enemyAttack = enemyAttack + 5;
                interval = 2;
                System.out.println("\nLucifer enters Phase 2!");
            }

            // Damage the enemy will deal this turn
            int incoming = enemyAttack;
            if (turn % interval == 0) {
                incoming = incoming * 2;
                System.out.println("\nWARNING: " + special + " incoming!");
            }

            System.out.println("\n--- TURN " + turn + " ---");
            healthBar("You", hp, maxHP);
            healthBar(enemy, enemyHP, enemyMaxHP);
            System.out.println();
            System.out.println("Potions: " + potions);
            System.out.println();
            System.out.println("1. Attack (" + critChance(type, weapon) + "% crit)");
            System.out.println("2. Defend (+5 to next normal attack)");
            System.out.println("3. Use potion (heal up to " + POTION_HEAL + " HP)");
            if (specialReady) {
                System.out.println("4. Special Move (" + specialDamage(weapon) + " damage) [READY TO USE!]");
            } else {
                System.out.println("4. Special Move (" + specialDamage(weapon) + " damage, requires a critical hit)");
            }
            System.out.print("Choose: ");
            int option = askOption(1, 4);
            int dealt = 0;

            if (option == 1) {
                // Normal attack: random damage, chance of critical
                dealt = attack + randomNumber(0, 5) + bonus;
                bonus = 0;
                if (randomNumber(0, 99) < critChance(type, weapon)) {
                    dealt = dealt * 2;
                    specialReady = true;
                    System.out.println("\n====================================");
                    System.out.println("YOU LANDED A CRITICAL HIT!");
                    System.out.println("Your Special Move is now unlocked!");
                    System.out.println("You can now use your special move for the next turn.");
                    System.out.println("====================================");
                }
            } else if (option == 2) {
                // Defend: half damage, +5 on the next attack
                incoming = incoming / 2;
                bonus = 5;
                System.out.println("You defend! Next normal attack +5.");
            } else if (option == 3) {
                // Heal with a potion
                if (potions == 0 || hp == maxHP) {
                    System.out.println("You can't heal now!");
                    continue; // choose again, the enemy waits
                }
                potions--;
                hp = hp + POTION_HEAL;
                if (hp > maxHP) {
                    hp = maxHP;
                }
                System.out.println("You heal. HP: " + hp);
            } else if (option == 4) {
                if (!specialReady) {
                    System.out.println("Land a critical hit to ready your Special Move.");
                    continue;
                }
                specialReady = false;
                dealt = specialDamage(weapon);
                System.out.println("SPECIAL MOVE HITS!");
            }

            // Apply the player's damage
            if (dealt > 0) {
                enemyHP = enemyHP - dealt;
                if (enemyHP < 0) {
                    enemyHP = 0;
                }
                System.out.println("You dealt " + dealt + " damage.");
            }

            // Enemy attacks back if it is still alive
            if (enemyHP > 0) {
                hp = hp - incoming;
                if (hp < 0) {
                    hp = 0;
                }
                System.out.println(enemy + " dealt " + incoming + " damage.");
            }
            turn++;
        }

        if (hp > 0) {
            System.out.println("\nYou defeated " + enemy + "!");
        }
    }

    // Prints a health bar of 20 characters
    static void healthBar(String name, int hp, int maxHP) {
        System.out.print("[");
        for (int i = 0; i < 20; i++) {
            if (i * maxHP < hp * 20) {
                System.out.print("#");
            } else {
                System.out.print("-");
            }
        }
        System.out.println("] " + name + " " + hp + "/" + maxHP);
    }

    static int critChance(String type, int weapon) {
        int base = 15;
        if (type.equals("archer")) {
            base = 25;
        }
        return base + 3 * weapon;
    }

    static int specialDamage(int weapon) {
        if (weapon == 1) {
            return 45;
        } else if (weapon == 2) {
            return 55;
        } else if (weapon == 3) {
            return 75;
        } else {
            return 32;
        }
    }

    // Random integer between min and max, including both endpoints
    static int randomNumber(int min, int max) {
        return min + (int) (Math.random() * (max - min + 1));
    }

    // Asks for a number between min and max until it is valid
    static int askOption(int min, int max) {
        int option = sc.nextInt();
        while (option < min || option > max) {
            System.out.print("Invalid. Choose " + min + "-" + max + ": ");
            option = sc.nextInt();
        }
        sc.nextLine(); // clears the Enter
        return option;
    }

    // Asks for a name that is not empty
    static String askName() {
        System.out.print("Hero name: ");
        String name = sc.nextLine().trim();
        while (name.isEmpty()) {
            System.out.print("Name can't be empty: ");
            name = sc.nextLine().trim();
        }
        return name;
    }

    // Asks for the class and checks it with equals()
    static String askClass() {
        System.out.print("Class (warrior / mage / archer): ");
        String type = sc.nextLine().trim().toLowerCase();
        while (!type.equals("warrior") && !type.equals("mage")
                && !type.equals("archer")) {
            System.out.print("Invalid. Type warrior, mage or archer: ");
            type = sc.nextLine().trim().toLowerCase();
        }
        return type;
    }

    // Starting HP of each class
    static int startHP(String type) {
        if (type.equals("warrior")) {
            return 120;
        } else if (type.equals("mage")) {
            return 90;
        } else {
            return 100;
        }
    }

    // Starting damage of each class
    static int startDamage(String type) {
        if (type.equals("warrior")) {
            return 15;
        } else if (type.equals("mage")) {
            return 17;
        } else {
            return 14;
        }
    }

    // Price of each weapon level
    static int weaponPrice(int level) {
        if (level == 1) {
            return 50;
        } else if (level == 2) {
            return 110;
        } else {
            return 200;
        }
    }

    // Extra damage of each weapon level (0 = no weapon)
    static int weaponDamage(int level) {
        if (level == 1) {
            return 10;
        } else if (level == 2) {
            return 15;
        } else if (level == 3) {
            return 30;
        } else {
            return 0;
        }
    }

    // Weapon name for each class and level
    static String weaponName(String type, int level) {
        if (type.equals("warrior")) {
            if (level == 1) {
                return "Demon-Slayer Sword";
            } else if (level == 2) {
                return "Demon-Dweller Sword";
            } else {
                return "Demon-Slasher Sword";
            }
        } else if (type.equals("mage")) {
            if (level == 1) {
                return "Scepter";
            } else if (level == 2) {
                return "Elder Wand";
            } else {
                return "Staff of Ainz Ooal Gown";
            }
        } else {
            if (level == 1) {
                return "Compound Bow";
            } else if (level == 2) {
                return "Erdtree Bow";
            } else {
                return "Spirit of Euros";
            }
        }
    }
}
