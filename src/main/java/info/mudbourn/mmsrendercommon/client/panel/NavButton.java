package info.mudbourn.mmsrendercommon.client.panel;

import java.util.function.BooleanSupplier;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;

public class NavButton extends AbstractButton {
    private static final int SELECTED = 0x50FFFFFF;
    private static final int HOVERED = 0x28FFFFFF;
    private static final int ACCENT = 0xFFFFD75E;
    private static final int TEXT = 0xFFFFFFFF;
    private static final int MUTED = 0xFFB8B8B8;

    private final BooleanSupplier selected;
    private final Runnable action;
    private final boolean underline;

    public NavButton(Component label, int width, boolean underline, BooleanSupplier selected, Runnable action) {
        super(
            0,
            0,
            width,
            20,
            label
        );
        this.underline = underline;
        this.selected = selected;
        this.action = action;
    }

    @Override
    public void onPress(InputWithModifiers input) {
        action.run();
    }

    @Override
    protected void extractContents(
        GuiGraphicsExtractor graphics,
        int mouseX,
        int mouseY,
        float partialTick
    ) {
        boolean current = selected.getAsBoolean();
        int x = getX();
        int y = getY();

        if (current || isHoveredOrFocused()) {
            graphics.fill(
                x,
                y,
                getRight(),
                getBottom(),
                current ? SELECTED : HOVERED
            );
        }

        if (current && underline) {
            graphics.fill(
                x,
                getBottom() - 2,
                getRight(),
                getBottom(),
                ACCENT
            );
        } else if (current) {
            graphics.fill(
                x,
                y,
                x + 2,
                getBottom(),
                ACCENT
            );
        }

        TextFit.draw(
            graphics,
            Minecraft.getInstance().font,
            getMessage(),
            x + 6,
            y + (height - 8) / 2,
            width - 10,
            current || isHoveredOrFocused() ? TEXT : MUTED
        );
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
