package com.example.magnsly.models;

import java.io.Serializable;

/**
 * Mot — Modèle de données représentant une fiche de vocabulaire.
 *
 * Implements Serializable pour pouvoir passer un objet Mot
 * entre deux Activity via Intent.putExtra("mot", monObjetMot).
 *
 * C'est un POJO (Plain Old Java Object) : uniquement des champs
 * privés avec leurs getters et setters. Pas de logique métier ici.
 */
public class Mot implements Serializable {

    /** Identifiant unique auto-généré par SQLite */
    private int id;

    /** Le mot dans la langue source (ex: "apple") */
    private String mot;

    /** La traduction du mot (ex: "pomme") */
    private String traduction;

    /** La langue du mot (ex: "Anglais", "Espagnol") */
    private String langue;

    /** Score de maîtrise de 0 à 5 (0 = pas maîtrisé, 5 = parfait) */
    private int scoreMaitrise;

    /** Date d'ajout au format ISO 8601 : YYYY-MM-DD */
    private String dateAjout;

    /** Phrase d'exemple utilisant le mot — optionnel, peut être null */
    private String exemple;

    /** Prononciation phonétique — optionnel, peut être null */
    private String phonetique;

    // ============================================================
    // CONSTRUCTEURS
    // ============================================================

    /**
     * Constructeur vide — nécessaire pour créer un objet Mot
     * sans paramètres. Utilisé par DatabaseHelper dans cursorToMot().
     */
    public Mot() {
    }

    /**
     * Constructeur complet — pour créer un mot avec tous ses champs.
     * L'id n'est PAS inclus car il est auto-généré par SQLite.
     *
     * @param mot           Le mot en langue source
     * @param traduction    La traduction
     * @param langue        La langue (ex: "Anglais")
     * @param scoreMaitrise Score de 0 à 5
     * @param dateAjout     Date au format YYYY-MM-DD
     * @param exemple       Phrase d'exemple (peut être null)
     * @param phonetique    Phonétique (peut être null)
     */
    public Mot(String mot, String traduction, String langue,
               int scoreMaitrise, String dateAjout,
               String exemple, String phonetique) {
        this.mot = mot;
        this.traduction = traduction;
        this.langue = langue;
        this.scoreMaitrise = scoreMaitrise;
        this.dateAjout = dateAjout;
        this.exemple = exemple;
        this.phonetique = phonetique;
    }

    // ============================================================
    // GETTERS ET SETTERS
    // ============================================================

    /**
     * Retourne l'identifiant unique du mot.
     * @return L'id généré par SQLite
     */
    public int getId() {
        return id;
    }

    /**
     * Définit l'identifiant du mot.
     * Appelé par DatabaseHelper après lecture depuis la base.
     * @param id L'identifiant à définir
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Retourne le mot en langue source.
     * @return Le mot (ex: "apple")
     */
    public String getMot() {
        return mot;
    }

    /**
     * Définit le mot en langue source.
     * @param mot Le mot à définir
     */
    public void setMot(String mot) {
        this.mot = mot;
    }

    /**
     * Retourne la traduction du mot.
     * @return La traduction (ex: "pomme")
     */
    public String getTraduction() {
        return traduction;
    }

    /**
     * Définit la traduction du mot.
     * @param traduction La traduction à définir
     */
    public void setTraduction(String traduction) {
        this.traduction = traduction;
    }

    /**
     * Retourne la langue du mot.
     * @return La langue (ex: "Anglais")
     */
    public String getLangue() {
        return langue;
    }

    /**
     * Définit la langue du mot.
     * @param langue La langue à définir
     */
    public void setLangue(String langue) {
        this.langue = langue;
    }

    /**
     * Retourne le score de maîtrise.
     * @return Le score entre 0 et 5
     */
    public int getScoreMaitrise() {
        return scoreMaitrise;
    }

    /**
     * Définit le score de maîtrise.
     * @param scoreMaitrise Le score entre 0 et 5
     */
    public void setScoreMaitrise(int scoreMaitrise) {
        this.scoreMaitrise = scoreMaitrise;
    }

    /**
     * Retourne la date d'ajout.
     * @return La date au format YYYY-MM-DD
     */
    public String getDateAjout() {
        return dateAjout;
    }

    /**
     * Définit la date d'ajout.
     * @param dateAjout La date au format YYYY-MM-DD
     */
    public void setDateAjout(String dateAjout) {
        this.dateAjout = dateAjout;
    }

    /**
     * Retourne la phrase d'exemple.
     * @return L'exemple ou null si non renseigné
     */
    public String getExemple() {
        return exemple;
    }

    /**
     * Définit la phrase d'exemple.
     * @param exemple La phrase d'exemple (peut être null)
     */
    public void setExemple(String exemple) {
        this.exemple = exemple;
    }

    /**
     * Retourne la phonétique.
     * @return La phonétique ou null si non renseignée
     */
    public String getPhonetique() {
        return phonetique;
    }

    /**
     * Définit la phonétique.
     * @param phonetique La phonétique (peut être null)
     */
    public void setPhonetique(String phonetique) {
        this.phonetique = phonetique;
    }

    // ============================================================
    // MÉTHODE toString (utile pour le débogage)
    // ============================================================

    /**
     * Représentation textuelle d'un Mot — utile pour les logs.
     * Exemple : Log.d("TAG", mot.toString())
     * Affiche : Mot{id=1, mot='apple', langue='Anglais', score=3}
     *
     * @return Une chaîne lisible décrivant l'objet
     */
    @Override
    public String toString() {
        return "Mot{"
                + "id=" + id
                + ", mot='" + mot + '\''
                + ", langue='" + langue + '\''
                + ", score=" + scoreMaitrise
                + '}';
    }
}