package cz.spseiostrava.kac.sudoku_skola;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/** Nastavení uživatele: přezdívka, profilová fotka a jazyk aplikace. */
public class SettingsActivity extends AppCompatActivity {

    private UserPrefs prefs;
    private ImageView avatar;
    private TextInputLayout nickLayout;
    private TextInputEditText nickInput;

    /** Systémový výběr fotek – nepotřebuje žádná oprávnění. */
    private final ActivityResultLauncher<PickVisualMediaRequest> pickPhoto =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri == null) return;
                if (prefs.saveAvatar(uri)) {
                    showAvatar();
                } else {
                    Toast.makeText(this, R.string.settings_photo_error, Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_settings);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        prefs = new UserPrefs(this);
        avatar = findViewById(R.id.avatar);
        nickLayout = findViewById(R.id.nickLayout);
        nickInput = findViewById(R.id.nickInput);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        // Při změně jazyka se aktivita znovu vytvoří – rozepsaný text obnoví systém sám.
        if (savedInstanceState == null) {
            nickInput.setText(prefs.getNick());
        }
        showAvatar();

        findViewById(R.id.btnChangePhoto).setOnClickListener(v -> pickPhoto.launch(
                new PickVisualMediaRequest.Builder()
                        .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                        .build()));
        findViewById(R.id.btnRemovePhoto).setOnClickListener(v -> {
            prefs.removeAvatar();
            showAvatar();
        });

        setupLanguage();

        findViewById(R.id.btnSave).setOnClickListener(v -> save());
    }

    private void setupLanguage() {
        RadioGroup group = findViewById(R.id.languageGroup);
        String current = LanguageHelper.getCurrent();
        if (LanguageHelper.CZECH.equals(current)) {
            group.check(R.id.langCzech);
        } else if (LanguageHelper.ENGLISH.equals(current)) {
            group.check(R.id.langEnglish);
        } else {
            group.check(R.id.langSystem);
        }
        // Jazyk se mění hned po výběru, aby uživatel viděl výsledek.
        group.setOnCheckedChangeListener((g, checkedId) -> {
            if (checkedId == R.id.langCzech) {
                LanguageHelper.set(LanguageHelper.CZECH);
            } else if (checkedId == R.id.langEnglish) {
                LanguageHelper.set(LanguageHelper.ENGLISH);
            } else {
                LanguageHelper.set(LanguageHelper.SYSTEM);
            }
        });
    }

    private void showAvatar() {
        Bitmap photo = prefs.loadAvatar();
        if (photo != null) {
            avatar.setImageBitmap(photo);
        } else {
            avatar.setImageResource(R.drawable.default_avatar);
        }
        findViewById(R.id.btnRemovePhoto).setEnabled(photo != null);
    }

    private void save() {
        String nick = nickInput.getText() == null ? "" : nickInput.getText().toString().trim();
        if (nick.isEmpty()) {
            nickLayout.setError(getString(R.string.settings_nick_empty));
            return;
        }
        nickLayout.setError(null);
        prefs.setNick(nick);
        Toast.makeText(this, R.string.settings_saved, Toast.LENGTH_SHORT).show();
        finish();
    }
}
