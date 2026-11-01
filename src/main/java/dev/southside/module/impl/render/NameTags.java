package dev.southside.module.impl.render;

import cc.polyfrost.oneconfig.config.options.impl.Dropdown;
import cc.polyfrost.oneconfig.config.options.impl.Slider;
import cc.polyfrost.oneconfig.config.options.impl.Switch;
import cc.polyfrost.oneconfig.renderer.NanoVGHelper;
import cc.polyfrost.oneconfig.renderer.font.Fonts;
import cc.polyfrost.oneconfig.renderer.scissor.Scissor;
import cc.polyfrost.oneconfig.renderer.scissor.ScissorHelper;
import dev.southside.Southside;
import dev.southside.event.events.Render2DEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.impl.misc.AntiBot;
import dev.southside.module.impl.misc.GodItemDetector;
import dev.southside.module.impl.misc.HackerDetector;
import dev.southside.module.impl.misc.MurderFinder;
import dev.southside.module.impl.misc.Teams;
import dev.southside.orbit.EventHandler;
import dev.southside.player.FakePlayerEntity;
import dev.southside.player.FriendManager;
import dev.southside.render.nanovg.NanoVgPainter;
import dev.southside.utils.combat.TargetFilter;
import dev.southside.utils.render.WorldToScreen;
import java.awt.Color;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import wtf.southside.OnlineUser;
import wtf.southside.UserUUIDList;

public class NameTags extends Module {
   private static final Color PANEL_BACKGROUND = new Color(34, 35, 38, 191);
   private static final Color SUMMER_BACKGROUND = new Color(0, 0, 0, 76);
   private static final float PANEL_TOP = -62.5F;
   private static final float PANEL_HEIGHT = 52.5F;
   private static final float CORNER_RADIUS = 7.5F;

   public final Dropdown style = new Dropdown("Style", new String[]{"Classic", "Summer", "Retro", "Simple"}, "Choose nametag style", 2, 0);
   public final Switch distanceScale = new Switch("Distance Scale", false);
   public final Switch showGodItem = new Switch("Show GodItem", true);
   public final Switch showMurder = new Switch("Show Murder", true);
   public final Switch hideVanillaName = new Switch("Hide Vanilla Name", true);
   public final Switch hideMe = new Switch("Hide Me", true);
   public final Switch customScale = new Switch("Custom Scale", false);
   public final Switch backgroundGlow = new Switch("Background Glow", false);
   public final Switch displayIRC = new Switch("Display IRC", true);
   public final Slider scale = new Slider("Scale", 1.0F, 0.1F, 10.0F, 0.1F);

   public NameTags() {
      super(Category.Render, "NameTags", "视奸。。。");
   }

   @Override
   public void initPostRunnable() {
      super.initPostRunnable();
      hideIf(customScale.getLabel(), distanceScale::getValue);
      hideIf(scale.getLabel(), () -> !customScale.getValue() || distanceScale.getValue());
   }

   @EventHandler
   public void onRender(Render2DEvent event) {
      if (mc.world == null) {
         return;
      }
      for (Entity entity : mc.world.getEntities()) {
         if (entity instanceof LivingEntity living && isDisplayedType(entity)) {
            renderEntity(living, event.getTickDelta());
         }
      }
   }

   private static boolean isDisplayedType(Entity entity) {
      return !(entity instanceof FakePlayerEntity) && TargetFilter.isTargetTypeEnabled(entity);
   }

   private void renderEntity(LivingEntity entity, float tickDelta) {
      if (entity == mc.player && (hideMe.getValue() || mc.options.getPerspective().isFirstPerson())) {
         return;
      }

      String name = entity.getDisplayName().getString();
      OnlineUser ircUser = null;
      boolean friend = false;
      boolean teammate = false;
      if (entity instanceof PlayerEntity player) {
         if (displayIRC.getValue()) {
            String uuid = player.getUuid().toString();
            for (OnlineUser onlineUser : UserUUIDList.onlineUsers) {
               if (onlineUser.getUuids().contains(uuid)) {
                  ircUser = onlineUser;
               }
            }
         }
         if (player.getGameProfile() != null) {
            name = player.getGameProfile().getName();
            FriendManager friends = Southside.INSTANCE.getFriendManager();
            friend = friends != null && friends.friends.contains(name);
         }
         teammate = isDisplayedType(player) && Teams.isTeammate(player);
      }
      boolean bot = AntiBot.isBot(entity);
      boolean hacker = Southside.INSTANCE.getModuleManager().getModuleByClass(HackerDetector.class).isFlaggedHacker(entity);

      Vec3d position = entity.getLerpedPos(tickDelta);
      double halfWidth = (entity.getWidth() + 0.2) / 2.0;
      double height = entity.getHeight() + (entity.isSneaking() ? -0.3 : 0.2) + 0.05;
      Vec2f screenPosition = WorldToScreen.getBoxScreenCenter(position.x, position.y, position.z, halfWidth, height);
      if (screenPosition == null) {
         return;
      }

      name = addGodItemTags(entity, name);
      if (showMurder.getValue() && MurderFinder.isMurderer(entity)) {
         name = prependTag(name, "Murder", Formatting.DARK_RED);
      }
      if (teammate) {
         name = prependTag(name, "Team", Formatting.GREEN);
      }
      if (friend) {
         name = prependTag(name, "Friend", Formatting.GREEN);
      }
      if (bot) {
         name = prependTag(name, "Bot", Formatting.RED);
      }
      if (hacker) {
         name = prependTag(name, "Hacker", Formatting.DARK_RED);
      }
      if (ircUser != null) {
         String ircName = Formatting.AQUA + "(" + ircUser.getUsername() + ")";
         name = NameProtect.isIrcProtectionActive() ? ircName : ircName + Formatting.RESET + name;
      }

      String displayName = name;
      NanoVGHelper.INSTANCE.setupAndDraw(true,
         context -> drawNameTag(context, entity, tickDelta, screenPosition, displayName));
   }

