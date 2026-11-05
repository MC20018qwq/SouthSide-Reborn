package dev.southside.gui.menu;

import com.mojang.authlib.GameProfile;
import dev.southside.Southside;
import dev.southside.module.impl.render.PlayerAppearance;
import java.util.function.Supplier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.session.Session;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.client.util.SkinTextures;

public final class MenuSkin {
    private GameProfile profile;
    private Session session;
    private Supplier<SkinTextures> accountSkin;

    public SkinTextures get() {
        MinecraftClient client = MinecraftClient.getInstance();
        Session currentSession = client.getSession();
        GameProfile currentProfile = client.getGameProfile();
        if (session != currentSession || !currentProfile.equals(profile)) {
            session = currentSession;
            profile = currentProfile;
            accountSkin = currentSession.getAccountType() == Session.AccountType.LEGACY
                    ? () -> DefaultSkinHelper.getSkinTextures(currentProfile)
                    : client.getSkinProvider().getSkinTexturesSupplier(currentProfile);
        }
        SkinTextures skin = accountSkin.get();
        if (currentSession.getAccountType() != Session.AccountType.LEGACY) return skin;
        PlayerAppearance appearance = Southside.INSTANCE.getModuleManager().getModuleByClass(PlayerAppearance.class);
        if (appearance == null) return skin;
        return new SkinTextures(appearance.getMenuSkinTexture(), null, null, null, skin.model(), false);
    }
}
