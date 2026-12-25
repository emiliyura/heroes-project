package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.Program;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HeroesAlgorithmsTest {
    private static Unit unit(String type, int hp, int attack, int cost, int x, int y) {
        return new Unit(type, type, hp, attack, cost, "test", Map.of(), Map.of(), x, y);
    }

    @Test void presetRespectsBudgetLimitAndRatioPriority() {
        Unit a = unit("A", 10, 4, 2, 0, 0);
        Unit b = unit("B", 30, 6, 3, 0, 0);
        Unit c = unit("C", 100, 1, 2, 0, 0);
        Army army = new GeneratePresetImpl().generate(List.of(c, a, b), 40);
        assertEquals(39, army.getPoints());
        assertEquals(11, army.getUnits().stream().filter(u -> u.getUnitType().equals("B")).count());
        assertEquals(3, army.getUnits().stream().filter(u -> u.getUnitType().equals("A")).count());
        assertEquals(0, army.getUnits().stream().filter(u -> u.getUnitType().equals("C")).count());
        Set<String> cells = new HashSet<>();
        for (Unit u : army.getUnits()) {
            assertNotSame(a, u);
            assertNotSame(b, u);
            assertTrue(u.getxCoordinate() >= 0 && u.getxCoordinate() <= 2);
            assertTrue(u.getyCoordinate() >= 0 && u.getyCoordinate() <= 20);
            assertTrue(cells.add(u.getxCoordinate() + "," + u.getyCoordinate()));
        }
    }

    @Test void presetHandlesEmptyAndInvalidCosts() {
        GeneratePresetImpl generator = new GeneratePresetImpl();
        assertTrue(generator.generate(List.of(), 10).getUnits().isEmpty());
        assertTrue(generator.generate(List.of(unit("A", 1, 1, 0, 0, 0)), 10).getUnits().isEmpty());
        assertEquals(0, generator.generate(List.of(unit("A", 1, 1, 2, 0, 0)), -1).getPoints());
        assertTrue(generator.generate(List.of(unit("A", 1, 1, 5, 0, 0)), 4).getUnits().isEmpty());
    }

    @Test void frontDependsOnSideAndIgnoresDeadUnits() {
        Unit a = unit("a", 1, 1, 1, 0, 4);
        Unit b = unit("b", 1, 1, 1, 2, 4);
        Unit c = unit("c", 1, 1, 1, 1, 5);
        Unit dead = unit("dead", 0, 1, 1, 3, 5);
        dead.setAlive(false);
        var rows = List.of(List.of(a), List.of(c, dead), List.of(b));
        var finder = new SuitableForAttackUnitsFinderImpl();
        assertEquals(Set.of(b, c), new HashSet<>(finder.getSuitableUnits(rows, true)));
        assertEquals(Set.of(a, c), new HashSet<>(finder.getSuitableUnits(rows, false)));
        assertTrue(finder.getSuitableUnits(List.of(), true).isEmpty());
    }

    @Test void pathUsesDiagonalsAndAvoidsOccupiedCells() {
        Unit a = unit("a", 1, 1, 1, 1, 1);
        Unit target = unit("t", 1, 1, 1, 5, 5);
        Unit obstacle = unit("o", 1, 1, 1, 2, 2);
        var path = new UnitTargetPathFinderImpl().getTargetPath(a, target, List.of(a, target, obstacle));
        assertEquals(4, path.size());
        int x = 1, y = 1;
        for (Edge e : path) {
            assertTrue(Math.max(Math.abs(e.getX() - x), Math.abs(e.getY() - y)) == 1);
            assertFalse(e.getX() == 2 && e.getY() == 2);
            x = e.getX();
            y = e.getY();
        }
        assertEquals(1, Math.max(Math.abs(x - 5), Math.abs(y - 5)));
    }

    @Test void pathHandlesAdjacentAndEnclosedTarget() {
        var finder = new UnitTargetPathFinderImpl();
        Unit a = unit("a", 1, 1, 1, 0, 0);
        Unit target = unit("t", 1, 1, 1, 3, 3);
        List<Unit> blocked = new ArrayList<>();
        for (int x = 2; x <= 4; x++) for (int y = 2; y <= 4; y++) {
            if (x != 3 || y != 3) blocked.add(unit("o", 1, 1, 1, x, y));
        }
        assertTrue(finder.getTargetPath(a, target, blocked).isEmpty());
        a.setxCoordinate(2);
        a.setyCoordinate(2);
        var adjacent = finder.getTargetPath(a, target, List.of(a, target));
        assertEquals(1, adjacent.size());
        assertEquals(2, adjacent.get(0).getX());
        assertEquals(2, adjacent.get(0).getY());
    }

    private static Program program(Unit unit, Supplier<Unit> action) {
        return new Program(unit, null, null, null) {
            @Override public Unit attack() { return action.get(); } 
        };
    }

    @Test void battleAlternatesSkipsDeadAndLogsReturnedTarget() throws Exception {
        Unit p1 = unit("p1", 10, 9, 1, 0, 0);
        Unit p2 = unit("p2", 10, 3, 1, 0, 1);
        Unit c1 = unit("c1", 10, 7, 1, 1, 0);
        Unit c2 = unit("c2", 10, 2, 1, 1, 1);
        List<String> turns = new ArrayList<>();
        p1.setProgram(program(p1, () -> { turns.add("p1"); c1.setAlive(false); return c1; }));
        p2.setProgram(program(p2, () -> { turns.add("p2"); c2.setAlive(false); return c2; }));
        c1.setProgram(program(c1, () -> { fail("Dead unit acted"); return null; }));
        c2.setProgram(program(c2, () -> { turns.add("c2"); return p1; }));
        SimulateBattleImpl battle = new SimulateBattleImpl();
        Field field = SimulateBattleImpl.class.getDeclaredField("printBattleLog");
        field.setAccessible(true);
        List<Unit> logged = new ArrayList<>();
        field.set(battle, (PrintBattleLog) (u, t) -> logged.add(t));
        battle.simulate(new Army(List.of(p2, p1)), new Army(List.of(c2, c1)));
        assertEquals(List.of("p1", "c2", "p2"), turns);
        assertEquals(List.of(c1, p1, c2), logged);
    }

    @Test void battleStopsForEmptyArmyAndStalemate() throws Exception {
        Unit a = unit("a", 10, 1, 1, 0, 0);
        Unit b = unit("b", 10, 2, 1, 1, 0);
        List<Unit> turns = new ArrayList<>();
        a.setProgram(program(a, () -> { turns.add(a); return null; }));
        b.setProgram(program(b, () -> { turns.add(b); return b; }));
        var battle = new SimulateBattleImpl();
        battle.simulate(new Army(List.of()), new Army(List.of(b)));
        assertTrue(turns.isEmpty());
        battle.simulate(new Army(List.of(a)), new Army(List.of(b)));
        assertEquals(List.of(b, a), turns);
    }
}
