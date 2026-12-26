package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.SuitableForAttackUnitsFinder;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SuitableForAttackUnitsFinderImpl implements SuitableForAttackUnitsFinder {

    @Override
    public List<Unit> getSuitableUnits(
            List<List<Unit>> unitsByRow,
            boolean isLeftArmyTarget
    ) {

        List<Unit> suitableUnits = new ArrayList<>();
        List<Set<Integer>> occupiedYByRow = new ArrayList<>();

        int startRow = isLeftArmyTarget ? 2 : 0;
        int direction = isLeftArmyTarget ? -1 : 1;

        for (List<Unit> row : unitsByRow) {
            Set<Integer> occupiedY = new HashSet<>();

            for (Unit unit : row) {
                if (unit != null && unit.isAlive()) {
                    occupiedY.add(unit.getyCoordinate());
                }
            }

            occupiedYByRow.add(occupiedY);
        }

        for (int i = 0; i < unitsByRow.size(); i++) {

            List<Unit> row = unitsByRow.get(i);

            for (Unit unit : row) {

                if (unit == null || !unit.isAlive()) {
                    continue;
                }

                if (i == startRow) {
                    suitableUnits.add(unit);
                    continue;
                }

                int adjacentRow = i - direction;

                if (adjacentRow < 0 || adjacentRow >= unitsByRow.size()) {
                    continue;
                }

                boolean hasBlockingUnit = occupiedYByRow
                        .get(adjacentRow)
                        .contains(unit.getyCoordinate());

                if (!hasBlockingUnit) {
                    suitableUnits.add(unit);
                }
            }
        }

        if (suitableUnits.isEmpty()) {
            System.out.println("Unit can not find target for attack!");
        }

        return suitableUnits;
    }
}