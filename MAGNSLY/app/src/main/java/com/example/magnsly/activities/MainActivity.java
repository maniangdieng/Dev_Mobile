package com.example.magnsly.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.magnsly.R;
import com.example.magnsly.database.DatabaseHelper;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

/**
 * MainActivity — Tableau de bord principal (onglet Accueil).
 * Affiche le récapitulatif de progression de l'utilisateur :
 * mots maîtrisés, barre de progression, dernière langue utilisée.
 * Contient le BottomNavigationView de navigation entre les onglets.
 */
public class MainActivity extends AppCompatActivity {

    /** Gestionnaire de base de données SQLite */
    private DatabaseHelper dbHelper;

    // --- Références aux vues ---
    private TextView tvMotsMaitrises;
    private TextView tvTotalMots;
    private TextView tvDerniereLangue;
    private ProgressBar progressMaitrise;
    private BottomNavigationView bottomNav;
    private FloatingActionButton fabAjouter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // getInstance() retourne toujours la même instance (Singleton)
        dbHelper = DatabaseHelper.getInstance(this);

        initViews();
        setupBottomNavigation();

        // Le FAB (+) ouvre le formulaire d'ajout de mot
        fabAjouter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, AjoutMotActivity.class));
            }
        });

        // Bouton "Commencer la révision"
        findViewById(R.id.btnCommencerRevision).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, RevisionActivity.class));
            }
        });
    }

    /**
     * onResume — Appelée chaque fois que l'Activity redevient visible.
     * Recharge les stats pour refléter les dernières modifications
     * (ex: un mot vient d'être ajouté ou un score vient d'être mis à jour).
     */
    @Override
    protected void onResume() {
        super.onResume();
        chargerStatistiques();
    }

    /**
     * Trouve et stocke toutes les références aux vues du layout activity_main.xml.
     */
    private void initViews() {
        tvMotsMaitrises  = findViewById(R.id.tvMotsMaitrises);
        tvTotalMots      = findViewById(R.id.tvTotalMots);
        tvDerniereLangue = findViewById(R.id.tvDerniereLangue);
        progressMaitrise = findViewById(R.id.progressMaitrise);
        bottomNav        = findViewById(R.id.bottomNavigation);
        fabAjouter       = findViewById(R.id.fabAjouter);
    }

    /**
     * Charge les statistiques depuis SQLite et les affiche à l'écran.
     * Calcule le pourcentage de maîtrise pour la ProgressBar.
     */
    private void chargerStatistiques() {
        int total    = dbHelper.getTotalMots();
        int maitrise = dbHelper.getMotsMaitrises();

        // Affichage du compteur "maîtrisés / total"
        tvMotsMaitrises.setText("Mots maîtrisés : " + maitrise + "/" + total);
        tvTotalMots.setText(total + " mots au total");

        // Calcul du pourcentage (le if évite la division par zéro si total = 0)
        int pourcentage = (total > 0) ? (maitrise * 100 / total) : 0;
        progressMaitrise.setProgress(pourcentage);

        // Affiche la première langue disponible comme "dernière liste"
        List<String> langues = dbHelper.getAllLangues();
        if (!langues.isEmpty()) {
            tvDerniereLangue.setText("Dernière liste : " + langues.get(0));
        } else {
            tvDerniereLangue.setText("Aucune liste pour l'instant");
        }
    }

    /**
     * Configure la navigation entre les 3 onglets du BottomNavigationView.
     * L'onglet Accueil est marqué comme sélectionné au démarrage.
     */
    private void setupBottomNavigation() {
        bottomNav.setSelectedItemId(R.id.nav_accueil);

        bottomNav.setOnNavigationItemSelectedListener(
                new BottomNavigationView.OnNavigationItemSelectedListener() {
                    @Override
                    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                        int id = item.getItemId();

                        if (id == R.id.nav_accueil) {
                            // Déjà sur Accueil, ne rien faire
                            return true;

                        } else if (id == R.id.nav_listes) {
                            startActivity(new Intent(MainActivity.this, ListesActivity.class));
                            overridePendingTransition(0, 0); // Supprime l'animation de transition
                            return true;

                        } else if (id == R.id.nav_profil) {
                            startActivity(new Intent(MainActivity.this, StatistiquesActivity.class));
                            overridePendingTransition(0, 0);
                            return true;
                        }
                        return false;
                    }
                });
    }
}