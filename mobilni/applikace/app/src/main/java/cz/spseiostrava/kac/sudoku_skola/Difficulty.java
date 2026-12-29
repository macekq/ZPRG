package cz.spseiostrava.kac.sudoku_skola;

import androidx.annotation.StringRes;

/** Obtížnost hry. {@code givens} = kolik čísel je na začátku vyplněno,
 * {@code uroven} = hodnota pro Sudoku.removeBasedOnDifficulty. */
public enum Difficulty {
    SUPER_EZ(R.string.difficulty_super_ez, 67, -2), // showcase
    EASY(R.string.difficulty_easy, 40, 0),
    MEDIUM(R.string.difficulty_medium, 32, 1),
    HARD(R.string.difficulty_hard, 26, 2);

    @StringRes
    public final int labelRes;
    public final int givens;
    public final int uroven;

    Difficulty(@StringRes int labelRes, int givens, int uroven) {
        this.labelRes = labelRes;
        this.givens = givens;
        this.uroven = uroven;
    }

    public static Difficulty fromName(String name) {
        if (name != null) {
            for (Difficulty d : values()) {
                if (d.name().equals(name)) return d;
            }
        }
        return EASY;
    }
}
