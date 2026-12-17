package cz.spseiostrava.kac.sudoku_skola;

import androidx.annotation.StringRes;

/** Obtížnost hry. {@code givens} = kolik čísel je na začátku vyplněno. */
public enum Difficulty {
    EASY(R.string.difficulty_easy, 40),
    MEDIUM(R.string.difficulty_medium, 32),
    HARD(R.string.difficulty_hard, 26);

    @StringRes
    public final int labelRes;
    public final int givens;

    Difficulty(@StringRes int labelRes, int givens) {
        this.labelRes = labelRes;
        this.givens = givens;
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
