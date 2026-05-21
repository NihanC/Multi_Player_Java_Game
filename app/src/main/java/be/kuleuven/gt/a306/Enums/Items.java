package be.kuleuven.gt.a306.Enums;

import android.content.Context;
import android.widget.Toast;

import be.kuleuven.gt.a306.PlayerState;
import be.kuleuven.gt.a306.R;
import be.kuleuven.gt.a306.helperclass.MemorizationPhase;
import be.kuleuven.gt.a306.helperclass.ResourceBoostable;
import be.kuleuven.gt.a306.helperclass.XpBoostable;

public enum Items {

    AXE("Axe", Currency.WOOD, 3, Currency.BERRY, 2, R.drawable.axefinal) {
        @Override
        public void use(Context context, UseTarget target) {
            // TODO: colleague implements axe-swing / tree-chopping logic
            // e.g. if (target.entity instanceof Tree) ((Tree) target.entity).chop();
            Toast.makeText(context, "Axe swung!", Toast.LENGTH_SHORT).show();
        }
    },
    REINFORCED_AXE("Reinforced_Axe", Currency.WOOD, 5, Currency.WOOD, 3, R.drawable.betteraxe) {
        @Override
        public void use(Context context, UseTarget target) {
            // TODO: colleague implements reinforced-axe logic
            Toast.makeText(context, "Reinforced Axe swung!", Toast.LENGTH_SHORT).show();
        }
    },
    SWORD("Sword", Currency.BERRY, 3, Currency.WOOD, 2, R.drawable.sword) {
        @Override
        public void use(Context context, UseTarget target) {
            // TODO: colleague implements sword-hit / mob-combat logic
            // e.g. if (target.entity instanceof Mob) ((Mob) target.entity).takeDamage(swordDamage);
            Toast.makeText(context, "Sword struck!", Toast.LENGTH_SHORT).show();
        }
    },
    WAND("Wand", Currency.BERRY, 4, Currency.BERRY, 2, R.drawable.wand) {
        @Override
        public void use(Context context, UseTarget target) {
            // TODO: colleague implements wand / spell logic
            Toast.makeText(context, "Wand cast!", Toast.LENGTH_SHORT).show();
        }
    },

