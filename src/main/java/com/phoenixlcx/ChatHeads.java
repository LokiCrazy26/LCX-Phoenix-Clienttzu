package com.phoenixlcx;

import com.mojang.authlib.GameProfile;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.objects.PlayerSprite;
import net.minecraft.world.item.component.ResolvableProfile;

// Vanilla'nın metin içi oyuncu kafası özelliğini kullanır
public class ChatHeads {
    static void init() {
        ClientReceiveMessageEvents.ALLOW_CHAT.register((message, signed, sender, params, time) -> {
            if (sender == null || !Config.on("heads", true)) return true;
            Minecraft.getInstance().gui.getChat().addMessage(withHead(sender, message));
            return false;
        });
        // Sohbeti sistem mesajı olarak gönderen sunucular
        ClientReceiveMessageEvents.MODIFY_GAME.register((message, overlay) -> {
            var connection = Minecraft.getInstance().getConnection();
            if (overlay || connection == null || !Config.on("heads", true)) return message;
            String text = message.getString();
            String start = text.substring(0, Math.min(48, text.length()));
            for (var info : connection.getOnlinePlayers()) {
                String name = info.getProfile().name();
                if (start.matches("(?s).*(?<![A-Za-z0-9_])" + java.util.regex.Pattern.quote(name)
                        + "(?![A-Za-z0-9_]).*")) return withHead(info.getProfile(), message);
            }
            return message;
        });
    }

    private static Component withHead(GameProfile profile, Component message) {
        return Component.empty()
                .append(Component.object(new PlayerSprite(ResolvableProfile.createResolved(profile), true)))
                .append(" ").append(message);
    }
}
