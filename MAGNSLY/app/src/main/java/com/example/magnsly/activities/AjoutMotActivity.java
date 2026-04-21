package com.example.magnsly.activities;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.magnsly.R;
import com.example.magnsly.database.DatabaseHelper;
import com.example.magnsly.models.Mot;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * AjoutMotActivity — Formulaire pour ajouter ou modifier une fiche.
 *
 * Mode AJOUT   : lancé sans extra dans l'Intent → formulaire vide.
 * Mode EDITION : lancé avec Intent.putExtra("mot", objetMot) → formulaire pré-rempli.
 *
 * Champs obligatoires : mot, traduction.
 * Champs optionnels   : phonétique, exemple.
 * Validation affichée sous les champs grâce à TextInputLayout.setError().
 */
public class AjoutMotActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;

    // --- Vues du formulaire ---
    private TextInputLayout      tilMot;
    private TextInputLayout      tilTraduction;
    private TextInputLayout      tilPhonetique;
    private TextInputLayout      tilExemple;
    private TextInputEditText    etMot;
    private TextInputEditText    etTraduction;
    private TextInputEditText    etPhonetique;
    private TextInputEditText    etExemple;
    private AutoCompleteTextView etLangue;
    private Button               btnSauvegarder;
    private Button               btnAnnuler;

    /**
     * En mode édition : contient le mot original à modifier.
     * En mode ajout   : reste null.
     */
    private Mot motAEditer = null;

    /** Liste des langues proposées dans le menu déroulant */
    private static final String[] LANGUES = {
            "Anglais", "Espagnol", "Arabe", "Français",
            "Allemand", "Italien", "Portugais", "Chinois", "Japonais"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ajout_mot);

        dbHelper = DatabaseHelper.getInstance(this);

        initViews();
        setupAutoCompleteLangue();

        // Détection du mode : édition si un objet Mot a été passé via Intent
        if (getIntent().hasExtra("mot")) {
            motAEditer = (Mot) getIntent().getSerializableExtra("mot");
            preremplirFormulaire(motAEditer);
            setTitle("Modifier le mot");
        } else {
            setTitle("Ajouter un mot");
        }

        // Bouton Sauvegarder : valide puis enregistre
        btnSauvegarder.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (validerFormulaire()) {
                    sauvegarder();
                }
            }
        });

        // Bouton Annuler : ferme l'Activity sans rien modifier
        btnAnnuler.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    /** Trouve toutes les références aux vues du layout */
    private void initViews() {
        tilMot         = findViewById(R.id.tilMot);
        tilTraduction  = findViewById(R.id.tilTraduction);
        tilPhonetique  = findViewById(R.id.tilPhonetique);
        tilExemple     = findViewById(R.id.tilExemple);
        etMot          = findViewById(R.id.etMot);
        etTraduction   = findViewById(R.id.etTraduction);
        etPhonetique   = findViewById(R.id.etPhonetique);
        etExemple      = findViewById(R.id.etExemple);
        etLangue       = findViewById(R.id.etLangue);
        btnSauvegarder = findViewById(R.id.btnSauvegarder);
        btnAnnuler     = findViewById(R.id.btnAnnuler);
    }

    /**
     * Configure le champ langue avec une liste de suggestions.
     * L'utilisateur peut choisir dans la liste ou saisir librement.
     */
    private void setupAutoCompleteLangue() {
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                LANGUES
        );
        etLangue.setAdapter(adapter);
        // "Anglais" sélectionné par défaut
        etLangue.setText(LANGUES[0], false);
    }

    /**
     * Pré-remplit tous les champs avec les données du mot à modifier.
     * @param mot L'objet Mot dont les données doivent être affichées
     */
    private void preremplirFormulaire(Mot mot) {
        etMot.setText(mot.getMot());
        etTraduction.setText(mot.getTraduction());
        etLangue.setText(mot.getLangue(), false);
        if (mot.getPhonetique() != null) etPhonetique.setText(mot.getPhonetique());
        if (mot.getExemple()    != null) etExemple.setText(mot.getExemple());
    }

    /**
     * Valide les champs obligatoires du formulaire.
     * Affiche un message d'erreur rouge sous chaque champ invalide.
     * @return true si tout est valide, false si au moins un champ est vide
     */
    private boolean validerFormulaire() {
        boolean valide = true;

        // Validation du mot (obligatoire)
        String mot = etMot.getText() != null ? etMot.getText().toString().trim() : "";
        if (TextUtils.isEmpty(mot)) {
            tilMot.setError("Le mot est obligatoire");
            valide = false;
        } else {
            tilMot.setError(null); // Efface l'erreur précédente
        }

        // Validation de la traduction (obligatoire)
        String traduction = etTraduction.getText() != null
                ? etTraduction.getText().toString().trim() : "";
        if (TextUtils.isEmpty(traduction)) {
            tilTraduction.setError("La traduction est obligatoire");
            valide = false;
        } else {
            tilTraduction.setError(null);
        }

        // Validation de la langue (obligatoire)
        String langue = etLangue.getText().toString().trim();
        if (TextUtils.isEmpty(langue)) {
            etLangue.setError("Choisissez une langue");
            valide = false;
        } else {
            etLangue.setError(null);
        }

        return valide;
    }

    /**
     * Construit l'objet Mot depuis les champs et le sauvegarde en base.
     * Choisit INSERT (ajout) ou UPDATE (édition) selon le mode.
     */
    private void sauvegarder() {
        // Lecture des valeurs du formulaire
        String mot        = etMot.getText().toString().trim();
        String traduction = etTraduction.getText().toString().trim();
        String langue     = etLangue.getText().toString().trim();

        // Champs optionnels → null si vides
        String phonetique = etPhonetique.getText() != null
                ? etPhonetique.getText().toString().trim() : null;
        String exemple = etExemple.getText() != null
                ? etExemple.getText().toString().trim() : null;
        if (TextUtils.isEmpty(phonetique)) phonetique = null;
        if (TextUtils.isEmpty(exemple))   exemple    = null;

        // Date du jour au format YYYY-MM-DD
        String dateAjout = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                .format(new Date());

        if (motAEditer == null) {
            // --- MODE AJOUT : INSERT dans la base ---
            Mot nouveauMot = new Mot(mot, traduction, langue, 0,
                    dateAjout, exemple, phonetique);
            long id = dbHelper.insertMot(nouveauMot);

            if (id != -1) {
                Toast.makeText(this, "Mot ajouté !", Toast.LENGTH_SHORT).show();
                finish(); // Retourne à l'écran précédent
            } else {
                Toast.makeText(this, "Erreur lors de l'ajout", Toast.LENGTH_SHORT).show();
            }

        } else {
            // --- MODE ÉDITION : UPDATE dans la base ---
            // On met à jour les champs modifiables (on garde le score original)
            motAEditer.setMot(mot);
            motAEditer.setTraduction(traduction);
            motAEditer.setLangue(langue);
            motAEditer.setPhonetique(phonetique);
            motAEditer.setExemple(exemple);

            int rows = dbHelper.updateMot(motAEditer);

            if (rows > 0) {
                Toast.makeText(this, "Mot modifié !", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Erreur lors de la modification",
                        Toast.LENGTH_SHORT).show();
            }
        }
    }
}