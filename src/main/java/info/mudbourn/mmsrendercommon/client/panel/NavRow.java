package info.mudbourn.mmsrendercommon.client.panel;

import net.minecraft.client.gui.GuiGraphicsExtractor;

public class NavRow extends RowList.Row {
    private static final int HEIGHT = 16;

    public NavRow(NavButton button) {
        widgets.add(button);
    }

    @Override
    protected int measure(int width) {
        return HEIGHT;
    }

    @Override
    protected void paint(
        GuiGraphicsExtractor graphics,
        int mouseX,
        int mouseY,
        boolean hovered
    ) {
        widgets.getFirst().setRectangle(
            getWidth(),
            getHeight(),
            getX(),
            getY()
        );
    }
}