   private String addGodItemTags(LivingEntity entity, String name) {
      GodItemDetector detector = GodItemDetector.getInstance();
      if (!showGodItem.getValue() || detector == null || !detector.isEnabled()) {
         return name;
      }
      GodItemDetector.GodItemTagMode mode = GodItemDetector.GodItemTagMode.values()[detector.godItemTags.getValue()];
      if (mode != GodItemDetector.GodItemTagMode.BOTH && mode != GodItemDetector.GodItemTagMode.NAMETAG) {
         return name;
      }
      if (GodItemDetector.godAxeEntities.contains(entity)) {
         name = prependTag(name, "GodAxe", Formatting.GOLD);
      }
      if (GodItemDetector.endCrystalEntities.contains(entity)) {
         name = prependTag(name, "Crystal", Formatting.DARK_PURPLE);
      }
      if (GodItemDetector.godAppleEntities.contains(entity)) {
         name = prependTag(name, "GApple", Formatting.LIGHT_PURPLE);
      }
      if (GodItemDetector.maceEntities.contains(entity)) {
         name = prependTag(name, "Mace", Formatting.YELLOW);
      }
      return name;
   }

   private static String prependTag(String name, String tag, Formatting color) {
      return color + "[" + tag + "] " + Formatting.RESET + name;
   }

   private void drawNameTag(long context, LivingEntity entity, float tickDelta, Vec2f position, String name) {
      double distance = mc.gameRenderer.getCamera().getPos().distanceTo(entity.getLerpedPos(tickDelta));
      double renderScale = customScale.getValue() ? scale.getDouble()
         : distanceScale.getValue() ? MathHelper.clamp(1.0 - distance * 0.01, 0.5, 2.147483647E9) : 1.0;
      NanoVgPainter.scale(position.x, position.y, (float)renderScale);
      try {
         NanoVGHelper.INSTANCE.translate(context, position.x, position.y);
         switch (style.getMode()) {
            case "Classic" -> drawHealthPanel(context, entity, name, false);
            case "Retro" -> drawHealthPanel(context, entity, name, true);
            case "Summer" -> drawCompactPanel(context, entity, name, distance, true);
            case "Simple" -> drawCompactPanel(context, entity, name, distance, false);
         }
      } finally {
         NanoVgPainter.restore();
      }
   }

