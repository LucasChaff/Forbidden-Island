import java.util.EnumSet;

public final class ModelTest {
    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }

    public static void main(String[] args) {
        Ile island = new Ile(3);
        int heliports = 0;
        var artifacts = EnumSet.noneOf(TypeArtefact.class);
        for (int x = 0; x < 3; x++) {
            for (int y = 0; y < 3; y++) {
                Tuile tile = island.getTuile(x, y);
                if (tile.estHeliport()) heliports++;
                if (tile.contientArtefact()) {
                    check(!tile.estHeliport(), "Artifact on heliport");
                    check(artifacts.add(tile.getTypeArtefact()), "Duplicate artifact");
                }
            }
        }
        check(heliports == 1, "Expected one heliport");
        check(artifacts.size() == 4, "Expected four artifacts");
        check(island.getTuile(-1, 0) == null && island.getTuile(3, 0) == null, "Bounds");
        Tuile tile = new Tuile("Test");
        tile.inonder();
        check(tile.estInondee() && !tile.estSubmergee(), "First flood");
        tile.assecher();
        check(!tile.estInondee(), "Drain");
        tile.inonder();
        tile.inonder();
        check(tile.estSubmergee(), "Second flood");
        System.out.println("Model checks passed");
    }
}
