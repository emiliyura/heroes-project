package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.UnitTargetPathFinder;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class UnitTargetPathFinderImpl implements UnitTargetPathFinder {
    private static final int WIDTH = 27;
    private static final int HEIGHT = 21;

    @Override
    public List<Edge> getTargetPath(Unit attackUnit, Unit targetUnit, List<Unit> existingUnitList) {
        if (attackUnit == null || targetUnit == null) return Collections.emptyList();
        int sx = attackUnit.getxCoordinate(), sy = attackUnit.getyCoordinate();
        int tx = targetUnit.getxCoordinate(), ty = targetUnit.getyCoordinate();
        if (!inside(sx, sy) || !inside(tx, ty) || (sx == tx && sy == ty)) {
            return Collections.emptyList();
        }
        boolean[][] blocked = new boolean[WIDTH][HEIGHT];
        if (existingUnitList != null) {
            for (Unit unit : existingUnitList) {
                if (unit != null && unit != attackUnit && unit.isAlive()
                        && inside(unit.getxCoordinate(), unit.getyCoordinate())) {
                    blocked[unit.getxCoordinate()][unit.getyCoordinate()] = true;
                }
            }
        }
        blocked[tx][ty] = true;
        boolean[][] visited = new boolean[WIDTH][HEIGHT];
        int[][] parentX = new int[WIDTH][HEIGHT], parentY = new int[WIDTH][HEIGHT];
        ArrayDeque<Integer> queue = new ArrayDeque<>();
        queue.add(sx * HEIGHT + sy);
        visited[sx][sy] = true;
        while (!queue.isEmpty()) {
            int cell = queue.removeFirst(), x = cell / HEIGHT, y = cell % HEIGHT;
            if (Math.max(Math.abs(x - tx), Math.abs(y - ty)) == 1) {
                List<Edge> path = new ArrayList<>();
                // The game treats an empty path as a failed attack. An already
                // adjacent unit therefore receives its current cell.
                if (x == sx && y == sy) {
                    path.add(new Edge(sx, sy));
                    return path;
                }
                while (x != sx || y != sy) {
                    path.add(new Edge(x, y));
                    int px = parentX[x][y], py = parentY[x][y];
                    x = px;
                    y = py;
                }
                Collections.reverse(path);
                return path;
            }
            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    if (dx == 0 && dy == 0) continue;
                    int nx = x + dx, ny = y + dy;
                    if (!inside(nx, ny) || blocked[nx][ny] || visited[nx][ny]) continue;
                    visited[nx][ny] = true;
                    parentX[nx][ny] = x;
                    parentY[nx][ny] = y;
                    queue.addLast(nx * HEIGHT + ny);
                }
            }
        }
        return Collections.emptyList();
    }

    private static boolean inside(int x, int y) {
        return x >= 0 && x < WIDTH && y >= 0 && y < HEIGHT;
    }
}
