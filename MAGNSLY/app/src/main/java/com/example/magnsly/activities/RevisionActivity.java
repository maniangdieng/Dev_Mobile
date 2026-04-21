package com.example.magnsly.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.example.magnsly.R;
import com.example.magnsly.database.DatabaseHelper;
import com.example.magnsly.models.Mot;
import com.example.magnsly.utils.FlipAnimator;

import java.util.Collections;
import java.util.List;

/**
 * RevisionActivity — Mode flashcard avec animation flip 3D.
 *
 * Déroulement d'une session :
 * 1. Les mots sont chargés et mélangés aléatoirement
 * 2. Face RECTO : affiche le mot + sa langue
 * 3. Bouton "Voir traduction" → animation flip 3D → face VERSO
 * 4. Face VERSO : traduction + phonétique + exemple
 * 5. "Je sais" → score +1 → mot suivant
 *    "Je ne sais pas" → score -1 → mot suivant
 * 6. Fin de liste → affichage du bilan de session
 */
public class RevisionActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;

    // --- Vues face RECTO (avant de la carte) ---
    private CardView cardRecto;
    private TextView tvMotRecto;
    private TextView tvLangueRecto;
    private Button   btnVoirTraduction;

    // --- Vues face VERSO (arrière de la carte) ---
    private CardView cardVerso;
    private TextView tvMotVerso;
    private TextView tvTraductionVerso;
    private TextView tvPhonetiqueVerso;
    private TextView tvExempleVerso;
    private Button   btnJeSais;
    private Button   btnJeSaisPas;

    // --- Vue commune ---
    private TextView tvProgression;

    // --- Données de session ---
    private List<Mot> listeMots;
    private int indexActuel   = 0;
    private int bonnesReponses = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_revision);

        dbHelper = DatabaseHelper.getInstance(this);

        initViews();
        chargerMots();
        configurerBoutons();
    }

    /** Trouve toutes les références aux vues */
    private void initViews() {
        // Recto
        cardRecto         = findViewById(R.id.cardRecto);
        tvMotRecto        = findViewById(R.id.tvMotRecto);
        tvLangueRecto     = findViewById(R.id.tvLangueRecto);
        btnVoirTraduction = findViewById(R.id.btnVoirTraduction);

        // Verso
        cardVerso          = findViewById(R.id.cardVerso);
        tvMotVerso         = findViewById(R.id.tvMotVerso);
        tvTraductionVerso  = findViewById(R.id.tvTraductionVerso);
        tvPhonetiqueVerso  = findViewById(R.id.tvPhonetiqueVerso);
        tvExempleVerso     = findViewById(R.id.tvExempleVerso);
        btnJeSais          = findViewById(R.id.btnJeSais);
        btnJeSaisPas       = findViewById(R.id.btnJeSaisPas);

        // Commun
        tvProgression = findViewById(R.id.tvProgression);
    }

    /**
     * Charge tous les mots depuis la base, les mélange et affiche le premier.
     * Collections.shuffle() garantit un ordre aléatoire à chaque session.
     */
    private void chargerMots() {
        listeMots = dbHelper.getMotsForRevision(null); // null = toutes les langues

        if (listeMots.isEmpty()) {
            Toast.makeText(this,
                    "Aucun mot à réviser. Ajoutez des mots d'abord !",
                    Toast.LENGTH_LONG).show();
            finish(); // Ferme et retourne à l'écran précédent
            return;
        }

        Collections.shuffle(listeMots); // Mélange aléatoire
        afficherMotActuel();
    }

    /**
     * Attache les listeners sur les 3 boutons de révision.
     */
    private void configurerBoutons() {

        // "Voir la traduction" → déclenche l'animation flip
        btnVoirTraduction.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                FlipAnimator.flipCard(cardRecto, cardVerso);
            }
        });

        // "Je sais" → incrémente le score et passe au suivant
        btnJeSais.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Mot motActuel = listeMots.get(indexActuel);
                // Met à jour le score en base (+1, limité à 5 par DatabaseHelper)
                dbHelper.updateScore(motActuel.getId(), motActuel.getScoreMaitrise() + 1);
                bonnesReponses++;
                motSuivant();
            }
        });

        // "Je ne sais pas" → décrémente le score et passe au suivant
        btnJeSaisPas.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Mot motActuel = listeMots.get(indexActuel);
                // Met à jour le score en base (-1, limité à 0 par DatabaseHelper)
                dbHelper.updateScore(motActuel.getId(), motActuel.getScoreMaitrise() - 1);
                motSuivant();
            }
        });
    }

    /**
     * Affiche les données du mot à l'index actuel sur les deux faces.
     * Réinitialise la carte sur le recto avant chaque nouveau mot.
     */
    private void afficherMotActuel() {
        Mot mot = listeMots.get(indexActuel);

        // --- Recto ---
        tvMotRecto.setText(mot.getMot());
        tvLangueRecto.setText(mot.getLangue());

        // --- Verso ---
        tvMotVerso.setText(mot.getMot());
        tvTraductionVerso.setText(mot.getTraduction());

        // Phonétique : affichée entre crochets si disponible
        if (mot.getPhonetique() != null && !mot.getPhonetique().isEmpty()) {
            tvPhonetiqueVerso.setText("[" + mot.getPhonetique() + "]");
            tvPhonetiqueVerso.setVisibility(View.VISIBLE);
        } else {
            tvPhonetiqueVerso.setVisibility(View.GONE);
        }

        // Exemple : affiché si disponible
        if (mot.getExemple() != null && !mot.getExemple().isEmpty()) {
            tvExempleVerso.setText(mot.getExemple());
            tvExempleVerso.setVisibility(View.VISIBLE);
        } else {
            tvExempleVerso.setVisibility(View.GONE);
        }

        // Indicateur de progression : "3 / 10"
        tvProgression.setText((indexActuel + 1) + " / " + listeMots.size());

        // Remet la carte côté recto (important pour les mots 2, 3, 4...)
        FlipAnimator.resetCard(cardRecto, cardVerso);
    }

    /**
     * Incrémente l'index et affiche le mot suivant.
     * Affiche le bilan si tous les mots ont été parcourus.
     */
    private void motSuivant() {
        indexActuel++;
        if (indexActuel < listeMots.size()) {
            afficherMotActuel();
        } else {
            afficherBilan();
        }
    }

    /**
     * Affiche le score final de la session et ferme l'Activity.
     */
    private void afficherBilan() {
        String message = "Session terminée !\n"
                + bonnesReponses + " / " + listeMots.size() + " mots connus.";
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
        finish();
    }
}