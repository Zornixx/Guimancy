package com.example.guimancy;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

public class ScaledTextButton extends Button {

    // Change this value to adjust the text size of every button.
    public static final float DEFAULT_TEXT_SCALE = 0.5f;

    private final float textScale;

    public ScaledTextButton(
            int x,
            int y,
            int width,
            int height,
            Component message,
            Button.OnPress onPress,
            float textScale
    ) {

        super(
                x,
                y,
                width,
                height,
                message,
                onPress,
                DEFAULT_NARRATION
        );

        if (textScale <= 0.0f) {
            throw new IllegalArgumentException(
                    "Text scale must be greater than zero."
            );
        }

        this.textScale = textScale;
    }


    @Override
    protected void extractContents(
            GuiGraphicsExtractor graphics,
            int mouseX,
            int mouseY,
            float partialTick
    ) {
        extractDefaultSprite(graphics);
        float centerX = getX() + getWidth() / 2.0f;
        float centerY = getY() + getHeight() / 2.0f;

        graphics.pose().pushMatrix();

        graphics.pose().translate(centerX, centerY);
        graphics.pose().scale(textScale, textScale);

        graphics.centeredText(
                Minecraft.getInstance().font,
                getMessage(),
                0,
                -4,
                getLabelTextColor()
        );

        graphics.pose().popMatrix();
    }
}