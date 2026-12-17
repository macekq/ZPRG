package cz.spseiostrava.kac.sudoku_skola;

import android.graphics.Color;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.GridLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.appbar.MaterialToolbar;

/** Herní obrazovka – mřížka sudoku, dostane zvolenou obtížnost. */
public class GameActivity extends AppCompatActivity {

    public static final String EXTRA_DIFFICULTY = "difficulty";

    static final int VELIKOST = 9;
    static final int BARVA_VYBRANE = Color.rgb(220, 220, 220); //svetle seda

    TextView vybrana; //prave vybrana bunka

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

        //toolbar
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
            toolbar.setTitle(getString(R.string.game_title, getString(difficulty.labelRes)));
            toolbar.setNavigationOnClickListener(v -> finish());

        //mrizka
        GridLayout grid = findViewById(R.id.grid);
        CreateGrid(grid);
    }

    void CreateGrid(GridLayout grid)
    {
        int tenka = Dp(1); //cara mezi bunkami
        int tlusta = Dp(3); //cara mezi bloky 3x3

        //vnejsi okraj stejne tlusty jako mezi bloky
        grid.setPadding(tlusta, tlusta, tlusta, tlusta);

        int sirkaDispleje = getResources().getDisplayMetrics().widthPixels;
        int volno = sirkaDispleje - Dp(32) - 2 * grid.getPaddingLeft() - 6 * tenka - 2 * tlusta;
        int velikostBunky = volno / VELIKOST;

        for(int radek = 0; radek < VELIKOST; radek++)
        {
            for(int sloupec = 0; sloupec < VELIKOST; sloupec++)
            {
                TextView cell = Cell(radek, sloupec, velikostBunky, tenka, tlusta);
                    cell.setOnClickListener(v -> SelectCell(cell));
                grid.addView(cell);
            }
        }
    }

    TextView Cell(int radek, int sloupec, int velikost, int tenka, int tlusta)
    {
        TextView cell = new TextView(this);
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

    void SelectCell(TextView cell)
    {
        if(vybrana != null) vybrana.setBackgroundColor(Color.WHITE);

        vybrana = cell;
        vybrana.setBackgroundColor(BARVA_VYBRANE);
    }

    //prevod dp na pixely
    int Dp(int hodnota)
    {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, hodnota, getResources().getDisplayMetrics()));
    }
}
