package eaglermodloader.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "com.misterpemodder.shulkerboxtooltip.impl.util.EnvironmentUtil")
public abstract class ShulkerTooltipEnvironmentMixin {
	@Redirect(
		method = "<clinit>",
		at = @At(
			value = "INVOKE",
			target = "Ljava/lang/Class;getPackageName()Ljava/lang/String;"
		)
	)
	private static String eml$useKnownPackageName(Class<?> type) {
		return "com.misterpemodder.shulkerboxtooltip.impl.util";
	}
}
