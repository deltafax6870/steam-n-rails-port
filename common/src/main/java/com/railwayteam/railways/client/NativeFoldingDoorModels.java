package com.railwayteam.railways.client;

import java.util.LinkedHashMap;
import java.util.Map;
import com.railwayteam.railways.Railways;
import com.railwayteam.railways.content.palettes.PalettesColor;
import net.createmod.catnip.api.data.Couple;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.standalone.SimpleUnbakedStandaloneModel;
import net.neoforged.neoforge.client.model.standalone.StandaloneModelKey;

@EventBusSubscriber(modid = "railways", value = Dist.CLIENT)
public final class NativeFoldingDoorModels {
    private static final Map<Identifier, StandaloneModelKey<BlockStateModelPart>> MODELS = new LinkedHashMap<>();
    static {
        for (var color : PalettesColor.values()) {
            for (boolean windowed : new boolean[]{false, true}) {
                for (boolean left : new boolean[]{false, true}) {
                    var id = id(color, windowed, left);
                    MODELS.put(id, new StandaloneModelKey<>(id::toString));
                }
            }
        }
    }
    private NativeFoldingDoorModels() {}
    private static Identifier id(PalettesColor color, boolean windowed, boolean left) {
        return Railways.asResource("block/palettes/" + color.getSerializedName() + "/folding_door/fold_"
            + (left ? "left" : "right") + (windowed ? "_windowed" : ""));
    }
    public static Couple<StandaloneModelKey<BlockStateModelPart>> parts(PalettesColor color, boolean windowed) {
        return Couple.createWithContext(left -> MODELS.get(id(color, windowed, left)));
    }
    @SubscribeEvent public static void register(ModelEvent.RegisterStandalone event) {
        MODELS.forEach((id, key) -> event.register(key, SimpleUnbakedStandaloneModel.simpleModelWrapper(id)));
    }
}
