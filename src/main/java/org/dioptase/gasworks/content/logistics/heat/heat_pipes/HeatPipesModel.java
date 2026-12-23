package org.dioptase.gasworks.content.logistics.heat.heat_pipes;

import com.simibubi.create.foundation.block.connected.CTModel;
import com.simibubi.create.foundation.block.connected.ConnectedTextureBehaviour;
import com.simibubi.create.foundation.block.connected.RotatedPillarCTBehaviour;
import net.minecraft.client.resources.model.BakedModel;
import org.dioptase.gasworks.registry.GasworksSpriteShifts;

public class HeatPipesModel extends CTModel {
    public HeatPipesModel(BakedModel originalModel, ConnectedTextureBehaviour behaviour) {
        super(originalModel, new RotatedPillarCTBehaviour(GasworksSpriteShifts.HEAT_PIPES, null));
    }
}