   private void drawHealthPanel(long context, LivingEntity entity, String name, boolean retro) {
      NanoVGHelper renderer = NanoVGHelper.INSTANCE;
      ScissorHelper scissors = ScissorHelper.INSTANCE;
      String health = String.format("Health: %.1f / %.1f", entity.getHealth(), entity.getMaxHealth());
      float width = retro ? Math.max(renderer.getTextWidth(context, name, 18.0F, Fonts.SEMIBOLD),
         renderer.getTextWidth(context, health, 12.0F, Fonts.REGULAR)) + 18.0F : 197.5F;
      float left = -width / 2.0F;
      float healthWidth = width * healthRatio(entity);
      float lineHeight = renderer.getTextHeight(context, 12.0F, Fonts.REGULAR);
      float textY = PANEL_TOP + (((retro ? 60.0F : 52.5F) - 30.0F) / 2.0F + lineHeight / 2.0F);
      if (backgroundGlow.getValue()) {
         renderer.drawDropShadow(context, left, PANEL_TOP, width, PANEL_HEIGHT,
            10.0F, 0.0F, CORNER_RADIUS, PANEL_BACKGROUND);
      }

      if (retro) {
         Scissor emptyPart = scissors.scissor(context, left + healthWidth, PANEL_TOP, width - healthWidth, PANEL_HEIGHT);
         try {
            drawRetroSection(context, left, width, textY, lineHeight, name, health, PANEL_BACKGROUND.getRGB(), Color.WHITE.getRGB());
         } finally {
            scissors.resetScissor(context, emptyPart);
         }
         Scissor filledPart = scissors.scissor(context, left, PANEL_TOP, healthWidth, PANEL_HEIGHT);
         try {
            drawRetroSection(context, left, width, textY, lineHeight, name, health, 0x7FFFFFFF, Color.BLACK.getRGB());
         } finally {
            scissors.resetScissor(context, filledPart);
         }
      } else {
         renderer.drawRoundedRect(context, left, PANEL_TOP, width, PANEL_HEIGHT, PANEL_BACKGROUND.getRGB(), CORNER_RADIUS);
         Scissor healthBar = scissors.scissor(context, left, -14.0F, healthWidth, 4.0F);
         try {
            renderer.drawRoundedRectVaried(context, left, PANEL_TOP, width, PANEL_HEIGHT,
               Color.WHITE.getRGB(), 0.0F, 0.0F, CORNER_RADIUS, CORNER_RADIUS);
         } finally {
            scissors.resetScissor(context, healthBar);
         }
         renderer.drawTextWithFormatting(context, name, left + 9.0F, textY, Color.WHITE.getRGB(), 13.0F, Fonts.SEMIBOLD);
         renderer.drawTextWithFormatting(context, health, left + 9.0F, textY + lineHeight + 4.5F, Color.WHITE.getRGB(), 8.0F, Fonts.REGULAR);
      }
   }

   private static void drawRetroSection(long context, float left, float width, float textY, float lineHeight,
                                       String name, String health, int backgroundColor, int textColor) {
      NanoVGHelper renderer = NanoVGHelper.INSTANCE;
      renderer.drawRoundedRect(context, left, PANEL_TOP, width, PANEL_HEIGHT, backgroundColor, CORNER_RADIUS);
      renderer.drawTextWithFormatting(context, name, left + 9.0F, textY, textColor, 18.0F, Fonts.SEMIBOLD);
      renderer.drawTextWithFormatting(context, health, left + 9.0F, textY + lineHeight + 4.5F, textColor, 12.0F, Fonts.REGULAR);
   }

   private void drawCompactPanel(long context, LivingEntity entity, String name, double distance, boolean summer) {
      NanoVGHelper renderer = NanoVGHelper.INSTANCE;
      String health = " " + (int)entity.getHealth() + "HP";
      String range = " " + String.format("%.1f", distance) + "m";
      float lineHeight = renderer.getTextHeight(context, 13.0F, Fonts.SEMIBOLD);
      float nameWidth = renderer.getTextWidth(context, name, 13.0F, Fonts.SEMIBOLD);
      float healthWidth = renderer.getTextWidth(context, health, 13.0F, Fonts.SEMIBOLD);
      float rangeWidth = renderer.getTextWidth(context, range, 13.0F, Fonts.SEMIBOLD);
      float width = nameWidth + healthWidth + rangeWidth + 20.0F;
      float height = lineHeight + 20.0F;
      float left = -width / 2.0F;
      float top = -height / 2.0F;
      if (summer) {
         if (backgroundGlow.getValue()) {
            renderer.drawDropShadow(context, left, top, width, height, 10.0F, 0.0F, CORNER_RADIUS, SUMMER_BACKGROUND);
         }
         renderer.drawRoundedRect(context, left, top, width, height, SUMMER_BACKGROUND.getRGB(), CORNER_RADIUS);
      } else {
         renderer.drawRect(context, left, top, width, height, 0xB4000000);
      }
      float textY = top + 10.0F + lineHeight / 2.0F;
      float textX = left + 10.0F;
      renderer.drawTextWithFormatting(context, name, textX, textY, Color.WHITE.getRGB(), 13.0F, Fonts.SEMIBOLD);
      textX += nameWidth;
      renderer.drawTextWithFormatting(context, health, textX, textY, Color.WHITE.getRGB(), 13.0F, Fonts.SEMIBOLD);
      textX += healthWidth;
      renderer.drawTextWithFormatting(context, range, textX, textY, summer ? 0xFF808080 : 0xFFB4B4B4, 13.0F, Fonts.SEMIBOLD);
      if (!summer) {
         renderer.drawRect(context, left, top + height, width, 2.0F, 0x1EFFFFFF);
         renderer.drawRect(context, left, top + height, width * healthRatio(entity), 2.0F, 0xDCFFFFFF);
      }
   }

   private static float healthRatio(LivingEntity entity) {
      return MathHelper.clamp(entity.getHealth() / entity.getMaxHealth(), 0.0F, 1.0F);
   }
}
