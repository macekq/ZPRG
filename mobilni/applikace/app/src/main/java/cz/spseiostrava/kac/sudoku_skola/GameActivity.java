package cz.spseiostrava.kac.sudoku_skola;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/** Herní obrazovka – mřížka sudoku, dostane zvolenou obtížnost. */
public class GameActivity extends AppCompatActivity {

    public static final String EXTRA_DIFFICULTY = "difficulty";

    static final int VELIKOST = 9;
    static final int BARVA_VYBRANE = Color.rgb(220, 220, 220); //svetle seda
    static final int BARVA_HRACE = Color.rgb(25, 90, 210); //modra, cisla doplnena hracem

    //stav hry, 81 znaku po radcich: [0][0] je pozice 0, [0][8] pozice 8, [1][0] pozice 9...
    //0 = prazdna bunka, 1-9 = cislo
    String deska = "000000000"
                 + "000000000"
                 + "000000000"
                 + "000000000"
                 + "000000000"
                 + "000000000"
                 + "000000000"
                 + "000000000"
                 + "000000000";

    Sudoku sudoku; //vygenerovane reseni a zadani
    Bunka vybrana; //prave vybrana bunka
    LinearLayout numberPad; //tlacitka 1-9 a mazani

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        //blbinky
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_game);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });



        //obtiznost
        Difficulty difficulty = Difficulty.fromName(getIntent().getStringExtra(EXTRA_DIFFICULTY));

        //vygenerovani sudoku a prepis zadani do desky, uroven: -2-super ez 0-easy 1-medium 2-hard
        sudoku = new Sudoku(difficulty.uroven);
        StringBuilder zadani = new StringBuilder();
        for(int[] radek : sudoku.userView)
        {
            for(int cislo : radek) zadani.append(cislo);
        }
        deska = zadani.toString();

        //toolbar
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
            toolbar.setTitle(getString(R.string.game_title, getString(difficulty.labelRes)));
            toolbar.setNavigationOnClickListener(v -> finish());

        //profilova fotka hrace, bez vlastni fotky zustane vychozi z layoutu
        ImageView avatar = findViewById(R.id.avatar);
        Bitmap fotka = new UserPrefs(this).loadAvatar();
        if(fotka != null) avatar.setImageBitmap(fotka);

        //mrizka
        GridLayout grid = findViewById(R.id.grid);
        CreateGrid(grid);

        //cisla
        numberPad = findViewById(R.id.numberPad);
        CreateNumberPad(numberPad);
        UpdateNumberPad();
    }

    void CreateGrid(GridLayout grid)
    {
        int tenka = Dp(1); //cara mezi bunkami
        int tlusta = Dp(3); //cara mezi bloky 3x3

        //vnejsi okraj stejne tlusty jako mezi bloky
        grid.setPadding(tlusta, tlusta, tlusta, tlusta);

        //mrizka se musi vejit na sirku i na vysku (toolbar, cisla a systemove listy)
        int sirkaDispleje = getResources().getDisplayMetrics().widthPixels;
        int vyskaDispleje = getResources().getDisplayMetrics().heightPixels;
        int strana = Math.min(sirkaDispleje - Dp(32), vyskaDispleje - Dp(440)); //440 = 300 + profilova fotka
        int volno = strana - 2 * grid.getPaddingLeft() - 6 * tenka - 2 * tlusta;
        int velikostBunky = volno / VELIKOST;

        for(int radek = 0; radek < VELIKOST; radek++)
        {
            for(int sloupec = 0; sloupec < VELIKOST; sloupec++)
            {
                Bunka cell = Cell(radek, sloupec, velikostBunky, tenka, tlusta);

                //cisla ze zadani jsou zamcena (nejdou vybrat) a tucna, cisla hrace modra
                if(sudoku.castecnaSudoku[radek][sloupec] == 0)
                {
                    cell.setTextColor(BARVA_HRACE);
                    cell.setOnClickListener(v -> SelectCell(cell));
                }
                else cell.setTypeface(Typeface.DEFAULT_BOLD);

                grid.addView(cell);
            }
        }
    }

    Bunka Cell(int radek, int sloupec, int velikost, int tenka, int tlusta)
    {
        Bunka cell = new Bunka(this, radek, sloupec);
            cell.setText(CisloText(deska.charAt(cell.Index())));
            cell.setBackgroundColor(Color.WHITE);
            cell.setTextColor(Color.BLACK);
            cell.setGravity(Gravity.CENTER);
            cell.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);

        GridLayout.LayoutParams params = new GridLayout.LayoutParams(GridLayout.spec(radek), GridLayout.spec(sloupec));
            params.width = velikost;
            params.height = velikost;

        //mezera za bunkou, za kazdou treti tlusta, na kraji zadna
        if(sloupec == VELIKOST - 1) params.rightMargin = 0;
        else params.rightMargin = sloupec % 3 == 2 ? tlusta : tenka;

        if(radek == VELIKOST - 1) params.bottomMargin = 0;
        else params.bottomMargin = radek % 3 == 2 ? tlusta : tenka;

        cell.setLayoutParams(params);
        return cell;
    }

    void SelectCell(Bunka cell)
    {
        if(vybrana != null) vybrana.setBackgroundColor(Color.WHITE);

        vybrana = cell;
        vybrana.setBackgroundColor(BARVA_VYBRANE);
        UpdateNumberPad();
    }

    void CreateNumberPad(LinearLayout numberPad)
    {
        //dva radky po peti, aby byla tlacitka dost velka na prst
        LinearLayout horniRow = NumberRow();
        LinearLayout dolniRow = NumberRow();

        //ctvercova tlacitka, pet na radek, nejvic 64dp
        int sirkaDispleje = getResources().getDisplayMetrics().widthPixels;
        int velikost = Math.min((sirkaDispleje - Dp(32)) / 5 - Dp(4), Dp(64));

        for(int cislo = 1; cislo <= VELIKOST; cislo++)
        {
            String text = String.valueOf(cislo);
            Button numberButton = NumberButton(text, velikost);
                numberButton.setOnClickListener(v -> EnterNumber(text));

            if(cislo <= 5) horniRow.addView(numberButton);
            else dolniRow.addView(numberButton);
        }

        //mazani
        Button eraseButton = NumberButton("X", velikost);
            eraseButton.setContentDescription(getString(R.string.game_erase));
            eraseButton.setOnClickListener(v -> EraseCell());
        dolniRow.addView(eraseButton);

        numberPad.addView(horniRow);
        numberPad.addView(dolniRow);
    }

    LinearLayout NumberRow()
    {
        LinearLayout numberRow = new LinearLayout(this);
            numberRow.setOrientation(LinearLayout.HORIZONTAL);
            numberRow.setGravity(Gravity.CENTER_HORIZONTAL);
        return numberRow;
    }

    //cisla jdou zmacknout jen kdyz je vybrana bunka
    void UpdateNumberPad()
    {
        for(int r = 0; r < numberPad.getChildCount(); r++)
        {
            LinearLayout numberRow = (LinearLayout) numberPad.getChildAt(r);
            for(int i = 0; i < numberRow.getChildCount(); i++)
            {
                numberRow.getChildAt(i).setEnabled(vybrana != null);
            }
        }
    }

    Button NumberButton(String text, int velikost)
    {
        Button numberButton = new Button(this);
            numberButton.setText(text);
            numberButton.setPadding(0, 0, 0, 0);
            numberButton.setMinWidth(0);
            numberButton.setMinimumWidth(0);
            numberButton.setMinHeight(0);
            numberButton.setMinimumHeight(0);

        //ctverec
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(velikost, velikost);
            params.setMargins(Dp(2), Dp(2), Dp(2), Dp(2));
        numberButton.setLayoutParams(params);
        return numberButton;
    }

    //zapise cislo do vybrane bunky
    void EnterNumber(String cislo)
    {
        if(vybrana == null) return;

        SetCislo(vybrana, cislo.charAt(0));
        vybrana.setBackgroundColor(Color.WHITE);
        vybrana = null;
        UpdateNumberPad();
        CheckWin();
    }

    //po vyplneni cele desky zkontroluje reseni
    void CheckWin()
    {
        if(deska.indexOf('0') != -1) return; //jeste neni vyplneno

        if(sudoku.spravneVypneno())
        {
            new MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.game_win_title)
                    .setMessage(R.string.game_win_message)
                    .setPositiveButton(R.string.game_win_menu, (dialog, which) -> finish())
                    .show();
        }
        else Toast.makeText(this, R.string.game_wrong, Toast.LENGTH_LONG).show();
    }

    //vymaze vybranou bunku a zrusi vyber
    void EraseCell()
    {
        if(vybrana == null) return;

        SetCislo(vybrana, '0');
        vybrana.setBackgroundColor(Color.WHITE);
        vybrana = null;
        UpdateNumberPad();
    }

    //zapise cislo do desky, do sudoku i do bunky, '0' bunku vyprazdni
    void SetCislo(Bunka cell, char cislo)
    {
        int index = cell.Index();
        deska = deska.substring(0, index) + cislo + deska.substring(index + 1);
        sudoku.userView[cell.radek][cell.sloupec] = cislo - '0';
        cell.setText(CisloText(cislo));
    }

    //'0' se zobrazi jako prazdna bunka
    String CisloText(char cislo)
    {
        if(cislo == '0') return "";
        else return String.valueOf(cislo);
    }

    //prevod dp na pixely
    int Dp(int hodnota)
    {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, hodnota, getResources().getDisplayMetrics()));
    }

    //bunka mrizky, ktera vi, kde v mrizce lezi
    static class Bunka extends AppCompatTextView
    {
        int radek;
        int sloupec;

        Bunka(Context context, int radek, int sloupec)
        {
            super(context);
            this.radek = radek;
            this.sloupec = sloupec;
        }

        //pozice v retezci deska
        int Index()
        {
            return radek * VELIKOST + sloupec;
        }
    }
}
