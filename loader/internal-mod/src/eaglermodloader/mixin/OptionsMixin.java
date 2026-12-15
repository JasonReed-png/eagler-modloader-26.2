package eaglermodloader.mixin;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import eaglermodloader.runtime.EmlHooks;

@Mixin(targets = "net.minecraft.client.Options")
public abstract class OptionsMixin {
	@Inject(method = "<init>", at = @At("HEAD"))
	private void eml$startClient(CallbackInfo ci) {
		Minecraft client = Minecraft.getInstance();
		EmlHooks.startClient(client.gameDirectory, client);
	}
}
