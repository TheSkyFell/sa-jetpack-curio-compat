package top.theillusivec4.curios.api;

import java.util.Optional;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import top.theillusivec4.curios.api.type.capability.ICurioItem;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;

/** Stub of Curios 9.6.1+1.21.1. */
public final class CuriosApi {
    private CuriosApi() {}

    public static Optional<ICuriosItemHandler> getCuriosInventory(LivingEntity livingEntity) {
        throw new AssertionError("stub");
    }

    /** Gives every stack of the item this curio behaviour (later registrations replace earlier ones). */
    public static void registerCurio(Item item, ICurioItem icurio) {
        throw new AssertionError("stub");
    }
}
