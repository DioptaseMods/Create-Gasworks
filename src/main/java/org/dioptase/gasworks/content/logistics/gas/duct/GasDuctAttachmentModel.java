package org.dioptase.gasworks.content.logistics.gas.duct;

import com.simibubi.create.content.decoration.bracket.BracketedBlockEntityBehaviour;
import com.simibubi.create.content.fluids.FluidTransportBehaviour.AttachmentTypes;
import com.simibubi.create.content.fluids.FluidTransportBehaviour.AttachmentTypes.ComponentPartials;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.model.BakedModelWrapperWithData;
import net.createmod.catnip.data.Iterate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelData.Builder;
import net.neoforged.neoforge.client.model.data.ModelProperty;
import net.neoforged.neoforge.common.util.TriState;
import org.dioptase.gasworks.registry.GasworksPartialModels;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class GasDuctAttachmentModel extends BakedModelWrapperWithData {

    private static final ModelProperty<PipeModelData> DUCT_PROPERTY = new ModelProperty<>();
    private final boolean ao;

    public static GasDuctAttachmentModel withAO(BakedModel template) {
        return new GasDuctAttachmentModel(template, true);
    }

    public static GasDuctAttachmentModel withoutAO(BakedModel template) {
        return new GasDuctAttachmentModel(template, false);
    }

    public GasDuctAttachmentModel(BakedModel template, boolean ao) {
        super(template);
        this.ao = ao;
    }

    private DuctTier getTier(BlockState state) {
        if (state.getBlock() instanceof GasDuctBlock ductBlock) {
            return ductBlock.getTier();
        }
        return DuctTier.INDUSTRIAL_IRON;
    }

    @Override
    protected ModelData.Builder gatherModelData(Builder builder, BlockAndTintGetter world, BlockPos pos, BlockState state,
                                                ModelData blockEntityData) {
        PipeModelData data = new PipeModelData();
        BracketedBlockEntityBehaviour bracket = BlockEntityBehaviour.get(world, pos, BracketedBlockEntityBehaviour.TYPE);

        for (Direction d : Iterate.directions)
            data.putAttachment(d, GasDuctBlock.getRenderedRimAttachment(world, pos, state, d));
        if (bracket != null)
            data.putBracket(bracket.getBracket());

        data.setEncased(GasDuctBlock.shouldDrawCasing(world, pos, state));
        return builder.with(DUCT_PROPERTY, data);
    }

    @Override
    public ChunkRenderTypeSet getRenderTypes(@NotNull BlockState state, @NotNull RandomSource rand, @NotNull ModelData data) {
        List<ChunkRenderTypeSet> set = new ArrayList<>();
        DuctTier tier = getTier(state);

        set.add(super.getRenderTypes(state, rand, data));
        set.add(GasworksPartialModels.GAS_DUCT_CASINGS.get(tier).get().getRenderTypes(state, rand, data));

        if (data.has(DUCT_PROPERTY)) {
            PipeModelData pipeData = data.get(DUCT_PROPERTY);
            for (Direction d : Iterate.directions) {
                AttachmentTypes type = pipeData.getAttachment(d);
                for (ComponentPartials partial : type.partials) {
                    ChunkRenderTypeSet attachmentRenderTypeSet = GasworksPartialModels.GAS_DUCT_ATTACHMENTS.get(tier)
                            .get(partial).get(d)
                            .get().getRenderTypes(state, rand, data);
                    set.add(attachmentRenderTypeSet);
                }
            }
        }

        return ChunkRenderTypeSet.union(set);
    }

    @Override
    public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource rand, ModelData data, RenderType renderType) {
        List<BakedQuad> quads = super.getQuads(state, side, rand, data, renderType);
        if (data.has(DUCT_PROPERTY)) {
            PipeModelData pipeData = data.get(DUCT_PROPERTY);
            quads = new ArrayList<>(quads);
            addQuads(quads, state, side, rand, data, pipeData, renderType);
        }
        return quads;
    }

    @Override
    public TriState useAmbientOcclusion(BlockState state, ModelData data, RenderType renderType) {
        if (ao) {
            return TriState.TRUE;
        } else {
            return TriState.FALSE;
        }
    }

    @Override
    public boolean useAmbientOcclusion() {
        return ao;
    }

    private void addQuads(List<BakedQuad> quads, BlockState state, Direction side, RandomSource rand, ModelData data,
                          PipeModelData pipeData, RenderType renderType) {
        BakedModel bracket = pipeData.getBracket();
        if (bracket != null)
            quads.addAll(bracket.getQuads(state, side, rand, data, renderType));

        DuctTier tier = getTier(state);
        for (Direction d : Iterate.directions) {
            AttachmentTypes type = pipeData.getAttachment(d);
            for (ComponentPartials partial : type.partials) {
                quads.addAll(GasworksPartialModels.GAS_DUCT_ATTACHMENTS.get(tier)
                        .get(partial)
                        .get(d)
                        .get()
                        .getQuads(state, side, rand, data, renderType));
            }
        }
        if (pipeData.isEncased())
            quads.addAll(GasworksPartialModels.GAS_DUCT_CASINGS.get(tier).get()
                    .getQuads(state, side, rand, data, renderType));
    }

    private static class PipeModelData {
        private final AttachmentTypes[] attachments;
        private boolean encased;
        private BakedModel bracket;

        public PipeModelData() {
            attachments = new AttachmentTypes[6];
            Arrays.fill(attachments, AttachmentTypes.NONE);
        }

        public void putBracket(BlockState state) {
            if (state != null) {
                this.bracket = Minecraft.getInstance()
                        .getBlockRenderer()
                        .getBlockModel(state);
            }
        }

        public BakedModel getBracket() {
            return bracket;
        }

        public void putAttachment(Direction face, AttachmentTypes rim) {
            attachments[face.get3DDataValue()] = rim;
        }

        public AttachmentTypes getAttachment(Direction face) {
            return attachments[face.get3DDataValue()];
        }

        public void setEncased(boolean encased) {
            this.encased = encased;
        }

        public boolean isEncased() {
            return encased;
        }
    }
}
