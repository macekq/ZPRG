package cz.spseiostrava.kac.sudoku_skola;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButtonToggleGroup;

/** Úvodní obrazovka: profil, výběr obtížnosti, spuštění hry a přechod do nastavení. */
public class MainActivity extends AppCompatActivity {

    private UserPrefs prefs;
    private ImageView avatar;
    private TextView greeting;
    private MaterialButtonToggleGroup difficultyGroup;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        prefs = new UserPrefs(this);
        avatar = findViewById(R.id.avatar);
        greeting = findViewById(R.id.greeting);
        difficultyGroup = findViewById(R.id.difficultyGroup);

        difficultyGroup.check(buttonIdFor(prefs.getDifficulty()));
        difficultyGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) prefs.setDifficulty(difficultyFor(checkedId));
        });

        findViewById(R.id.btnPlay).setOnClickListener(v -> {
            Intent intent = new Intent(this, GameActivity.class);
            intent.putExtra(GameActivity.EXTRA_DIFFICULTY, prefs.getDifficulty().name());
            startActivity(intent);
        });
        findViewById(R.id.btnSettings).setOnClickListener(v -> openSettings());
        findViewById(R.id.settingsIcon).setOnClickListener(v -> openSettings());
        avatar.setOnClickListener(v -> openSettings());
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Po návratu z nastavení zobrazíme aktuální přezdívku a fotku.
        String nick = prefs.getNick();
        greeting.setText(nick.isEmpty()
                ? getString(R.string.home_greeting_no_nick)
                : getString(R.string.home_greeting, nick));

        Bitmap photo = prefs.loadAvatar();
        if (photo != null) {
            avatar.setImageBitmap(photo);
        } else {
            avatar.setImageResource(R.drawable.default_avatar);
        }
    }

    private void openSettings() {
        startActivity(new Intent(this, SettingsActivity.class));
    }

    private static int buttonIdFor(Difficulty d) {
        switch (d) {
            case SUPER_EZ: return R.id.btnSuperEz;
            case MEDIUM: return R.id.btnMedium;
            case HARD: return R.id.btnHard;
            default: return R.id.btnEasy;
        }
    }

    private static Difficulty difficultyFor(int buttonId) {
        if (buttonId == R.id.btnSuperEz) return Difficulty.SUPER_EZ;
        if (buttonId == R.id.btnMedium) return Difficulty.MEDIUM;
        if (buttonId == R.id.btnHard) return Difficulty.HARD;
        return Difficulty.EASY;
    }
}
