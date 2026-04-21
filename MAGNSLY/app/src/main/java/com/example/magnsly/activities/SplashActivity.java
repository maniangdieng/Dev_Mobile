package com.example.magnsly.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.example.magnsly.R;

/**
 * SplashActivity — Écran de lancement affiché pendant 2 secondes.
 * Affiche le logo MAGNSLY puis redirige automatiquement vers MainActivity.
 * finish() est appelé pour supprimer cet écran de la pile de navigation
 * (l'utilisateur ne peut pas y revenir en appuyant sur "Retour").
 */
public class SplashActivity extends AppCompatActivity {

    /** Durée d'affichage du splash screen en millisecondes */
    private static final int SPLASH_DURATION = 2000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Handler permet d'exécuter du code après un délai fixé.
        // Looper.getMainLooper() garantit l'exécution sur le thread UI.
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                // Lance l'écran principal
                Intent intent = new Intent(SplashActivity.this, MainActivity.class);
                startActivity(intent);
                // Supprime SplashActivity de la pile pour éviter d'y revenir
                finish();
            }
        }, SPLASH_DURATION);
    }
}