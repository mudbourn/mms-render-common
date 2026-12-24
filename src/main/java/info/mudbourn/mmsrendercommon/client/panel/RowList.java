package info.mudbourn.mmsrendercommon.client.panel;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;

public class RowList extends ContainerObjectSelectionList<RowList.Row> {
    private static final int MAX_ROW_WIDTH = 400;
    private static final int LINE = 24;

    private final int margin;

    public RowList(
        Minecraft minecraft,
        int x,
        int y,
        int width,
        int height,
        int margin
    ) {
        super(
            minecraft,
            width,
            height,
            y,
            LINE
        );
        this.margin = margin;
        centerListVertically = false;
        setX(x);
    }

    public void setRows(List<? extends Row> rows, boolean keepScroll) {
        double scroll = keepScroll ? scrollAmount() : 0;
        clearEntries();
        rows.forEach(row -> addEntry(row, row.measure(getRowWidth() - 4) + 4));
        setScrollAmount(scroll);
    }

    public void refresh() {
        for (Row row : children()) {
            row.widgets.forEach(widget -> {
                if (widget instanceof Live live) {
                    live.refresh();
                }
            });
        }
    }

    @Override
    public int getRowWidth() {
        return Math.min(
            width - margin * 2,
            MAX_ROW_WIDTH
        );
    }

    @Override
    protected int scrollBarX() {
        return margin < 10 ? getRight() - scrollbarWidth() : super.scrollBarX();
    }

    public abstract static class Row extends ContainerObjectSelectionList.Entry<Row> {
        protected final List<AbstractWidget> widgets = new ArrayList<>();

        protected abstract int measure(int width);

        protected abstract void paint(
            GuiGraphicsExtractor graphics,
            int mouseX,
            int mouseY,
            boolean hovered
        );

        @Override
        public void extractContent(
            GuiGraphicsExtractor graphics,
            int mouseX,
            int mouseY,
            boolean hovered,
            float partialTick
        ) {
            paint(
                graphics,
                mouseX,
                mouseY,
                hovered
            );

            for (AbstractWidget widget : widgets) {
                widget.extractRenderState(
                    graphics,
                    mouseX,
                    mouseY,
                    partialTick
                );
            }
        }

        @Override
        public List<? extends GuiEventListener> children() {
            return widgets;
        }

        @Override
        public List<? extends NarratableEntry> narratables() {
            return widgets;
        }
    }
}
