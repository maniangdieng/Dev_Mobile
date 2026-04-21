package com.example.magnsly.database;


// ============================================================
// IMPORTS — toutes les classes Android nécessaires
// ============================================================
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;


import com.example.magnsly.models.Mot;

import java.util.ArrayList;
import java.util.List;

/**
 * DatabaseHelper — Gestionnaire de la base de données SQLite.
 *
 * Cette classe hérite de SQLiteOpenHelper, ce qui signifie qu'Android
 * s'occupe automatiquement de créer et mettre à jour la base de données.
 *
 * Pattern Singleton : une seule instance de cette classe existe dans toute
 * l'application, pour éviter les conflits d'accès à la base de données.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    // ============================================================
    // CONSTANTES — nom de la DB, version, table et colonnes
    // ============================================================

    /** Nom du fichier de base de données stocké sur l'appareil */
    private static final String DATABASE_NAME = "carnet_vocab.db";

    /**
     * Version de la base de données.
     * Si tu modifies la structure (ajouter une colonne, etc.),
     * incrémente ce numéro pour déclencher onUpgrade().
     */
    private static final int DATABASE_VERSION = 1;

    /** Nom de la table principale */
    public static final String TABLE_VOCABULAIRE = "vocabulaire";

    // --- Noms des colonnes ---
    public static final String COL_ID            = "id";
    public static final String COL_MOT           = "mot";
    public static final String COL_TRADUCTION    = "traduction";
    public static final String COL_LANGUE        = "langue";
    public static final String COL_SCORE         = "score_maitrise";
    public static final String COL_DATE_AJOUT    = "date_ajout";
    public static final String COL_EXEMPLE       = "exemple";
    public static final String COL_PHONETIQUE    = "phonetique";

    /**
     * Requête SQL de création de la table.
     * Appelée une seule fois lors du premier lancement de l'app.
     */
    private static final String CREATE_TABLE =
            "CREATE TABLE IF NOT EXISTS " + TABLE_VOCABULAIRE + " ("
                    + COL_ID         + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + COL_MOT        + " TEXT NOT NULL, "
                    + COL_TRADUCTION + " TEXT NOT NULL, "
                    + COL_LANGUE     + " TEXT NOT NULL, "
                    + COL_SCORE      + " INTEGER DEFAULT 0, "
                    + COL_DATE_AJOUT + " TEXT NOT NULL, "
                    + COL_EXEMPLE    + " TEXT, "
                    + COL_PHONETIQUE + " TEXT"
                    + ")";

    // ============================================================
    // SINGLETON — une seule instance dans toute l'application
    // ============================================================

    /** Instance unique (static = partagée entre tous) */
    private static DatabaseHelper instance;

    /**
     * Retourne l'instance unique de DatabaseHelper.
     * Si elle n'existe pas encore, elle est créée ici.
     *
     * @param context  Le contexte Android (Activity, Application...)
     * @return         L'instance unique de DatabaseHelper
     */
    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            // On utilise getApplicationContext() pour éviter les fuites mémoire
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    /**
     * Constructeur privé — empêche de créer une instance directement
     * avec "new DatabaseHelper()". On doit passer par getInstance().
     *
     * @param context  Le contexte Android
     */
    private DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // ============================================================
    // MÉTHODES OBLIGATOIRES de SQLiteOpenHelper
    // ============================================================

    /**
     * Appelée automatiquement par Android lors du PREMIER lancement.
     * Crée la table vocabulaire dans la base de données.
     *
     * @param db  La base de données SQLite fournie par Android
     */
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE);
    }

    /**
     * Appelée automatiquement si DATABASE_VERSION a augmenté.
     * Permet de migrer les données lors d'une mise à jour de l'app.
     * Pour l'instant : on supprime l'ancienne table et on recrée.
     *
     * @param db          La base de données SQLite
     * @param oldVersion  Ancienne version (ex: 1)
     * @param newVersion  Nouvelle version (ex: 2)
     */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_VOCABULAIRE);
        onCreate(db);
    }

    // ============================================================
    // MÉTHODES CRUD
    // C = Create (insérer)
    // R = Read   (lire)
    // U = Update (modifier)
    // D = Delete (supprimer)
    // ============================================================

    /**
     * INSERT — Ajoute un nouveau mot dans la base de données.
     *
     * ContentValues fonctionne comme une Map :
     * on associe chaque nom de colonne à sa valeur.
     *
     * @param mot  L'objet Mot à insérer (sans id, il sera auto-généré)
     * @return     L'id du mot inséré, ou -1 si l'insertion a échoué
     */
    public long insertMot(Mot mot) {
        // getWritableDatabase() ouvre la DB en mode écriture
        SQLiteDatabase db = this.getWritableDatabase();

        // ContentValues = les données à insérer, colonne par colonne
        ContentValues values = new ContentValues();
        values.put(COL_MOT,        mot.getMot());
        values.put(COL_TRADUCTION, mot.getTraduction());
        values.put(COL_LANGUE,     mot.getLangue());
        values.put(COL_SCORE,      mot.getScoreMaitrise());
        values.put(COL_DATE_AJOUT, mot.getDateAjout());
        values.put(COL_EXEMPLE,    mot.getExemple());       // peut être null
        values.put(COL_PHONETIQUE, mot.getPhonetique());   // peut être null

        // insert() retourne le nouvel id, ou -1 si erreur
        long newId = db.insert(TABLE_VOCABULAIRE, null, values);
        db.close();
        return newId;
    }

    /**
     * SELECT ALL — Récupère tous les mots de la base de données.
     * Les mots sont triés par date d'ajout du plus récent au plus ancien.
     *
     * Cursor = pointeur qui parcourt les résultats ligne par ligne.
     * Pense à un tableau : moveToNext() passe à la ligne suivante.
     *
     * @return  Une liste de tous les objets Mot, ou liste vide si aucun
     */
    public List<Mot> getAllMots() {
        List<Mot> listeMots = new ArrayList<Mot>();

        // Requête SQL équivalente à : SELECT * FROM vocabulaire ORDER BY date_ajout DESC
        String query = "SELECT * FROM " + TABLE_VOCABULAIRE
                + " ORDER BY " + COL_DATE_AJOUT + " DESC";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query, null);

        // Parcourt chaque ligne du résultat
        if (cursor.moveToFirst()) {
            do {
                Mot mot = cursorToMot(cursor);
                listeMots.add(mot);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return listeMots;
    }

    /**
     * SELECT BY ID — Récupère un mot précis grâce à son identifiant.
     *
     * @param id  L'identifiant unique du mot recherché
     * @return    L'objet Mot trouvé, ou null si inexistant
     */
    public Mot getMotById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();

        // query() = SELECT * FROM vocabulaire WHERE id = ?
        // Le "?" est remplacé par String.valueOf(id) — évite les injections SQL
        Cursor cursor = db.query(
                TABLE_VOCABULAIRE,
                null,                           // null = toutes les colonnes (SELECT *)
                COL_ID + " = ?",               // clause WHERE
                new String[]{String.valueOf(id)}, // valeur du "?"
                null, null, null
        );

        Mot mot = null;
        if (cursor.moveToFirst()) {
            mot = cursorToMot(cursor);
        }

        cursor.close();
        db.close();
        return mot;
    }

    /**
     * SELECT WITH SEARCH — Recherche des mots dont le mot ou la traduction
     * contient le texte recherché (filtrage temps réel pour SearchView).
     *
     * SQL LIKE '%query%' = contient le texte n'importe où dans la chaîne.
     *
     * @param recherche  Le texte à rechercher (ex: "apple")
     * @return           Liste des mots correspondants
     */
    public List<Mot> searchMots(String recherche) {
        List<Mot> listeMots = new ArrayList<Mot>();

        // Les % signifient "n'importe quoi avant/après le mot cherché"
        String likeQuery = "%" + recherche + "%";

        // SELECT * FROM vocabulaire WHERE mot LIKE ? OR traduction LIKE ?
        String query = "SELECT * FROM " + TABLE_VOCABULAIRE
                + " WHERE " + COL_MOT + " LIKE ?"
                + " OR " + COL_TRADUCTION + " LIKE ?"
                + " ORDER BY " + COL_MOT + " ASC";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query, new String[]{likeQuery, likeQuery});

        if (cursor.moveToFirst()) {
            do {
                listeMots.add(cursorToMot(cursor));
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return listeMots;
    }

    /**
     * SELECT BY LANGUE — Filtre les mots par langue.
     * Utilisé par le Spinner de filtre dans MainActivity.
     *
     * @param langue  La langue à filtrer (ex: "Anglais", "Espagnol")
     * @return        Liste des mots dans cette langue
     */
    public List<Mot> getMotsByLangue(String langue) {
        List<Mot> listeMots = new ArrayList<Mot>();

        SQLiteDatabase db = this.getReadableDatabase();

        // SELECT * FROM vocabulaire WHERE langue = ? ORDER BY mot ASC
        Cursor cursor = db.query(
                TABLE_VOCABULAIRE,
                null,
                COL_LANGUE + " = ?",
                new String[]{langue},
                null, null,
                COL_MOT + " ASC"    // tri alphabétique
        );

        if (cursor.moveToFirst()) {
            do {
                listeMots.add(cursorToMot(cursor));
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return listeMots;
    }

    /**
     * SELECT LANGUES — Récupère la liste de toutes les langues distinctes.
     * Utilisé pour remplir le Spinner de filtre par langue.
     *
     * SQL DISTINCT = élimine les doublons (si 10 mots en Anglais → 1 seul "Anglais")
     *
     * @return  Liste des langues disponibles (ex: ["Anglais", "Espagnol"])
     */
    public List<String> getAllLangues() {
        List<String> langues = new ArrayList<String>();

        // SELECT DISTINCT langue FROM vocabulaire ORDER BY langue ASC
        String query = "SELECT DISTINCT " + COL_LANGUE
                + " FROM " + TABLE_VOCABULAIRE
                + " ORDER BY " + COL_LANGUE + " ASC";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query, null);

        if (cursor.moveToFirst()) {
            do {
                // getColumnIndex() trouve le numéro de la colonne "langue"
                // getString() lit la valeur texte à ce numéro
                langues.add(cursor.getString(cursor.getColumnIndex(COL_LANGUE)));
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return langues;
    }

    /**
     * SELECT FOR REVISION — Récupère les mots pour le mode flashcard.
     * Trie par score croissant : les mots les moins maîtrisés apparaissent en premier.
     *
     * @param langue  La langue choisie pour la révision (null = toutes les langues)
     * @return        Liste des mots triés par score croissant
     */
    public List<Mot> getMotsForRevision(String langue) {
        List<Mot> listeMots = new ArrayList<Mot>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor;

        if (langue != null && !langue.isEmpty()) {
            // Révision pour une langue précise
            String query = "SELECT * FROM " + TABLE_VOCABULAIRE
                    + " WHERE " + COL_LANGUE + " = ?"
                    + " ORDER BY " + COL_SCORE + " ASC";
            cursor = db.rawQuery(query, new String[]{langue});
        } else {
            // Révision toutes langues confondues
            String query = "SELECT * FROM " + TABLE_VOCABULAIRE
                    + " ORDER BY " + COL_SCORE + " ASC";
            cursor = db.rawQuery(query, null);
        }

        if (cursor.moveToFirst()) {
            do {
                listeMots.add(cursorToMot(cursor));
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return listeMots;
    }

    /**
     * UPDATE — Met à jour toutes les informations d'un mot existant.
     * Utilisé quand l'utilisateur modifie une fiche depuis AjoutMotActivity.
     *
     * @param mot  L'objet Mot avec les nouvelles valeurs (l'id doit être défini)
     * @return     Le nombre de lignes modifiées (1 si succès, 0 si mot non trouvé)
     */
    public int updateMot(Mot mot) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COL_MOT,        mot.getMot());
        values.put(COL_TRADUCTION, mot.getTraduction());
        values.put(COL_LANGUE,     mot.getLangue());
        values.put(COL_SCORE,      mot.getScoreMaitrise());
        values.put(COL_DATE_AJOUT, mot.getDateAjout());
        values.put(COL_EXEMPLE,    mot.getExemple());
        values.put(COL_PHONETIQUE, mot.getPhonetique());

        // UPDATE vocabulaire SET ... WHERE id = ?
        int rowsAffected = db.update(
                TABLE_VOCABULAIRE,
                values,
                COL_ID + " = ?",
                new String[]{String.valueOf(mot.getId())}
        );

        db.close();
        return rowsAffected;
    }

    /**
     * UPDATE SCORE — Met à jour uniquement le score de maîtrise d'un mot.
     * Plus efficace que updateMot() car on ne modifie qu'une seule colonne.
     * Appelée depuis RevisionActivity lors des boutons "Je sais" / "Je ne sais pas".
     *
     * Le score est bloqué entre 0 et 5 :
     * - 0 = mot pas du tout maîtrisé
     * - 5 = mot parfaitement maîtrisé
     *
     * @param id         L'identifiant du mot à mettre à jour
     * @param nouveauScore  Le nouveau score (doit être entre 0 et 5)
     * @return           Le nombre de lignes modifiées (1 si succès)
     */
    public int updateScore(int id, int nouveauScore) {
        // Sécurité : on force le score entre 0 et 5
        if (nouveauScore < 0) nouveauScore = 0;
        if (nouveauScore > 5) nouveauScore = 5;

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COL_SCORE, nouveauScore);

        // UPDATE vocabulaire SET score_maitrise = ? WHERE id = ?
        int rowsAffected = db.update(
                TABLE_VOCABULAIRE,
                values,
                COL_ID + " = ?",
                new String[]{String.valueOf(id)}
        );

        db.close();
        return rowsAffected;
    }

    /**
     * DELETE — Supprime un mot de la base de données.
     * Appelée après confirmation dans l'AlertDialog de suppression.
     *
     * @param id  L'identifiant du mot à supprimer
     * @return    Le nombre de lignes supprimées (1 si succès, 0 si non trouvé)
     */
    public int deleteMot(int id) {
        SQLiteDatabase db = this.getWritableDatabase();

        // DELETE FROM vocabulaire WHERE id = ?
        int rowsDeleted = db.delete(
                TABLE_VOCABULAIRE,
                COL_ID + " = ?",
                new String[]{String.valueOf(id)}
        );

        db.close();
        return rowsDeleted;
    }

    // ============================================================
    // MÉTHODES STATISTIQUES (pour StatistiquesActivity)
    // ============================================================

    /**
     * COUNT — Retourne le nombre total de mots dans la base.
     *
     * @return  Nombre total de mots
     */
    public int getTotalMots() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_VOCABULAIRE, null
        );

        int total = 0;
        if (cursor.moveToFirst()) {
            total = cursor.getInt(0); // colonne 0 = COUNT(*)
        }

        cursor.close();
        db.close();
        return total;
    }

    /**
     * COUNT MAITRISÉS — Retourne le nombre de mots avec score >= 4.
     * Un mot est considéré "maîtrisé" quand son score vaut 4 ou 5.
     *
     * @return  Nombre de mots maîtrisés
     */
    public int getMotsMaitrises() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_VOCABULAIRE
                        + " WHERE " + COL_SCORE + " >= 4",
                null
        );

        int total = 0;
        if (cursor.moveToFirst()) {
            total = cursor.getInt(0);
        }

        cursor.close();
        db.close();
        return total;
    }

    /**
     * GROUP BY LANGUE — Retourne les statistiques groupées par langue.
     * Utilisé pour afficher les ProgressBar par langue dans StatistiquesActivity.
     *
     * Retourne un Cursor avec les colonnes : langue, total, maitrisés
     * Le Cursor doit être fermé par l'appelant après utilisation.
     *
     * Exemple de résultat :
     * | langue  | total | maitrise |
     * |---------|-------|----------|
     * | Anglais |  25   |    12    |
     * | Espagnol|  10   |     3    |
     *
     * @return  Cursor contenant les stats par langue
     */
    public Cursor getStatsByLangue() {
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT "
                + COL_LANGUE + ", "
                + "COUNT(*) AS total, "
                + "SUM(CASE WHEN " + COL_SCORE + " >= 4 THEN 1 ELSE 0 END) AS maitrise"
                + " FROM " + TABLE_VOCABULAIRE
                + " GROUP BY " + COL_LANGUE
                + " ORDER BY " + COL_LANGUE + " ASC";

        // ATTENTION : on ne ferme PAS db ici, car le Cursor en a besoin.
        // L'appelant doit appeler cursor.close() quand il a fini.
        return db.rawQuery(query, null);
    }

    // ============================================================
    // MÉTHODE UTILITAIRE PRIVÉE
    // ============================================================

    /**
     * Convertit une ligne de Cursor en objet Mot.
     * Méthode privée appelée par toutes les méthodes SELECT.
     * Centralise la lecture du Cursor pour éviter la répétition de code.
     *
     * getColumnIndex("nom_colonne") → retourne le numéro de colonne
     * getInt(numéro)               → lit un entier à ce numéro
     * getString(numéro)            → lit un texte à ce numéro
     *
     * @param cursor  Le Cursor positionné sur une ligne de résultat
     * @return        Un objet Mot rempli avec les données de cette ligne
     */
    private Mot cursorToMot(Cursor cursor) {
        Mot mot = new Mot();

        mot.setId(cursor.getInt(cursor.getColumnIndex(COL_ID)));
        mot.setMot(cursor.getString(cursor.getColumnIndex(COL_MOT)));
        mot.setTraduction(cursor.getString(cursor.getColumnIndex(COL_TRADUCTION)));
        mot.setLangue(cursor.getString(cursor.getColumnIndex(COL_LANGUE)));
        mot.setScoreMaitrise(cursor.getInt(cursor.getColumnIndex(COL_SCORE)));
        mot.setDateAjout(cursor.getString(cursor.getColumnIndex(COL_DATE_AJOUT)));
        mot.setExemple(cursor.getString(cursor.getColumnIndex(COL_EXEMPLE)));
        mot.setPhonetique(cursor.getString(cursor.getColumnIndex(COL_PHONETIQUE)));

        return mot;
    }
}