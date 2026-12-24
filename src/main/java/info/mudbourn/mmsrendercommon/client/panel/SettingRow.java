package info.mudbourn.mmsrendercommon.client.panel;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

public class SettingRow extends RowList.Row {
    private static final int CONTROL_HEIGHT = 20;
    private static final int LINE_HEIGHT = 10;
    private static final int SPACING = 4;
    private static final int LABEL_GAP = 8;
    private static final int MIN_LABEL_WIDTH = 72;
    private static final int LABEL = 0xFFFFFFFF;
    private static final int DETAIL = 0xFFA0A0A0;

    private final Component label;
    private final Component detail;
    private final Component tooltip;
    private List<FormattedCharSequence> labelLines = List.of();
    private List<FormattedCharSequence> detailLines = List.of();
    private int labelWidth;
    private boolean stacked;

    public SettingRow(Component label, Component detail, Component tooltip, AbstractWidget... controls) {
        this.label = label;
        this.detail = detail;
        this.tooltip = tooltip;
        widgets.addAll(List.of(controls));
    }

    @Override
    protected int measure(int width) {
        Font font = Minecraft.getInstance().font;
        labelWidth = width - controlsWidth() - LABEL_GAP;
        stacked = !widgets.isEmpty() && labelWidth < MIN_LABEL_WIDTH;

        if (stacked) {
            labelWidth = width;
        }

        labelLines = font.split(
            label,
            labelWidth
        );
        detailLines = detail == null ? List.of() : font.split(
            detail,
            labelWidth
        );

        return stacked
            ? textHeight() + CONTROL_HEIGHT + 2
            : Math.max(
                widgets.isEmpty() ? 0 : CONTROL_HEIGHT,
                textHeight()
            );
    }

    @Override
    protected void paint(
        GuiGraphicsExtractor graphics,
        int mouseX,
        int mouseY,
        boolean hovered
    ) {
        Minecraft minecraft = Minecraft.getInstance();
        int x = getContentX();
        int top = getContentY() + (stacked ? 0 : (getContentHeight() - textHeight()) / 2);
        int y = top + 1;

        for (FormattedCharSequence line : labelLines) {
            graphics.text(
                minecraft.font,
                line,
                x,
                y,
                LABEL
            );
            y += LINE_HEIGHT;
        }

        for (FormattedCharSequence line : detailLines) {
            graphics.text(
                minecraft.font,
                line,
                x,
                y,
                DETAIL
            );
            y += LINE_HEIGHT;
        }

        layoutControls();

        if (tooltip != null && hovered && mouseX < x + labelWidth && mouseY >= top && mouseY < y) {
            graphics.setTooltipForNextFrame(
                Tooltip.splitTooltip(
                    minecraft,
                    tooltip
                ),
                mouseX,
                mouseY
            );
        }
    }

    private void layoutControls() {
        int right = getContentRight();
        int y = stacked ? getContentBottom() - CONTROL_HEIGHT : getContentY() + (getContentHeight() - CONTROL_HEIGHT) / 2;

        for (int index = widgets.size() - 1; index >= 0; index--) {
            AbstractWidget widget = widgets.get(index);
            widget.setX(right - widget.getWidth());
            widget.setY(y);
            right -= widget.getWidth() + SPACING;
        }
    }

    private int controlsWidth() {
        return widgets.stream()
            .mapToInt(widget -> widget.getWidth() + SPACING)
            .sum();
    }

    private int textHeight() {
        return (labelLines.size() + detailLines.size()) * LINE_HEIGHT;
    }
}
