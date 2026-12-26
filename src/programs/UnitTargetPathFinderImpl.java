package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.UnitTargetPathFinder;

import java.util.*;

public class UnitTargetPathFinderImpl implements UnitTargetPathFinder {

    private static final int WIDTH = 27;
    private static final int HEIGHT = 21;

    private static final int[][] DIRECTIONS = {
            {-1, 0}, {1, 0}, {0, -1}, {0, 1},
            {-1, -1}, {1, 1}, {-1, 1}, {1, -1}
    };

    @Override
    public List<Edge> getTargetPath(Unit attackUnit, Unit targetUnit,
                                    List<Unit> existingUnitList) {

        int startX = attackUnit.getxCoordinate();
        int startY = attackUnit.getyCoordinate();

        int targetX = targetUnit.getxCoordinate();
        int targetY = targetUnit.getyCoordinate();

        List<Edge> path = new ArrayList<>();

        if (!isInside(startX, startY) || !isInside(targetX, targetY)) {
            return path;
        }

        boolean[][] blocked = new boolean[WIDTH][HEIGHT];
        boolean[][] visited = new boolean[WIDTH][HEIGHT];
        Edge[][] previous = new Edge[WIDTH][HEIGHT];

        // Отмечаем занятые клетки
        for (Unit unit : existingUnitList) {
            if (unit == null || unit == attackUnit || unit == targetUnit || !unit.isAlive()) {
                continue;
            }

            int x = unit.getxCoordinate();
            int y = unit.getyCoordinate();

            if (isInside(x, y)) {
                blocked[x][y] = true;
            }
        }

        Queue<Edge> queue = new ArrayDeque<>();

        queue.add(new Edge(startX, startY));
        visited[startX][startY] = true;

        // Поиск кратчайшего пути
        while (!queue.isEmpty()) {
            Edge current = queue.poll();

            int x = current.getX();
            int y = current.getY();

            if (x == targetX && y == targetY) {
                break;
            }

            for (int[] direction : DIRECTIONS) {
                int nextX = x + direction[0];
                int nextY = y + direction[1];

                if (!isInside(nextX, nextY)
                        || blocked[nextX][nextY]
                        || visited[nextX][nextY]) {
                    continue;
                }

                visited[nextX][nextY] = true;
                previous[nextX][nextY] = current;

                queue.add(new Edge(nextX, nextY));
            }
        }

        if (!visited[targetX][targetY]) {
            return path;
        }

        // Восстанавливаем путь от цели к атакующему
        Edge current = new Edge(targetX, targetY);

        while (current != null) {
            path.add(current);
            current = previous[current.getX()][current.getY()];
        }

        Collections.reverse(path);

        return path;
    }

    private boolean isInside(int x, int y) {
        return x >= 0 && x < WIDTH && y >= 0 && y < HEIGHT;
    }
}