    TIME_POTION("Time_Potion", Currency.FISH, 3, Currency.BERRY, 2, R.drawable.ic_potion) {
        @Override
        public void use(Context context, UseTarget target) {
            if (context instanceof MemorizationPhase) {
                ((MemorizationPhase) context).extendViewingTime(5_000);
                Toast.makeText(context, "Time Potion used!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(context, "Time Potion doesn't work here", Toast.LENGTH_SHORT).show();
            }
            PlayerState.getInstance().activateTimePotion();
        }
    },
    RESOURCE_POTION("x2_Resource_Potion", Currency.FISH, 5, Currency.WOOD, 2, R.drawable.potion_resources) {
        @Override
        public void use(Context context, UseTarget target) {
            if (context instanceof ResourceBoostable) {
                ((ResourceBoostable) context).applyResourceMultiplier(2.0);
                Toast.makeText(context, "Resource Potion used! x2 resources active.", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(context, "Resource Potion doesn't work here", Toast.LENGTH_SHORT).show();
            }
            PlayerState.getInstance().activateResourcePotion();
        }
    },
    XP_POTION("x2_XP_Potion", Currency.FISH, 8, Currency.BERRY, 2, R.drawable.potion_xp) {
        @Override
        public void use(Context context, UseTarget target) {
            if (context instanceof XpBoostable) {
                ((XpBoostable) context).applyXpMultiplier(2.0);
                Toast.makeText(context, "XP Potion used! x2 XP active.", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(context, "XP Potion doesn't work here", Toast.LENGTH_SHORT).show();
            }
            PlayerState.getInstance().activateXpPotion();
        }
    },


    LUMINA("Lumina", Currency.BERRY, 2, Currency.BERRY, 1, R.drawable.holylight) {
        @Override
        public void use(Context context, UseTarget target) {
            Toast.makeText(context, "Lumos cast!", Toast.LENGTH_SHORT).show();
        }
    },
    PETRUS("Petrus", Currency.WOOD, 3, Currency.WOOD, 1, R.drawable.thestone) {
        @Override
        public void use(Context context, UseTarget target) {
            Toast.makeText(context, "Protectum cast!", Toast.LENGTH_SHORT).show();
        }
    },
    AQUARA("Aquara", Currency.FISH, 3, Currency.FISH, 1, R.drawable.watersplash) {
        @Override
        public void use(Context context, UseTarget target) {
            Toast.makeText(context, "Ignis cast!", Toast.LENGTH_SHORT).show();
        }
    },
    VENTUS("Ventus", Currency.BERRY, 4, Currency.BERRY, 2, R.drawable.hurricane) {
        @Override
        public void use(Context context, UseTarget target) {
            Toast.makeText(context, "Aquara cast!", Toast.LENGTH_SHORT).show();
        }
    },
    IGNIS("Ignis", Currency.WOOD, 4, Currency.WOOD, 2, R.drawable.firefinal) {
        @Override
        public void use(Context context, UseTarget target) {
            Toast.makeText(context, "Ventis cast!", Toast.LENGTH_SHORT).show();
        }
    },
    LUMINA_PLUS("Lumina+", Currency.BERRY, 5, Currency.BERRY, 2, R.drawable.holylight) {
        @Override
        public void use(Context context, UseTarget target) {
            Toast.makeText(context, "Lumos+ cast!", Toast.LENGTH_SHORT).show();
        }
    },
    PETRUS_PLUS("Petrus+", Currency.WOOD, 5, Currency.WOOD, 2, R.drawable.thestone) {
        @Override
        public void use(Context context, UseTarget target) {
            Toast.makeText(context, "Protectum+ cast!", Toast.LENGTH_SHORT).show();
        }
    },
    IGNIS_PLUS("Ignis+", Currency.FISH, 5, Currency.FISH, 2, R.drawable.firefinal) {
        @Override
        public void use(Context context, UseTarget target) {
            Toast.makeText(context, "Ignis+ cast!", Toast.LENGTH_SHORT).show();
        }
    },
    AQUARA_PLUS("Aquara+", Currency.BERRY, 6, Currency.BERRY, 3, R.drawable.watersplash) {
        @Override
        public void use(Context context, UseTarget target) {
            Toast.makeText(context, "Aquara+ cast!", Toast.LENGTH_SHORT).show();
        }
    },
    VENTUS_PLUS("Ventus+", Currency.WOOD, 6, Currency.WOOD, 3, R.drawable.hurricane) {
        @Override
        public void use(Context context, UseTarget target) {
            Toast.makeText(context, "Ventis+ cast!", Toast.LENGTH_SHORT).show();
        }
    };

    // ── Constructor ────────────────────────────────────────────────────────

    private final String name;
    private final Currency buyCurrency;
    private final int buyPrice;
    private final Currency sellCurrency;
    private final int sellPrice;
    private final int drawableRes;

    Items(String name, Currency buyCurrency, int buyPrice,
          Currency sellCurrency, int sellPrice, int drawableRes) {
        this.name         = name;
        this.buyCurrency  = buyCurrency;
        this.buyPrice     = buyPrice;
        this.sellCurrency = sellCurrency;
        this.sellPrice    = sellPrice;
        this.drawableRes  = drawableRes;
    }

    // ── use() ──────────────────────────────────────────────────────────────

    /**
     * Called when the player taps a world target while this item is selected
     * in the hotbar. Every item decrements its stack by 1 AFTER this returns
     * (handled in PlayerInventory.useFromHotbar — not here).
     *
     * @param context The activity/game context.
     * @param target  What was tapped in the world. See UseTarget below.
     */
    public abstract void use(Context context, UseTarget target);

    // ── UseTarget ──────────────────────────────────────────────────────────

    /**
     * Describes what the player tapped in the world when using an item.
     * The activity that receives the tap creates this and passes it to
     * HotbarManager.onWorldTap(x, y, entity).
     *
     * Colleague: cast entity to whatever type your game uses
     * (Mob, Tree, Tile, etc.) inside each use() implementation above.
     */
    public static class UseTarget {
        /** World-space X of the tap (pixels, tile index, or whatever the engine uses). */
        public final float worldX;
        /** World-space Y of the tap. */
        public final float worldY;
        /**
         * The game object that was tapped, or null for empty ground.
         * Colleague types this however their entity/scene system works.
         */
        public final Object entity;

        public UseTarget(float worldX, float worldY, Object entity) {
            this.worldX  = worldX;
            this.worldY  = worldY;
            this.entity  = entity;
        }

        /** Convenience constructor when no specific entity was tapped. */
        public UseTarget(float worldX, float worldY) {
            this(worldX, worldY, null);
        }
    }

    // ── Getters ────────────────────────────────────────────────────────────

    public int getDrawableRes()       { return drawableRes; }
    public String getName()           { return name; }
    public Currency getBuyCurrency()  { return buyCurrency; }
    public int getBuyPrice()          { return buyPrice; }
    public Currency getSellCurrency() { return sellCurrency; }
    public int getSellPrice()         { return sellPrice; }

    /** @deprecated No longer meaningful — all items decrement on use. */
    @Deprecated
    public boolean isConsumable()     { return true; }

    public static Items fromName(String name) {
        for (Items item : values()) {
            if (item.name.equals(name)) return item;
        }
        return null;
    }

    public boolean isTool() {
        return this == AXE || this == REINFORCED_AXE || this == SWORD || this == WAND;
    }

    public boolean isPotion() {
        return this == TIME_POTION || this == RESOURCE_POTION || this == XP_POTION;
    }

    public boolean isSpell() {
        return this == LUMINA || this == PETRUS || this == AQUARA || this == VENTUS ||
                this == IGNIS || this == LUMINA_PLUS || this == PETRUS_PLUS ||
                this == IGNIS_PLUS || this == AQUARA_PLUS || this == VENTUS_PLUS;
    }

    public int getForestWoodPower() {
        switch (this) {
            case AXE: return 5;
            case REINFORCED_AXE: return 9;
            case WAND: return 3;
            case IGNIS: return 3;
            case IGNIS_PLUS: return 4;
            case PETRUS: return 3;
            case AQUARA: return 3;
            default: return 2;
        }
    }

    public int getForestBerryPower() {
        switch (this) {
            case WAND: return 6;
            case REINFORCED_AXE: return 4;
            case AXE: return 3;
            case LUMINA: return 3;
            case LUMINA_PLUS: return 4;
            case VENTUS: return 3;
            case VENTUS_PLUS: return 4;
            case AQUARA: return 3;
            case PETRUS: return 4;
            default: return 2;
        }
    }

    public int getMobDamage() {
        switch (this) {
            case SWORD: return 8;
            case WAND: return 5;
            case IGNIS: return 10;
            case IGNIS_PLUS: return 15;
            case AQUARA_PLUS: return 12;
            case PETRUS_PLUS: return 6;
            default: return 2;
        }
    }
}