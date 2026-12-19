package com.example.guimancy;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;


/**
 * Client-side HUD additions for armor indicators and saturation.
 *
 * The saturation value is the last value received by the vanilla client from
 * the server. It is intentionally rendered as discrete hunger-point steps;
 * Guimancy does not predict or smooth the value between server updates.
 */
@EventBusSubscriber(
        modid = Guimancy.MODID,
        value = Dist.CLIENT
)
public final class GuimancyHudEvents {

    private GuimancyHudEvents() {
    }

    private static final Identifier OFFHAND_LEFT_SPRITE =
            Identifier.withDefaultNamespace("hud/hotbar_offhand_left");

    private static final Identifier OFFHAND_RIGHT_SPRITE =
            Identifier.withDefaultNamespace("hud/hotbar_offhand_right");

    private static final Identifier SATURATION_OUTLINE =
            Identifier.fromNamespaceAndPath(
                    Guimancy.MODID,
                    "textures/gui/saturation_outline.png"
            );

    private static final Identifier SATURATION_OUTLINE_HALF =
            Identifier.fromNamespaceAndPath(
                    Guimancy.MODID,
                    "textures/gui/saturation_outline_half.png"
            );

    private static final int HUD_SLOT_WIDTH = 29;
    private static final int HUD_SLOT_HEIGHT = 24;
    private static final int ITEM_OFFSET_Y = 4;
    private static final int ARMOR_SLOT_SPACING = HUD_SLOT_WIDTH - 10;


    @SubscribeEvent
    public static void onHudLayerPost(RenderGuiLayerEvent.Post event) {
        if (VanillaGuiLayers.HOTBAR.equals(event.getName())
                && Config.SHOW_ARMOR_HUD.get()) {
            renderArmorIndicators(event);
        } else if (VanillaGuiLayers.FOOD_LEVEL.equals(event.getName())
                && Config.SHOW_SATURATION_OUTLINE.get()) {
            renderSaturationIndicator(event);
        }
    }


    // --------------------------------------------------
    // ARMOR INDICATORS
    // --------------------------------------------------

    /**
     * Draws a horizontal armor row outside the offhand side of the hotbar.
     * The icons are display-only: no slots, clicks, or key bindings are added.
     * Empty armor equipment slots are not drawn at all.
     */
    private static void renderArmorIndicators(RenderGuiLayerEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;

        if (player == null || minecraft.gui.hud.isHidden()) {
            return;
        }

        ItemStack helmet = player.getItemBySlot(EquipmentSlot.HEAD);
        ItemStack chestplate = player.getItemBySlot(EquipmentSlot.CHEST);
        ItemStack leggings = player.getItemBySlot(EquipmentSlot.LEGS);
        ItemStack boots = player.getItemBySlot(EquipmentSlot.FEET);

        if (helmet.isEmpty()
                && chestplate.isEmpty()
                && leggings.isEmpty()
                && boots.isEmpty()) {
            return;
        }

        GuiGraphicsExtractor graphics = event.getGuiGraphics();
        int screenCenter = graphics.guiWidth() / 2;
        int hotbarLeft = screenCenter - 91;
        int panelY = graphics.guiHeight() - 23;

        HumanoidArm offhandArm = player.getMainArm().getOpposite();
        boolean armorColumnOnLeft = offhandArm == HumanoidArm.LEFT;

        int offhandPanelX = armorColumnOnLeft
                ? hotbarLeft - HUD_SLOT_WIDTH
                : screenCenter + 91;

        int armorPanelX = armorColumnOnLeft
                ? offhandPanelX - HUD_SLOT_WIDTH
                : offhandPanelX + HUD_SLOT_WIDTH;

        Identifier panelSprite = armorColumnOnLeft
                ? OFFHAND_LEFT_SPRITE
                : OFFHAND_RIGHT_SPRITE;

        ItemStack[] armorStacks = {
                helmet,
                chestplate,
                leggings,
                boots
        };

        // Vertical position of the entire armor row.
        // Increase to move down, decrease to move up.
        int armorRowY = panelY;

        for (int index = 0; index < armorStacks.length; index++) {
            ItemStack stack = armorStacks[index];

            if (stack.isEmpty()) {
                continue;
            }

            // Calculate horizontal position for each armor indicator.
            int slotX = armorColumnOnLeft
                    ? armorPanelX - (armorStacks.length - 1 - index) * ARMOR_SLOT_SPACING
                    : armorPanelX + index * ARMOR_SLOT_SPACING;

            int slotY = armorRowY;

            // Avoid drawing icons beyond the GUI bounds at high GUI scales.
            if (slotX < 0 || slotX + HUD_SLOT_WIDTH > graphics.guiWidth()) {
                continue;
            }

            graphics.blitSprite(
                    RenderPipelines.GUI_TEXTURED,
                    panelSprite,
                    slotX,
                    slotY,
                    HUD_SLOT_WIDTH,
                    HUD_SLOT_HEIGHT
            );

            int itemX = slotX + (armorColumnOnLeft ? 3 : 10);
            int itemY = slotY + ITEM_OFFSET_Y;

            renderHudItem(
                    graphics,
                    event.getPartialTick(),
                    minecraft,
                    player,
                    stack,
                    itemX,
                    itemY,
                    100 + index
            );
        }
    }


