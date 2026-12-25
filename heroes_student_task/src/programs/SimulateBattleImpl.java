package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SimulateBattleImpl implements SimulateBattle {
    private PrintBattleLog printBattleLog; // Позволяет логировать. Использовать после каждой атаки юнита

    @Override
    public void simulate(Army playerArmy, Army computerArmy) throws InterruptedException {
        List<Unit> players = new ArrayList<>(playerArmy.getUnits());
        List<Unit> computers = new ArrayList<>(computerArmy.getUnits());
        while (hasAlive(players) && hasAlive(computers)) {
            List<Unit> left = livingByAttack(players);
            List<Unit> right = livingByAttack(computers);
            boolean playerFirst = left.get(0).getBaseAttack() >= right.get(0).getBaseAttack();
            int l = 0, r = 0;
            long before = totalHealth(players) + totalHealth(computers);
            while (l < left.size() || r < right.size()) {
                if (!hasAlive(players) || !hasAlive(computers)) return;
                while (l < left.size() && !left.get(l).isAlive()) l++;
                while (r < right.size() && !right.get(r).isAlive()) r++;
                if (l == left.size() && r == right.size()) break;
                if ((playerFirst && l < left.size()) || r >= right.size()) {
                    Unit unit = left.get(l++);
                    attack(unit);
                } else {
                    Unit unit = right.get(r++);
                    attack(unit);
                }
                playerFirst = !playerFirst;
            }
            // Stop if a complete round did not reduce the remaining health.
            if (totalHealth(players) + totalHealth(computers) >= before) return;
        }
    }

    private void attack(Unit unit) throws InterruptedException {
        Unit target = unit.getProgram().attack();
        if (printBattleLog != null) printBattleLog.printBattleLog(unit, target);
    }

    private static boolean hasAlive(List<Unit> units) {
        for (Unit unit : units) if (unit.isAlive()) return true;
        return false;
    }

    private static List<Unit> livingByAttack(List<Unit> units) {
        List<Unit> result = new ArrayList<>();
        for (Unit unit : units) if (unit.isAlive()) result.add(unit);
        result.sort(Comparator.comparingInt(Unit::getBaseAttack).reversed());
        return result;
    }

    private static long totalHealth(List<Unit> units) {
        long result = 0;
        for (Unit unit : units) if (unit.isAlive()) result += Math.max(0, unit.getHealth());
        return result;
    }
}
