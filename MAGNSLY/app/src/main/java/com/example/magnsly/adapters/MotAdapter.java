package com.example.magnsly.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.magnsly.R;
import com.example.magnsly.models.Mot;

import java.util.List;

/**
 * MotAdapter — Adaptateur RecyclerView pour la liste des mots.
 *
 * Pattern Adapter/ViewHolder :
 * - L'Adapter reçoit la List<Mot> et gonfle item_mot.xml pour chaque élément
 * - Le ViewHolder stocke les références aux vues pour éviter findViewById()
 *   à chaque défilement (optimisation mémoire et performance)
 *
 * L'interface OnMotClickListener permet à l'Activity de réagir
 * aux clics sans couplage direct avec l'Adapter.
 */
public class MotAdapter extends RecyclerView.Adapter<MotAdapter.MotViewHolder> {

    /** La liste des mots à afficher */
    private List<Mot> listeMots;

    /** Contexte Android nécessaire pour gonfler les layouts */
    private final Context context;

    /** Callback pour les événements de clic */
    private final OnMotClickListener listener;

    /**
     * Interface de callback pour les clics sur les fiches.
     * L'Activity qui utilise cet Adapter doit l'implémenter.
     */
    public interface OnMotClickListener {
        /**
         * Appelée lors d'un clic simple → ouvre le formulaire d'édition.
         * @param mot Le mot cliqué
         */
        void onMotClick(Mot mot);

        /**
         * Appelée lors d'un clic long → affiche le menu de suppression.
         * @param mot Le mot sur lequel l'appui long a eu lieu
         */
        void onMotLongClick(Mot mot);
    }

    /**
     * Constructeur de l'Adapter.
     * @param context    Le contexte Android
     * @param listeMots  La liste initiale des mots à afficher
     * @param listener   Le callback pour les clics (implémenté par l'Activity)
     */
    public MotAdapter(Context context, List<Mot> listeMots, OnMotClickListener listener) {
        this.context   = context;
        this.listeMots = listeMots;
        this.listener  = listener;
    }

    /**
     * Crée un nouveau ViewHolder en gonflant le layout item_mot.xml.
     * Appelée seulement quand RecyclerView a besoin d'une nouvelle vue
     * (pas pour les vues déjà créées et réutilisées).
     */
    @NonNull
    @Override
    public MotViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_mot, parent, false);
        return new MotViewHolder(view);
    }

    /**
     * Remplit un ViewHolder existant avec les données d'un mot.
     * Appelée pour chaque élément visible à l'écran et à chaque défilement.
     *
     * @param holder   Le ViewHolder à remplir (déjà créé par onCreateViewHolder)
     * @param position L'index du mot dans la liste
     */
    @Override
    public void onBindViewHolder(@NonNull final MotViewHolder holder, int position) {
        final Mot mot = listeMots.get(position);

        // Remplissage des TextViews avec les données du mot
        holder.tvMot.setText(mot.getMot());
        holder.tvTraduction.setText(mot.getTraduction());
        holder.tvLangue.setText(mot.getLangue());
        holder.tvScore.setText(getScoreEtoiles(mot.getScoreMaitrise()));
        holder.tvScore.setTextColor(getScoreCouleur(mot.getScoreMaitrise()));

        // Clic simple → édition
        holder.cardView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                listener.onMotClick(mot);
            }
        });

        // Clic long → suppression
        holder.cardView.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                listener.onMotLongClick(mot);
                return true; // true = l'événement est consommé (évite le clic simple)
            }
        });
    }

    /**
     * Retourne le nombre total d'éléments dans la liste.
     * RecyclerView appelle cette méthode pour savoir combien d'items afficher.
     */
    @Override
    public int getItemCount() {
        return listeMots.size();
    }

    /**
     * Met à jour la liste et demande au RecyclerView de se redessiner.
     * Appelée après une recherche, un filtre ou une suppression.
     *
     * @param nouvelleListe La nouvelle liste à afficher
     */
    public void updateListe(List<Mot> nouvelleListe) {
        this.listeMots = nouvelleListe;
        notifyDataSetChanged();
    }

    /**
     * Convertit un score numérique en représentation étoiles Unicode.
     * Exemple : score 3 → "★★★☆☆"
     *
     * @param score Le score de 0 à 5
     * @return Une chaîne de 5 caractères étoiles
     */
    private String getScoreEtoiles(int score) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 5; i++) {
            sb.append(i < score ? "★" : "☆");
        }
        return sb.toString();
    }

    /**
     * Retourne la couleur associée au niveau de maîtrise.
     * 0-1 = rouge (à revoir), 2-3 = orange (en cours), 4-5 = vert (maîtrisé)
     *
     * @param score Le score de 0 à 5
     * @return La couleur en entier ARGB
     */
    private int getScoreCouleur(int score) {
        if (score >= 4) return 0xFFB9F24A;      // Vert MAGNSLY = maîtrisé
        else if (score >= 2) return 0xFFF0C040; // Orange = en cours
        else return 0xFFFF6B6B;                  // Rouge = à revoir
    }

    // ============================================================
    // VIEWHOLDER
    // ============================================================

    /**
     * ViewHolder — Conteneur de références vers les vues d'un item.
     * Le mot "Holder" signifie qu'il "tient" (retient) les références
     * pour éviter de les rechercher à chaque défilement.
     */
    public static class MotViewHolder extends RecyclerView.ViewHolder {

        /** La carte englobante cliquable */
        CardView cardView;
        /** Le mot en langue source */
        TextView tvMot;
        /** La traduction */
        TextView tvTraduction;
        /** La langue */
        TextView tvLangue;
        /** Le score affiché en étoiles colorées */
        TextView tvScore;

        /**
         * Constructeur : trouve et retient toutes les vues de item_mot.xml.
         * @param itemView La vue racine de l'item (item_mot.xml gonflé)
         */
        public MotViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView     = itemView.findViewById(R.id.cardMot);
            tvMot        = itemView.findViewById(R.id.tvMot);
            tvTraduction = itemView.findViewById(R.id.tvTraduction);
            tvLangue     = itemView.findViewById(R.id.tvLangue);
            tvScore      = itemView.findViewById(R.id.tvScore);
        }
    }
}