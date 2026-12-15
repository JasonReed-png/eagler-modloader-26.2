package eaglermodloader.mixin;

import java.nio.file.LinkOption;
import java.nio.file.Path;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.misterpemodder.shulkerboxtooltip.impl.config.ShulkerBoxTooltipConfigSerializer")
public abstract class ShulkerTooltipConfigMixin {
	@Redirect(
		method = "deserialize",
		at = @At(
			value = "INVOKE",
			target = "Ljava/nio/file/Files;exists(Ljava/nio/file/Path;[Ljava/nio/file/LinkOption;)Z"
		)
	)
	private boolean eml$useDefaultConfig(Path path, LinkOption... options) {
		return false;
	}

	@Inject(method = "serialize", at = @At("HEAD"), cancellable = true)
	private void eml$skipConfigWrite(CallbackInfo ci) {
		ci.cancel();
	}
}
