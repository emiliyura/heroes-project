package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.SuitableForAttackUnitsFinder;

import java.util.List;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

public class SuitableForAttackUnitsFinderImpl implements SuitableForAttackUnitsFinder {

    @Override
    public List<Unit> getSuitableUnits(List<List<Unit>> unitsByRow, boolean isLeftArmyTarget) {
        Map<Integer, Unit> front = new LinkedHashMap<>();
        if (unitsByRow == null) return new ArrayList<>();
        for (List<Unit> column : unitsByRow) {
            if (column == null) continue;
            for (Unit unit : column) {
                if (unit == null || !unit.isAlive()) continue;
                int y = unit.getyCoordinate();
                Unit previous = front.get(y);
                if (previous == null || (isLeftArmyTarget
                        ? unit.getxCoordinate() > previous.getxCoordinate()
                        : unit.getxCoordinate() < previous.getxCoordinate())) {
                    front.put(y, unit);
                }
            }
        }
        return new ArrayList<>(front.values());
    }
}
