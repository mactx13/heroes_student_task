
package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;

import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

public class SimulateBattleImpl implements SimulateBattle {

    private PrintBattleLog printBattleLog;

    @Override
    public void simulate(Army playerArmy, Army computerArmy)
            throws InterruptedException {

        int round = 0;

        while (true) {

            List<Unit> playerUnits = playerArmy.getUnits().stream()
                    .filter(Unit::isAlive)
                    .toList();

            List<Unit> computerUnits = computerArmy.getUnits().stream()
                    .filter(Unit::isAlive)
                    .toList();

            if (playerUnits.isEmpty() || computerUnits.isEmpty()) {
                break;
            }

            PriorityQueue<Unit> playerQueue = new PriorityQueue<>(
                    Comparator.comparingInt(Unit::getBaseAttack).reversed()
            );

            PriorityQueue<Unit> computerQueue = new PriorityQueue<>(
                    Comparator.comparingInt(Unit::getBaseAttack).reversed()
            );

            playerQueue.addAll(playerUnits.stream()
                    .filter(unit -> unit.getProgram() != null)
                    .toList());

            computerQueue.addAll(computerUnits.stream()
                    .filter(unit -> unit.getProgram() != null)
                    .toList());

            while (!playerQueue.isEmpty() || !computerQueue.isEmpty()) {

                if (!playerQueue.isEmpty()) {
                    Unit unit = playerQueue.poll();

                    if (unit.isAlive() && computerArmy.getUnits().stream()
                            .anyMatch(Unit::isAlive)) {
                        unitAttack(unit);
                    }
                }

                if (!computerQueue.isEmpty()) {
                    Unit unit = computerQueue.poll();

                    if (unit.isAlive() && playerArmy.getUnits().stream()
                            .anyMatch(Unit::isAlive)) {
                        unitAttack(unit);
                    }
                }
            }

            round++;

            playerUnits = playerArmy.getUnits().stream()
                    .filter(Unit::isAlive)
                    .toList();

            computerUnits = computerArmy.getUnits().stream()
                    .filter(Unit::isAlive)
                    .toList();

            System.out.println();
            System.out.println("Round " + round + " is over!");
            System.out.println("Player army has " + playerUnits.size() + " units");
            System.out.println("Computer army has " + computerUnits.size() + " units");
            System.out.println();
        }

        System.out.println("Battle is over!");
    }

    private void unitAttack(Unit unit) throws InterruptedException {
        Unit target = unit.getProgram().attack();
        printBattleLog.printBattleLog(unit, target);
    }
}
