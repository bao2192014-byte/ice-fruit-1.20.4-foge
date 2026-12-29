package com.example.icefruit.registry;

import com.example.icefruit.IceFruitMod;
import com.example.icefruit.block.IceCageBlock;
import com.example.icefruit.block.IceFloorBlock;
import com.example.icefruit.block.IceSpikeBlock;
import com.example.icefruit.effect.FrozenEffect;
import com.example.icefruit.entity.IceBirdEntity;
import com.example.icefruit.entity.IceSpearEntity;
import com.example.icefruit.entity.IceSpikeProjectile;
import com.example.icefruit.item.IceFruitItem;
import com.example.icefruit.world.AddItemModifier;
import com.mojang.serialization.Codec;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModRegistry {
    private static final String ID = IceFruitMod.MODID;
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, ID);
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ID);
    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, ID);
    private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, ID);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);
    private static final DeferredRegister<Codec<? extends IGlobalLootModifier>> LOOT =
            DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, ID);

    public static final RegistryObject<Item> ICE_FRUIT = ITEMS.register("ice_fruit", IceFruitItem::new);

    public static final RegistryObject<Block> ICE_FLOOR = BLOCKS.register("ice_floor",
            () -> new IceFloorBlock(temp().friction(0.98F)));
    public static final RegistryObject<Block> ICE_CAGE = BLOCKS.register("ice_cage",
            () -> new IceCageBlock(temp().noOcclusion()
                    .isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p) -> false)));
    public static final RegistryObject<Block> ICE_SPIKE = BLOCKS.register("ice_spike",
            () -> new IceSpikeBlock(temp().noOcclusion().noCollission()));

    public static final RegistryObject<EntityType<IceSpearEntity>> ICE_SPEAR = ENTITIES.register("ice_spear",
            () -> entity(IceSpearEntity::new, 0.4F, 0.4F, "ice_spear"));
    public static final RegistryObject<EntityType<IceBirdEntity>> ICE_BIRD = ENTITIES.register("ice_bird",
            () -> entity(IceBirdEntity::new, 2.0F, 1.2F, "ice_bird"));
    public static final RegistryObject<EntityType<IceSpikeProjectile>> SPIKE_WAVE = ENTITIES.register("spike_wave",
            () -> entity(IceSpikeProjectile::new, 0.5F, 0.5F, "spike_wave"));

    public static final RegistryObject<MobEffect> FROZEN = EFFECTS.register("frozen", FrozenEffect::new);

    public static final RegistryObject<SoundEvent> S_EAT = sound("eat");
    public static final RegistryObject<SoundEvent> S_SPEAR = sound("spear");
    public static final RegistryObject<SoundEvent> S_SURGE = sound("surge");
    public static final RegistryObject<SoundEvent> S_BIRD = sound("bird");
    public static final RegistryObject<SoundEvent> S_EPOCH = sound("epoch");
    public static final RegistryObject<SoundEvent> S_SHATTER = sound("shatter");

    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.icefruit"))
            .icon(() -> new ItemStack(ICE_FRUIT.get()))
            .displayItems((params, out) -> out.accept(ICE_FRUIT.get()))
            .build());

    public static final RegistryObject<Codec<? extends IGlobalLootModifier>> ADD_ITEM =
            LOOT.register("add_item", () -> AddItemModifier.CODEC);

    private static BlockBehaviour.Properties temp() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.ICE).strength(-1.0F, 3600000.0F)
                .noLootTable().sound(SoundType.GLASS).pushReaction(PushReaction.BLOCK).randomTicks();
    }

    private static <T extends Entity> EntityType<T> entity(EntityType.EntityFactory<T> f, float w, float h, String name) {
        return EntityType.Builder.of(f, MobCategory.MISC).sized(w, h)
                .clientTrackingRange(8).updateInterval(1).noSave().build(name);
    }

    private static RegistryObject<SoundEvent> sound(String name) {
        return SOUNDS.register(name,
                () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(ID, name)));
    }

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        ENTITIES.register(bus);
        EFFECTS.register(bus);
        SOUNDS.register(bus);
        TABS.register(bus);
        LOOT.register(bus);
    }
}
