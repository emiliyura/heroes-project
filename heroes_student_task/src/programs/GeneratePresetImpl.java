package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.GeneratePreset;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class GeneratePresetImpl implements GeneratePreset {
    private static final int TYPE_LIMIT = 11;

    @Override
    public Army generate(List<Unit> unitList, int maxPoints) {
        Army army = new Army();
        if (unitList == null || maxPoints <= 0) return army;

        List<Unit> types = new ArrayList<>();
        for (Unit unit : unitList) {
            if (unit != null && unit.getCost() > 0) types.add(unit);
        }
        // Compare ratios by cross multiplication to avoid floating-point rounding.
        types.sort((a, b) -> {
            int attack = Long.compare((long) b.getBaseAttack() * a.getCost(),
                                      (long) a.getBaseAttack() * b.getCost());
            if (attack != 0) return attack;
            return Long.compare((long) b.getHealth() * a.getCost(),
                                (long) a.getHealth() * b.getCost());
        });
        Set<String> seen = new HashSet<>();
        int spent = 0;
        int slot = 0;
        for (Unit template : types) {
            if (!seen.add(template.getUnitType())) continue;
            int count = Math.min(TYPE_LIMIT, (maxPoints - spent) / template.getCost());
            for (int i = 0; i < count; i++) {
                // Computer deploys in columns 0..2. Fill even rows first.
                int column = slot / 21;
                int rowInColumn = slot % 21;
                int y = rowInColumn < 11 ? rowInColumn * 2 : (rowInColumn - 11) * 2 + 1;
                if (column >= 3) break;
                Unit copy = new Unit(template.getUnitType() + " " + (i + 1),
                        template.getUnitType(), template.getHealth(), template.getBaseAttack(),
                        template.getCost(), template.getAttackType(),
                        template.getAttackBonuses() == null ? null : new HashMap<>(template.getAttackBonuses()),
                        template.getDefenceBonuses() == null ? null : new HashMap<>(template.getDefenceBonuses()),
                        2 - column, y);
                army.getUnits().add(copy);
                spent += template.getCost();
                slot++;
            }
        }
        army.setPoints(spent);
        return army;
    }
}
