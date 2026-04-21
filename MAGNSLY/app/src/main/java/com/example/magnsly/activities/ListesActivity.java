package com.example.magnsly.activities;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.magnsly.R;
import com.example.magnsly.adapters.MotAdapter;
import com.example.magnsly.database.DatabaseHelper;
import com.example.magnsly.models.Mot;
import com.example.magnsly.utils.PrefsManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

/**
 * ListesActivity — Écran de la liste des mots (onglet Listes).
 * Fonctionnalités :
 * - RecyclerView avec CardView pour chaque mot
 * - SearchView : filtrage temps réel via SQL LIKE
 * - Spinner : filtre par langue
 * - FAB : ouvre le formulaire d'ajout
 * - Clic simple : ouvre l'édition
 * - Clic long : suppression avec confirmation
 */
public class ListesActivity extends AppCompatActivity
        implements MotAdapter.OnMotClickListener {

    private DatabaseHelper dbHelper;
    private PrefsManager   prefsManager;
    private MotAdapter     adapter;

    private RecyclerView           recyclerView;
    private SearchView             searchView;
    private Spinner                spinnerLangue;
    private TextView               tvListeVide;
    private FloatingActionButton   fabAjouter;
    private BottomNavigationView   bottomNav;

    /** Liste complète en mémoire (utilisée pour restaurer après recherche) */
    private List<Mot> tousLesMots = new ArrayList<Mot>();

    /** Langue actuellement sélectionnée dans le Spinner */
    private String langueFiltree = "Toutes";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_listes);

        dbHelper     = DatabaseHelper.getInstance(this);
        prefsManager = PrefsManager.getInstance(this);

        initViews();
        setupRecyclerView();
        setupSearchView();
        setupBottomNavigation();

        // FAB → ouvre le formulaire d'ajout
        fabAjouter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(ListesActivity.this, AjoutMotActivity.class));
            }
        });
    }

    /**
     * onResume : rechargement des données après retour depuis AjoutMotActivity.
     * Assure que la liste est toujours à jour.
     */
    @Override
    protected void onResume() {
        super.onResume();
        langueFiltree = prefsManager.getLangueFiltre();
        chargerMots();
        chargerSpinnerLangues();
    }

    /** Trouve toutes les vues du layout */
    private void initViews() {
        recyclerView  = findViewById(R.id.recyclerViewMots);
        searchView    = findViewById(R.id.searchViewMots);
        spinnerLangue = findViewById(R.id.spinnerLangue);
        tvListeVide   = findViewById(R.id.tvListeVide);
        fabAjouter    = findViewById(R.id.fabAjouter);
        bottomNav     = findViewById(R.id.bottomNavigation);
    }

    /**
     * Configure le RecyclerView avec un LinearLayoutManager (liste verticale)
     * et initialise l'Adapter avec une liste vide.
     */
    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MotAdapter(this, tousLesMots, this);
        recyclerView.setAdapter(adapter);
    }

    /**
     * Charge les mots depuis la base selon le filtre de langue actuel.
     * Affiche ou cache le message "liste vide" selon le résultat.
     */
    private void chargerMots() {
        if (langueFiltree.equals("Toutes")) {
            tousLesMots = dbHelper.getAllMots();
        } else {
            tousLesMots = dbHelper.getMotsByLangue(langueFiltree);
        }

        adapter.updateListe(tousLesMots);

        // Gestion de l'état "liste vide"
        if (tousLesMots.isEmpty()) {
            tvListeVide.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            tvListeVide.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }

    /**
     * Remplit le Spinner avec toutes les langues disponibles + "Toutes".
     * Restaure la dernière langue sélectionnée via PrefsManager.
     */
    private void chargerSpinnerLangues() {
        List<String> langues = dbHelper.getAllLangues();
        langues.add(0, "Toutes"); // Option par défaut en première position

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<String>(
                this,
                android.R.layout.simple_spinner_item,
                langues
        );
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerLangue.setAdapter(spinnerAdapter);

        // Sélectionne la dernière langue mémorisée
        int position = langues.indexOf(langueFiltree);
        if (position >= 0) spinnerLangue.setSelection(position);

        spinnerLangue.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                langueFiltree = langues.get(pos);
                prefsManager.setLangueFiltre(langueFiltree); // Sauvegarde le choix
                chargerMots();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    /**
     * Configure le SearchView pour le filtrage en temps réel.
     * onQueryTextChange est déclenchée à chaque caractère tapé.
     */
    private void setupSearchView() {
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false; // false = comportement par défaut (ferme le clavier)
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                if (newText.trim().isEmpty()) {
                    // Recherche vide → affiche tous les mots du filtre langue actuel
                    adapter.updateListe(tousLesMots);
                } else {
                    // Lance la recherche SQL LIKE dans la base
                    List<Mot> resultats = dbHelper.searchMots(newText.trim());
                    adapter.updateListe(resultats);
                }
                return true;
            }
        });
    }

    /**
     * Clic simple sur une fiche → ouvre AjoutMotActivity en mode édition.
     * L'objet Mot est passé en Serializable via Intent.
     */
    @Override
    public void onMotClick(Mot mot) {
        Intent intent = new Intent(this, AjoutMotActivity.class);
        intent.putExtra("mot", mot); // Serializable
        startActivity(intent);
    }

    /**
     * Clic long sur une fiche → affiche une boîte de dialogue de confirmation
     * avant de supprimer définitivement le mot.
     */
    @Override
    public void onMotLongClick(final Mot mot) {
        new AlertDialog.Builder(this)
                .setTitle("Supprimer ce mot ?")
                .setMessage("\"" + mot.getMot() + "\" sera supprimé définitivement.")
                .setPositiveButton("Supprimer", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dbHelper.deleteMot(mot.getId());
                        chargerMots(); // Recharge la liste après suppression
                        Toast.makeText(ListesActivity.this,
                                "Mot supprimé", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    /** Configure la navigation BottomNavigationView */
    private void setupBottomNavigation() {
        bottomNav.setSelectedItemId(R.id.nav_listes);

        bottomNav.setOnNavigationItemSelectedListener(
                new BottomNavigationView.OnNavigationItemSelectedListener() {
                    @Override
                    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                        int id = item.getItemId();
                        if (id == R.id.nav_accueil) {
                            startActivity(new Intent(ListesActivity.this, MainActivity.class));
                            overridePendingTransition(0, 0);
                            return true;
                        } else if (id == R.id.nav_listes) {
                            return true;
                        } else if (id == R.id.nav_profil) {
                            startActivity(new Intent(ListesActivity.this, StatistiquesActivity.class));
                            overridePendingTransition(0, 0);
                            return true;
                        }
                        return false;
                    }
                });
    }
}