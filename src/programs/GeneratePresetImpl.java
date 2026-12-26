
package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.GeneratePreset;

import java.util.*;

public class GeneratePresetImpl implements GeneratePreset {

    @Override
    public Army generate(List<Unit> unitList, int maxPoints) {

        Army army = new Army();

        List<Unit> sortedUnits = new ArrayList<>(unitList);

        sortedUnits.sort((u1, u2) -> {
            double attack1 = (double) u1.getBaseAttack() / u1.getCost();
            double attack2 = (double) u2.getBaseAttack() / u2.getCost();

            int result = Double.compare(attack2, attack1);

            if (result != 0) {
                return result;
            }

            double health1 = (double) u1.getHealth() / u1.getCost();
            double health2 = (double) u2.getHealth() / u2.getCost();

            return Double.compare(health2, health1);
        });

        Map<String, Integer> unitTypeCount = new HashMap<>();
        Set<String> occupiedCoordinates = new HashSet<>();

        Random random = new Random();
        int remainingPoints = maxPoints;

        for (Unit template : sortedUnits) {

            String unitType = template.getUnitType();
            int cost = template.getCost();

            int count = unitTypeCount.getOrDefault(unitType, 0);

            while (count < 11 && remainingPoints >= cost
                    && occupiedCoordinates.size() < 63) {

                int[] coordinates = findAvailableCoordinates(
                        occupiedCoordinates, random
                );

                if (coordinates == null) {
                    break;
                }

                int x = coordinates[0];
                int y = coordinates[1];

                Unit unit = new Unit(
                        template.getName() + " " + (count + 1),
                        template.getUnitType(),
                        template.getHealth(),
                        template.getBaseAttack(),
                        template.getCost(),
                        template.getAttackType(),
                        template.getAttackBonuses(),
                        template.getDefenceBonuses(),
                        x,
                        y
                );

                army.getUnits().add(unit);

                remainingPoints -= cost;
                count++;

                unitTypeCount.put(unitType, count);
            }

            if (occupiedCoordinates.size() >= 63) {
                break;
            }
        }

        army.setPoints(maxPoints - remainingPoints);

        return army;
    }

    private int[] findAvailableCoordinates(
            Set<String> occupiedCoordinates,
            Random random
    ) {

        for (int attempt = 0; attempt < 100; attempt++) {
            int x = random.nextInt(3);
            int y = random.nextInt(21);

            String coordinate = x + ":" + y;

            if (occupiedCoordinates.add(coordinate)) {
                return new int[]{x, y};
            }
        }

        for (int x = 0; x < 3; x++) {
            for (int y = 0; y < 21; y++) {
                String coordinate = x + ":" + y;

                if (occupiedCoordinates.add(coordinate)) {
                    return new int[]{x, y};
                }
            }
        }

        return null;
    }
}
