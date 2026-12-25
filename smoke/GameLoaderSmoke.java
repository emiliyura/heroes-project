import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.user.UserSwordsmanProgram;
import com.battle.heroes.army.programs.computer.ComputerSwordsmanProgram;
import com.battle.heroes.loader.ClassLoader;
import com.battle.heroes.util.GameSpeedUtil;
import java.util.List;
import java.util.Map;

/** Run from the prepared game directory with the game JAR on the classpath. */
public class GameLoaderSmoke {
    public static void main(String[] args) throws Exception {
        var generator = ClassLoader.getGeneratePreset();
        var front = ClassLoader.getSuitableForAttackUnitsFinder();
        var path = ClassLoader.getUnitTargetPathFinder();
        var battle = ClassLoader.getSimulateBattle();
        if (generator == null || front == null || path == null || battle == null)
            throw new AssertionError("Game loader did not find implementations");
        Unit p = new Unit("P 1", "Swordsman", 10, 10, 5, "Close combat",
                Map.of(), Map.of(), 24, 10);
        Unit c = new Unit("C 1", "Swordsman", 10, 10, 5, "Close combat",
                Map.of(), Map.of(), 2, 10);
        Army player = new Army(List.of(p)), computer = new Army(List.of(c));
        var speed = new GameSpeedUtil(0);
        p.setProgram(new UserSwordsmanProgram(p, player, computer, speed, front, path));
        c.setProgram(new ComputerSwordsmanProgram(c, computer, player, speed, front, path));
        battle.simulate(player, computer);
        if (c.isAlive() || !p.isAlive()) throw new AssertionError("Unexpected battle result");
        System.out.println("Game loader and melee battle: OK");
    }
}
