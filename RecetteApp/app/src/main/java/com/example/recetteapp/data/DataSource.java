package com.example.recetteapp.data;

import com.example.recetteapp.model.Recipe;
import java.util.LinkedList;

public class DataSource {

    public DataSource() {}

    public LinkedList<Recipe> loadRecipes() {
        LinkedList<Recipe> list = new LinkedList<>();

        list.add(new Recipe(
                "Thiéboudienne",
                "Riz au poisson, plat national sénégalais.",
                "Ingrédients : riz brisé, thiof, tomates, oignons, carotte, chou, aubergine, piment.\n\n" +
                        "Préparation :\n1. Faire revenir le poisson.\n2. Préparer la sauce tomate.\n" +
                        "3. Cuire le riz dans la sauce. 4. Servir avec les légumes."
        ));

        list.add(new Recipe(
                "Yassa Poulet",
                "Poulet mariné aux oignons et citron.",
                "Ingrédients : poulet, oignons, citron, moutarde, huile, sel, poivre.\n\n" +
                        "Préparation :\n1. Mariner le poulet 2h.\n2. Griller le poulet.\n" +
                        "3. Cuire les oignons. 4. Mélanger et servir avec du riz."
        ));

        list.add(new Recipe(
                "Mafé",
                "Ragoût à la pâte d'arachide.",
                "Ingrédients : viande, pâte d'arachide, tomates, oignons, légumes variés.\n\n" +
                        "Préparation :\n1. Faire dorer la viande.\n2. Ajouter oignons et tomates.\n" +
                        "3. Incorporer la pâte d'arachide diluée. 4. Mijoter 45 min."
        ));

        list.add(new Recipe(
                "Caldou",
                "Soupe de poisson au riz blanc.",
                "Ingrédients : poisson entier, riz, citron, piment, oignons, tomates.\n\n" +
                        "Préparation :\n1. Cuire le poisson dans l'eau avec légumes.\n" +
                        "2. Servir le bouillon avec du riz blanc. 3. Accompagner de citron."
        ));

        list.add(new Recipe(
                "Domoda",
                "Ragoût de viande à la tomate et arachide.",
                "Ingrédients : viande de boeuf, pâte tomate, arachides, oignons, légumes.\n\n" +
                        "Préparation :\n1. Faire revenir la viande et les oignons.\n" +
                        "2. Ajouter tomate et pâte d'arachide.\n3. Mijoter 1h. 4. Servir avec riz."
        ));

        return list;
    }
}
