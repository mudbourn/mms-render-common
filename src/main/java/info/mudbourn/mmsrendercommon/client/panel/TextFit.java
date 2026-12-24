package info.mudbourn.mmsrendercommon.client.panel;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;

public final class TextFit {
    private static final String ELLIPSIS = "...";

    private TextFit() {
    }

    public static void draw(
        GuiGraphicsExtractor graphics,
        Font font,
        Component text,
        int x,
        int y,
        int width,
        int color
    ) {
        if (font.width(text) <= width) {
            graphics.text(
                font,
                text,
                x,
                y,
                color
            );

            return;
        }

        FormattedText cut = FormattedText.composite(
            font.substrByWidth(
                text,
                width - font.width(ELLIPSIS)
            ),
            FormattedText.of(ELLIPSIS)
        );

        graphics.text(
            font,
            Language.getInstance().getVisualOrder(cut),
            x,
            y,
            color
        );
    }
}
