package dev.totemcharm.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.totemcharm.CharmModel;
import dev.totemcharm.Config;
import dev.totemcharm.ConfigScreen;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public class ItemInHandRendererMixin {
    @Inject(method = "renderItem", at = @At("HEAD"), cancellable = true)
    private void totemcharm$render(LivingEntity entity, ItemStack stack, ItemDisplayContext context,
                                   PoseStack poseStack, SubmitNodeCollector collector, int light,
                                   CallbackInfo ci) {
        Config cfg = Config.INSTANCE;
        if (!cfg.enabled || !stack.is(Items.TOTEM_OF_UNDYING) || stack != entity.getOffhandItem()) return;

        double t = (System.nanoTime() % 3_600_000_000_000L) / 1.0e9;
        float bob = (float) Math.sin(t * 2.5) * 0.04f * cfg.bob;
        float scale = cfg.size * (1f + (float) Math.sin(t * 4.0) * 0.08f * cfg.pulse);
        float spin = (float) ((t * 90.0 * cfg.spin) % 360.0);
        float wobble = (float) Math.sin(t * 5.0) * 12f * cfg.wobble;

        int tint = cfg.rainbow
                ? Mth.hsvToRgb((float) (t * 0.15 % 1.0), 0.6f, 1f)
                : ConfigScreen.TINTS[Math.floorMod(cfg.tint, ConfigScreen.TINTS.length)];
        int packedLight = cfg.glow ? 0xF000F0 : light;
        float thickness = cfg.thickness;

        poseStack.pushPose();
        poseStack.translate(cfg.x, cfg.y + bob, cfg.z);
        poseStack.mulPose(Axis.ZP.rotationDegrees(cfg.tilt + wobble));
        poseStack.mulPose(Axis.YP.rotationDegrees(spin));
        poseStack.scale(scale, scale, scale);
        collector.submitCustomGeometry(poseStack, RenderTypes.entityCutoutNoCull(CharmModel.texture()),
                (pose, consumer) -> CharmModel.emit(pose, consumer, packedLight, tint, thickness));
        poseStack.popPose();
        ci.cancel();
    }
}
