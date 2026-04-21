package com.example.magnsly.utils;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.view.View;

/**
 * FlipAnimator — Gère l'animation flip 3D sur les CardView flashcard.
 * Utilise ObjectAnimator pour faire pivoter la carte sur l'axe Y.
 * Phase 1 : recto tourne de 0° à 90° (disparaît)
 * Phase 2 : verso tourne de -90° à 0° (apparaît)
 */
public class FlipAnimator {

    /** Durée totale de l'animation en millisecondes */
    private static final int FLIP_DURATION = 400;

    /**
     * Lance l'animation flip du recto vers le verso.
     * Cache le recto et affiche le verso avec une rotation 3D.
     *
     * @param rectoView La vue actuellement visible (face avant)
     * @param versoView La vue à afficher (face arrière)
     */
    public static void flipCard(final View rectoView, final View versoView) {

        // Phase 1 : le recto tourne de 0° à 90° (la carte "se couche")
        final ObjectAnimator flipOut = ObjectAnimator.ofFloat(
                rectoView, "rotationY", 0f, 90f);
        flipOut.setDuration(FLIP_DURATION / 2);

        // Phase 2 : le verso tourne de -90° à 0° (la carte "se redresse")
        final ObjectAnimator flipIn = ObjectAnimator.ofFloat(
                versoView, "rotationY", -90f, 0f);
        flipIn.setDuration(FLIP_DURATION / 2);

        // Au milieu : on cache le recto et on montre le verso
        flipOut.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                rectoView.setVisibility(View.GONE);
                versoView.setVisibility(View.VISIBLE);
            }
        });

        // AnimatorSet : joue flipIn APRÈS flipOut
        AnimatorSet set = new AnimatorSet();
        set.play(flipIn).after(flipOut);
        set.start();
    }

    /**
     * Réinitialise la carte à son état de départ (recto visible, verso caché).
     * Appelée avant d'afficher le mot suivant.
     *
     * @param rectoView La face avant à remettre visible
     * @param versoView La face arrière à cacher
     */
    public static void resetCard(View rectoView, View versoView) {
        rectoView.setRotationY(0f);
        versoView.setRotationY(0f);
        rectoView.setVisibility(View.VISIBLE);
        versoView.setVisibility(View.GONE);
    }
}