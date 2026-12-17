package cz.spseiostrava.kac.sudoku_skola;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;

import androidx.annotation.Nullable;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/** Uložená uživatelská nastavení: přezdívka, profilová fotka a zvolená obtížnost. */
public final class UserPrefs {

    private static final String PREFS = "user_prefs";
    private static final String KEY_NICK = "nick";
    private static final String KEY_DIFFICULTY = "difficulty";
    private static final String AVATAR_FILE = "avatar.jpg";
    private static final int AVATAR_MAX_SIZE = 512;

    private final Context context;
    private final SharedPreferences prefs;

    public UserPrefs(Context context) {
        this.context = context.getApplicationContext();
        this.prefs = this.context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public String getNick() {
        return prefs.getString(KEY_NICK, "");
    }

    public void setNick(String nick) {
        prefs.edit().putString(KEY_NICK, nick.trim()).apply();
    }

    public Difficulty getDifficulty() {
        return Difficulty.fromName(prefs.getString(KEY_DIFFICULTY, null));
    }

    public void setDifficulty(Difficulty difficulty) {
        prefs.edit().putString(KEY_DIFFICULTY, difficulty.name()).apply();
    }

    private File avatarFile() {
        return new File(context.getFilesDir(), AVATAR_FILE);
    }

    /** Vrátí profilovou fotku, nebo null, pokud žádná není. */
    @Nullable
    public Bitmap loadAvatar() {
        File f = avatarFile();
        return f.exists() ? BitmapFactory.decodeFile(f.getAbsolutePath()) : null;
    }

    /** Načte vybraný obrázek, zmenší ho a uloží do interního úložiště aplikace. */
    public boolean saveAvatar(Uri source) {
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            try (InputStream in = context.getContentResolver().openInputStream(source)) {
                BitmapFactory.decodeStream(in, null, bounds);
            }
            int sample = 1;
            while (bounds.outWidth / (sample * 2) >= AVATAR_MAX_SIZE
                    && bounds.outHeight / (sample * 2) >= AVATAR_MAX_SIZE) {
                sample *= 2;
            }
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = sample;
            Bitmap bitmap;
            try (InputStream in = context.getContentResolver().openInputStream(source)) {
                bitmap = BitmapFactory.decodeStream(in, null, opts);
            }
            if (bitmap == null) return false;
            try (OutputStream out = new FileOutputStream(avatarFile())) {
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out);
            }
            return true;
        } catch (IOException | SecurityException e) {
            return false;
        }
    }

    public void removeAvatar() {
        //noinspection ResultOfMethodCallIgnored
        avatarFile().delete();
    }
}
