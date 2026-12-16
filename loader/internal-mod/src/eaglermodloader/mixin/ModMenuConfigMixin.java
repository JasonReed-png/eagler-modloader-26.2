package eaglermodloader.mixin;

import java.io.BufferedWriter;
import java.io.StringWriter;
import java.nio.file.OpenOption;
import java.nio.file.Path;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.terraformersmc.modmenu.config.ModMenuConfigManager")
public abstract class ModMenuConfigMixin {
	@Inject(method = "initializeConfig", at = @At("HEAD"), cancellable = true)
	private static void eml$skipConfigLoad(CallbackInfo ci) {
		ci.cancel();
	}

	@Redirect(
		method = "save",
		at = @At(
			value = "INVOKE",
			target = "Ljava/nio/file/Files;newBufferedWriter(Ljava/nio/file/Path;[Ljava/nio/file/OpenOption;)Ljava/io/BufferedWriter;"
		)
	)
	private static BufferedWriter eml$discardConfigWrite(Path path, OpenOption... options) {
		return new BufferedWriter(new StringWriter());
	}
}
