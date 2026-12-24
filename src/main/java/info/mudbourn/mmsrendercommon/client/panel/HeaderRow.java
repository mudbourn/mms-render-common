package info.mudbourn.mmsrendercommon.client.panel;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

public class HeaderRow extends RowList.Row {
    private static final int TEXT = 0xFFFFD75E;
    private static final int LINE = 0x40FFFFFF;

    private final Component title;

    public HeaderRow(Component title) {
        this.title = title;
    }

    @Override
    protected int measure(int width) {
        return 14;
    }

    @Override
    protected void paint(
        GuiGraphicsExtractor graphics,
        int mouseX,
        int mouseY,
        boolean hovered
    ) {
        TextFit.draw(
            graphics,
            Minecraft.getInstance().font,
            title,
            getContentX(),
            getContentY() + 3,
            getContentWidth(),
            TEXT
        );
        graphics.fill(
            getContentX(),
            getContentBottom() - 1,
            getContentRight(),
            getContentBottom(),
            LINE
        );
    }
}
