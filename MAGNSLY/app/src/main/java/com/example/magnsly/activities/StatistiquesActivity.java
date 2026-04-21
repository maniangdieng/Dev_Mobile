package com.example.magnsly.activities;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.magnsly.R;
import com.example.magnsly.database.DatabaseHelper;
import com.google.android.material.bottomnavigation.BottomNavigationView;

/**
 * StatistiquesActivity — Dashboard de progression (onglet Profil).
 * Affiche :
 * - Compteurs globaux : total mots, maîtrisés, en cours
 * - ProgressBar globale de maîtrise
 * - Bloc par langue avec ProgressBar individuelle (via GROUP BY SQL)
 */
public class StatistiquesActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;

    private TextView             tvMotsTotaux;
    private TextView             tvMotsMaitrises;
    private TextView             tvMotsEnCours;
    private ProgressBar          progressGlobal;
    private LinearLayout         layoutStatsParLangue;
    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistiques);

        dbHelper = DatabaseHelper.getInstance(this);
        initViews();
        setupBottomNavigation();
    }

    /** Rechargement à chaque retour sur cet écran */
    @Override
    protected void onResume() {
        super.onResume();
        chargerStatistiques();
    }

    /** Trouve toutes les références aux vues */
    private void initViews() {
        tvMotsTotaux         = findViewById(R.id.tvMotsTotaux);
        tvMotsMaitrises      = findViewById(R.id.tvMotsMaitrises);
        tvMotsEnCours        = findViewById(R.id.tvMotsEnCours);
        progressGlobal       = findViewById(R.id.progressGlobal);
        layoutStatsParLangue = findViewById(R.id.layoutStatsParLangue);
        bottomNav            = findViewById(R.id.bottomNavigation);
    }

    /**
     * Charge et affiche les statistiques globales + par langue.
     */
    private void chargerStatistiques() {
        int total    = dbHelper.getTotalMots();
        int maitrise = dbHelper.getMotsMaitrises();
        int enCours  = total - maitrise;

        tvMotsTotaux.setText(String.valueOf(total));
        tvMotsMaitrises.setText(String.valueOf(maitrise));
        tvMotsEnCours.setText(String.valueOf(enCours));

        // ProgressBar globale (évite division par zéro si total = 0)
        int pourcent = (total > 0) ? (maitrise * 100 / total) : 0;
        progressGlobal.setProgress(pourcent);

        // Blocs de stats par langue
        chargerStatsParLangue();
    }

    /**
     * Construit dynamiquement un bloc de statistiques pour chaque langue.
     * Utilise le Cursor retourné par getStatsByLangue() (requête GROUP BY).
     * Important : le Cursor DOIT être fermé après utilisation.
     */
    private void chargerStatsParLangue() {
        // Vide le conteneur avant de le reconstruire
        layoutStatsParLangue.removeAllViews();

        Cursor cursor = dbHelper.getStatsByLangue();

        if (cursor != null && cursor.moveToFirst()) {
            do {
                String langue  = cursor.getString(cursor.getColumnIndex("langue"));
                int    total   = cursor.getInt(cursor.getColumnIndex("total"));
                int    maitrise = cursor.getInt(cursor.getColumnIndex("maitrise"));
                int    pourcent = (total > 0) ? (maitrise * 100 / total) : 0;

                // Gonfle le layout item_stat_langue.xml pour cette langue
                View bloc = getLayoutInflater().inflate(
                        R.layout.item_stat_langue, layoutStatsParLangue, false);

                TextView    tvNom      = bloc.findViewById(R.id.tvNomLangue);
                TextView    tvStat     = bloc.findViewById(R.id.tvStatLangue);
                ProgressBar progressLg = bloc.findViewById(R.id.progressLangue);

                tvNom.setText(langue);
                tvStat.setText(maitrise + " / " + total + " maîtrisés");
                progressLg.setProgress(pourcent);

                layoutStatsParLangue.addView(bloc);

            } while (cursor.moveToNext());
        }

        // TOUJOURS fermer le Cursor pour libérer la mémoire
        if (cursor != null) cursor.close();
    }

    /** Configure la navigation BottomNavigationView */
    private void setupBottomNavigation() {
        bottomNav.setSelectedItemId(R.id.nav_profil);

        bottomNav.setOnNavigationItemSelectedListener(
                new BottomNavigationView.OnNavigationItemSelectedListener() {
                    @Override
                    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                        int id = item.getItemId();
                        if (id == R.id.nav_accueil) {
                            startActivity(new Intent(StatistiquesActivity.this, MainActivity.class));
                            overridePendingTransition(0, 0);
                            return true;
                        } else if (id == R.id.nav_listes) {
                            startActivity(new Intent(StatistiquesActivity.this, ListesActivity.class));
                            overridePendingTransition(0, 0);
                            return true;
                        } else if (id == R.id.nav_profil) {
                            return true;
                        }
                        return false;
                    }
                });
    }
}