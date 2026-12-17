package cz.spseiostrava.kac.sudoku_skola;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.appbar.MaterialToolbar;

/** Herní obrazovka – zatím jen zástupce, dostane zvolenou obtížnost. */
public class GameActivity extends AppCompatActivity {

    public static final String EXTRA_DIFFICULTY = "difficulty";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_game);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        Difficulty difficulty = Difficulty.fromName(getIntent().getStringExtra(EXTRA_DIFFICULTY));

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle(getString(R.string.game_title, getString(difficulty.labelRes)));
        toolbar.setNavigationOnClickListener(v -> finish());

        TextView placeholder = findViewById(R.id.placeholder);
        placeholder.setText(getString(R.string.game_placeholder, difficulty.givens));
    }
}
