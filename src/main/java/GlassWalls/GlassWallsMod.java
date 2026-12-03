package GlassWalls;

import java.awt.Color;
import necesse.engine.modLoader.annotations.ModEntry;
import necesse.engine.registries.RecipeTechRegistry;
import necesse.inventory.item.toolItem.ToolType;
import necesse.inventory.recipe.Ingredient;
import necesse.inventory.recipe.Recipe;
import necesse.inventory.recipe.Recipes;

@ModEntry
public class GlassWallsMod {

    public void init() {
        GlassFloorLayers.register();
        GlassWallObject.registerGlassWallObjects("glass", "glasswall", 0f, new Color(222, 221, 227), 0.5F, 1.0F);
        GlassFloorObject.registerGlassFloorFamily("glassfloor", "glassfloor", ToolType.PICKAXE, new Color(222, 221, 227), 0.5F);
        GlassFloorRoofObject.registerGlassFloorRoofFamily("glassroof", "glassfloor", ToolType.PICKAXE, new Color(222, 221, 227), 0.5F);
    }

    public void initResources() {
    }

    public void postInit() {
        Recipes.registerModRecipe(new Recipe(
            "glasswall",
            1,
            RecipeTechRegistry.WORKSTATION,
            new Ingredient[]{new Ingredient("glass", 2)},
            false
        ));

        Recipes.registerModRecipe(new Recipe(
            "glassdoor",
            1,
            RecipeTechRegistry.WORKSTATION,
            new Ingredient[]{new Ingredient("glass", 2)},
            false
        ));

        Recipes.registerModRecipe(new Recipe(
            "glassfloor",
            1,
            RecipeTechRegistry.WORKSTATION,
            new Ingredient[]{new Ingredient("glass", 1)},
            false
        ));

        Recipes.registerModRecipe(new Recipe(
            "glassfloorinterior",
            1,
            RecipeTechRegistry.WORKSTATION,
            new Ingredient[]{new Ingredient("glass", 1)},
            false
        ));

        Recipes.registerModRecipe(new Recipe(
            "glassfloorcorner",
            1,
            RecipeTechRegistry.WORKSTATION,
            new Ingredient[]{new Ingredient("glass", 1)},
            false
        ));

        Recipes.registerModRecipe(new Recipe(
            "glassfloorinnercorner",
            1,
            RecipeTechRegistry.WORKSTATION,
            new Ingredient[]{new Ingredient("glass", 1)},
            false
        ));

        Recipes.registerModRecipe(new Recipe(
            "glassfloorside",
            1,
            RecipeTechRegistry.WORKSTATION,
            new Ingredient[]{new Ingredient("glass", 1)},
            false
        ));

        Recipes.registerModRecipe(new Recipe(
            "glassfloordoubleside",
            1,
            RecipeTechRegistry.WORKSTATION,
            new Ingredient[]{new Ingredient("glass", 1)},
            false
        ));

        Recipes.registerModRecipe(new Recipe(
            "glassfloordoublecorner",
            1,
            RecipeTechRegistry.WORKSTATION,
            new Ingredient[]{new Ingredient("glass", 1)},
            false
        ));

        Recipes.registerModRecipe(new Recipe(
            "glassfloordoubleinnercorner",
            1,
            RecipeTechRegistry.WORKSTATION,
            new Ingredient[]{new Ingredient("glass", 1)},
            false
        ));

        Recipes.registerModRecipe(new Recipe(
            "glassfloorquadinnercorner",
            1,
            RecipeTechRegistry.WORKSTATION,
            new Ingredient[]{new Ingredient("glass", 1)},
            false
        ));

        Recipes.registerModRecipe(new Recipe(
            "glassroof",
            1,
            RecipeTechRegistry.WORKSTATION,
            new Ingredient[]{new Ingredient("glass", 1)},
            false
        ));

        Recipes.registerModRecipe(new Recipe(
            "glassroofinterior",
            1,
            RecipeTechRegistry.WORKSTATION,
            new Ingredient[]{new Ingredient("glass", 1)},
            false
        ));

        Recipes.registerModRecipe(new Recipe(
            "glassroofcorner",
            1,
            RecipeTechRegistry.WORKSTATION,
            new Ingredient[]{new Ingredient("glass", 1)},
            false
        ));

        Recipes.registerModRecipe(new Recipe(
            "glassroofinnercorner",
            1,
            RecipeTechRegistry.WORKSTATION,
            new Ingredient[]{new Ingredient("glass", 1)},
            false
        ));

        Recipes.registerModRecipe(new Recipe(
            "glassroofside",
            1,
            RecipeTechRegistry.WORKSTATION,
            new Ingredient[]{new Ingredient("glass", 1)},
            false
        ));

        Recipes.registerModRecipe(new Recipe(
            "glassroofdoubleside",
            1,
            RecipeTechRegistry.WORKSTATION,
            new Ingredient[]{new Ingredient("glass", 1)},
            false
        ));

        Recipes.registerModRecipe(new Recipe(
            "glassroofdoublecorner",
            1,
            RecipeTechRegistry.WORKSTATION,
            new Ingredient[]{new Ingredient("glass", 1)},
            false
        ));

        Recipes.registerModRecipe(new Recipe(
            "glassroofdoubleinnercorner",
            1,
            RecipeTechRegistry.WORKSTATION,
            new Ingredient[]{new Ingredient("glass", 1)},
            false
        ));

        Recipes.registerModRecipe(new Recipe(
            "glassroofquadinnercorner",
            1,
            RecipeTechRegistry.WORKSTATION,
            new Ingredient[]{new Ingredient("glass", 1)},
            false
        ));
    }
}