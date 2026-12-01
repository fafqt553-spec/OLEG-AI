package dev.oleg;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

public final class OlegEntities {
    public static final Identifier OLEG_ID = Identifier.of(OlegCompanion.MOD_ID, "oleg");
    public static final RegistryKey<EntityType<?>> OLEG_KEY = RegistryKey.of(RegistryKeys.ENTITY_TYPE, OLEG_ID);
    public static final EntityType<OlegEntity> OLEG = Registry.register(
            Registries.ENTITY_TYPE,
            OLEG_KEY,
            EntityType.Builder.create(OlegEntity::new, SpawnGroup.CREATURE)
                    .dimensions(0.6F, 1.8F)
                    .maxTrackingRange(10)
                    .trackingTickInterval(2)
                    .build(OLEG_KEY)
    );

    private OlegEntities() {}

    public static void initialize() {
        FabricDefaultAttributeRegistry.register(OLEG, MobEntity.createMobAttributes().build());
        OlegCompanion.LOGGER.info("Registered OLEG AI companion entity and attributes.");
    }
}
