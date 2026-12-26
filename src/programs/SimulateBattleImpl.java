package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;

import java.util.Comparator;
import java.util.HashSet;
import java.util.PriorityQueue;
import java.util.Set;

public class SimulateBattleImpl implements SimulateBattle {

    private PrintBattleLog printBattleLog;

    @Override
    public void simulate(Army playerArmy, Army computerArmy)
            throws InterruptedException {

        int round = 0;

        while (countAlive(playerArmy) > 0
                && countAlive(computerArmy) > 0) {

            Set<Unit> playerActed = new HashSet<>();
            Set<Unit> computerActed = new HashSet<>();

            boolean attackPerformed = false;
            boolean playerTurn = true;

            while (true) {

                PriorityQueue<Unit> playerQueue =
                        createQueue(playerArmy, playerActed);

                PriorityQueue<Unit> computerQueue =
                        createQueue(computerArmy, computerActed);

                if (playerQueue.isEmpty() && computerQueue.isEmpty()) {
                    break;
                }

                if (countAlive(playerArmy) == 0
                        || countAlive(computerArmy) == 0) {
                    break;
                }

                Unit unit = null;

                if (playerTurn && !playerQueue.isEmpty()) {
                    unit = playerQueue.poll();
                    playerActed.add(unit);
                } else if (!playerTurn && !computerQueue.isEmpty()) {
                    unit = computerQueue.poll();
                    computerActed.add(unit);
                } else if (!playerQueue.isEmpty()) {
                    unit = playerQueue.poll();
                    playerActed.add(unit);
                } else if (!computerQueue.isEmpty()) {
                    unit = computerQueue.poll();
                    computerActed.add(unit);
                }

                if (unit != null && unit.isAlive()) {
                    Unit target = unitAttack(unit);

                    if (target != null) {
                        attackPerformed = true;
                    }
                }

                playerTurn = !playerTurn;
            }

            if (!attackPerformed) {
                System.out.println("No available targets. Battle is over!");
                break;
            }

            round++;

            int playerAlive = countAlive(playerArmy);
            int computerAlive = countAlive(computerArmy);

            System.out.println();
            System.out.println("Round " + round + " is over!");
            System.out.println("Player army has " + playerAlive + " units");
            System.out.println("Computer army has " + computerAlive + " units");
            System.out.println();
        }

        System.out.println("Battle is over!");
    }

    private PriorityQueue<Unit> createQueue(
            Army army,
            Set<Unit> acted
    ) {

        PriorityQueue<Unit> queue = new PriorityQueue<>(
                Comparator.comparingInt(Unit::getBaseAttack).reversed()
        );

        for (Unit unit : army.getUnits()) {
            if (unit.isAlive()
                    && unit.getProgram() != null
                    && !acted.contains(unit)) {
                queue.add(unit);
            }
        }

        return queue;
    }

    private int countAlive(Army army) {
        return (int) army.getUnits().stream()
                .filter(Unit::isAlive)
                .count();
    }

    private Unit unitAttack(Unit unit) throws InterruptedException {
        Unit target = unit.getProgram().attack();
        printBattleLog.printBattleLog(unit, target);
        return target;
    }
}
