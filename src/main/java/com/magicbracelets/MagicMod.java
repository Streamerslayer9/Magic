package com.magicbracelets;

import com.magicbracelets.entity.RootsEntity;
import com.magicbracelets.entity.SpellOrbEntity;
import com.magicbracelets.item.BraceletItem;
import com.magicbracelets.item.ManaPotionItem;
import com.magicbracelets.magic.Element;
import com.magicbracelets.magic.MagicTicker;
import com.magicbracelets.magic.SpellCasting;
import com.magicbracelets.net.BraceletPayload;
import com.magicbracelets.net.CastPayload;
import com.magicbracelets.net.ManaPayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class MagicMod implements ModInitializer {
    public static final String MOD_ID = "magicbracelets";

    public static final Item NATURE_BRACELET = item("nature_bracelet", new BraceletItem(Element.NATURE, new Item.Settings().maxCount(1)));
    public static final Item FIRE_BRACELET = item("fire_bracelet", new BraceletItem(Element.FIRE, new Item.Settings().maxCount(1)));
    public static final Item WATER_BRACELET = item("water_bracelet", new BraceletItem(Element.WATER, new Item.Settings().maxCount(1)));
    public static final Item SAND_BRACELET = item("sand_bracelet", new BraceletItem(Element.SAND, new Item.Settings().maxCount(1)));
    public static final Item MANA_POTION = item("mana_potion", new ManaPotionItem(new Item.Settings().maxCount(16)));

    public static final EntityType<SpellOrbEntity> SPELL_ORB = Registry.register(Registries.ENTITY_TYPE, id("spell_orb"),
            EntityType.Builder.<SpellOrbEntity>create(SpellOrbEntity::new, SpawnGroup.MISC)
                    .dimensions(0.5f, 0.5f).maxTrackingRange(6).trackingTickInterval(10)
                    .disableSaving().disableSummon().build("spell_orb"));

    public static final EntityType<RootsEntity> ROOTS = Registry.register(Registries.ENTITY_TYPE, id("roots"),
            EntityType.Builder.<RootsEntity>create(RootsEntity::new, SpawnGroup.MISC)
                    .dimensions(1.0f, 1.0f).maxTrackingRange(6).trackingTickInterval(10)
                    .disableSaving().disableSummon().build("roots"));

    public static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }

    private static Item item(String name, Item item) {
        return Registry.register(Registries.ITEM, id(name), item);
    }

    @Override
    public void onInitialize() {
        Registry.register(Registries.ITEM_GROUP, id("main"), FabricItemGroup.builder()
                .displayName(Text.translatable("itemGroup.magicbracelets"))
                .icon(() -> new ItemStack(FIRE_BRACELET))
                .entries((context, entries) -> {
                    entries.add(NATURE_BRACELET);
                    entries.add(FIRE_BRACELET);
                    entries.add(WATER_BRACELET);
                    entries.add(SAND_BRACELET);
                    entries.add(MANA_POTION);
                })
                .build());

        PayloadTypeRegistry.playC2S().register(CastPayload.ID, CastPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(ManaPayload.ID, ManaPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(BraceletPayload.ID, BraceletPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(CastPayload.ID,
                (payload, context) -> SpellCasting.cast(context.player()));

        MagicTicker.register();
    }
}
