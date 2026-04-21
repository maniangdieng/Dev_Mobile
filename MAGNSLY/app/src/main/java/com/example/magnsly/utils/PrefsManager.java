package com.example.magnsly.utils;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * PrefsManager — Wrapper simplifié pour SharedPreferences.
 * Centralise toutes les préférences de l'application.
 * Pattern Singleton : une seule instance dans toute l'app.
 */
public class PrefsManager {

    private static final String PREFS_NAME        = "magnsly_prefs";
    private static final String KEY_LANGUE_FILTRE = "langue_filtre";
    private static final String KEY_TRI           = "ordre_tri";
    private static final String KEY_FIRST_LAUNCH  = "first_launch";

    private static PrefsManager instance;
    private final SharedPreferences prefs;

    /**
     * Retourne l'instance unique de PrefsManager.
     * @param context Le contexte Android
     * @return L'instance unique
     */
    public static synchronized PrefsManager getInstance(Context context) {
        if (instance == null) {
            instance = new PrefsManager(context.getApplicationContext());
        }
        return instance;
    }

    /** Constructeur privé — utiliser getInstance() */
    private PrefsManager(Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    /**
     * Sauvegarde la dernière langue filtrée.
     * @param langue La langue sélectionnée (ex: "Anglais")
     */
    public void setLangueFiltre(String langue) {
        prefs.edit().putString(KEY_LANGUE_FILTRE, langue).apply();
    }

    /**
     * Récupère la dernière langue filtrée.
     * @return La langue sauvegardée, ou "Toutes" par défaut
     */
    public String getLangueFiltre() {
        return prefs.getString(KEY_LANGUE_FILTRE, "Toutes");
    }

    /**
     * Sauvegarde l'ordre de tri choisi.
     * @param tri L'ordre (ex: "date", "score", "alpha")
     */
    public void setOrdreTri(String tri) {
        prefs.edit().putString(KEY_TRI, tri).apply();
    }

    /**
     * Récupère l'ordre de tri sauvegardé.
     * @return L'ordre de tri, ou "date" par défaut
     */
    public String getOrdreTri() {
        return prefs.getString(KEY_TRI, "date");
    }

    /**
     * Vérifie si c'est le premier lancement de l'app.
     * @return true si c'est le premier lancement
     */
    public boolean isFirstLaunch() {
        return prefs.getBoolean(KEY_FIRST_LAUNCH, true);
    }

    /**
     * Marque l'application comme déjà lancée une fois.
     */
    public void setFirstLaunchDone() {
        prefs.edit().putBoolean(KEY_FIRST_LAUNCH, false).apply();
    }
}