    /**
     * Matches the normal hotbar item pop animation and item decorations.
     */
    private static void renderHudItem(
            GuiGraphicsExtractor graphics,
            DeltaTracker partialTick,
            Minecraft minecraft,
            Player player,
            ItemStack stack,
            int x,
            int y,
            int seed
    ) {
        float pop = stack.getPopTime() - partialTick.getGameTimeDeltaPartialTick(false);
        if (pop > 0.0F) {
            float squeeze = 1.0F + pop / 5.0F;
            graphics.pose().pushMatrix();
            graphics.pose().translate(x + 8, y + 12);
            graphics.pose().scale(1.0F / squeeze, (squeeze + 1.0F) / 2.0F);
            graphics.pose().translate(-(x + 8), -(y + 12));
        }

        graphics.item(player, stack, x, y, seed);

        if (pop > 0.0F) {
            graphics.pose().popMatrix();
        }

        graphics.itemDecorations(minecraft.font, stack, x, y);
    }


    // --------------------------------------------------
    // SATURATION OUTLINE
    // --------------------------------------------------

    /**
     * Recolors the dark outline around each hunger icon covered by the
     * client's last-known saturation value. One full outline represents two
     * saturation points; one remaining point draws a half outline.
     */
    private static void renderSaturationIndicator(RenderGuiLayerEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;

        if (player == null
                || minecraft.gameMode == null
                || !minecraft.gameMode.canHurtPlayer()
                || minecraft.gui.hud.isHidden()
                || isRidingVehicleWithHealth(player)) {
            return;
        }

        int foodLevel = player.getFoodData().getFoodLevel();
        if (foodLevel <= 0) {
            return;
        }

        float saturation = player.getFoodData().getSaturationLevel();

        // Quantize to whole hunger points. This intentionally does not animate
        // or interpolate between the values sent by the server.
        int saturationPoints = Math.round(saturation);
        saturationPoints = Math.max(0, Math.min(20, Math.min(foodLevel, saturationPoints)));

        if (saturationPoints <= 0) {
            return;
        }

        GuiGraphicsExtractor graphics = event.getGuiGraphics();
        int xRight = graphics.guiWidth() / 2 + 91;

        // The vanilla food layer increments rightHeight by ten after drawing.
        // Subtract that increment to recover the exact y-coordinate it used.
        int yLineBase = graphics.guiHeight() - (minecraft.gui.hud.rightHeight - 10);

        int fullIcons = saturationPoints / 2;
        boolean hasHalfIcon = saturationPoints % 2 == 1;

        for (int icon = 0; icon < fullIcons; icon++) {
            int x = xRight - icon * 8 - 9;
            drawSaturationOutline(graphics, SATURATION_OUTLINE, x, yLineBase);
        }

        if (hasHalfIcon && fullIcons < 10) {
            int x = xRight - fullIcons * 8 - 9;
            drawSaturationOutline(graphics, SATURATION_OUTLINE_HALF, x, yLineBase);
        }
    }


    /**
     * Food icons are hidden while riding an entity that has its own health
     * bar, so the saturation outlines should be hidden in that situation too.
     */
    private static boolean isRidingVehicleWithHealth(Player player) {
        if (player.getVehicle() instanceof LivingEntity livingVehicle
                && livingVehicle.showVehicleHealth()) {
            int vehicleHearts = (int) (livingVehicle.getMaxHealth() + 0.5F) / 2;
            return Math.min(vehicleHearts, 30) != 0;
        }

        return false;
    }


    private static void drawSaturationOutline(
            GuiGraphicsExtractor graphics,
            Identifier texture,
            int x,
            int y
    ) {
        graphics.blit(
                RenderPipelines.GUI_TEXTURED,
                texture,
                x,
                y,
                0.0F,
                0.0F,
                9,
                9,
                9,
                9
        );
    }
}
