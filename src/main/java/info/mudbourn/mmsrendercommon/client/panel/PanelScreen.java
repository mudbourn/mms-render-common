package info.mudbourn.mmsrendercommon.client.panel;

import java.util.List;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public abstract class PanelScreen extends Screen {
    protected static final int GAP = 4;
    protected static final int BAR_HEIGHT = 28;

    private static final int LIST_MARGIN = 14;
    private static final int MAX_BUTTON_WIDTH = 150;

    protected final Screen parent;
    private RowList rows;
    private RowList sidebar;
    private Dropdown<?> popup;
    private String query = "";

    protected PanelScreen(Component title, Screen parent) {
        super(title);
        this.parent = parent;
    }

    protected abstract int buildHeader();

    protected abstract List<NavRow> navigation();

    protected abstract List<RowList.Row> content();

    protected abstract List<AbstractWidget> footer();

    protected final String query() {
        return query.strip().toLowerCase();
    }

    protected final void clearQuery() {
        query = "";
    }

    protected final EditBox addSearch(int x, int y, int width) {
        EditBox search = new EditBox(
            font,
            x,
            y,
            width,
            20,
            Component.translatable("mms_render_common.panel.search")
        );
        search.setHint(Component.translatable("mms_render_common.panel.search"));
        search.setValue(query);
        search.setResponder(text -> {
            query = text;
            showRows(false);
        });

        return addRenderableWidget(search);
    }

    protected final void addBar(List<? extends AbstractWidget> widgets, int x, int y, int width, int maxWidth) {
        if (widgets.isEmpty()) {
            return;
        }

        int each = Math.min(
            maxWidth,
            (width - GAP * (widgets.size() - 1)) / widgets.size()
        );
        int left = x + (width - each * widgets.size() - GAP * (widgets.size() - 1)) / 2;

        for (AbstractWidget widget : widgets) {
            widget.setWidth(each);
            widget.setPosition(
                left,
                y
            );
            addRenderableWidget(widget);
            left += each + GAP;
        }
    }

    protected final void showRows(boolean keepScroll) {
        rows.setRows(
            content(),
            keepScroll
        );
        rows.refresh();
    }

    final void openPopup(Dropdown<?> dropdown) {
        popup = dropdown;
    }

    final void closePopup() {
        popup = null;
    }

    @Override
    protected void init() {
        popup = null;

        int top = buildHeader();
        int height = this.height - BAR_HEIGHT - top;
        List<NavRow> navigation = navigation();
        int sidebarWidth = navigation.isEmpty() ? 0 : Mth.clamp(
            width / 4,
            84,
            140
        );
        double sidebarScroll = sidebar == null ? 0 : sidebar.scrollAmount();
        double rowScroll = rows == null ? 0 : rows.scrollAmount();
        sidebar = null;

        if (!navigation.isEmpty()) {
            sidebar = addRenderableWidget(new RowList(
                minecraft,
                0,
                top,
                sidebarWidth,
                height,
                2
            ));
            sidebar.setRows(
                navigation,
                false
            );
            sidebar.setScrollAmount(sidebarScroll);
        }

        rows = addRenderableWidget(new RowList(
            minecraft,
            sidebarWidth,
            top,
            width - sidebarWidth,
            height,
            LIST_MARGIN
        ));
        showRows(false);
        rows.setScrollAmount(rowScroll);

        addBar(
            footer(),
            GAP,
            this.height - 24,
            width - GAP * 2,
            MAX_BUTTON_WIDTH
        );
    }

    @Override
    public void tick() {
        super.tick();
        rows.refresh();

        for (GuiEventListener child : children()) {
            if (child instanceof Live live) {
                live.refresh();
            }
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        if (popup == null) {
            super.extractRenderState(
                graphics,
                mouseX,
                mouseY,
                partialTick
            );

            return;
        }

        super.extractRenderState(
            graphics,
            -1,
            -1,
            partialTick
        );
        graphics.nextStratum();
        popup.extractPopup(
            graphics,
            mouseX,
            mouseY
        );
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (popup == null) {
            return super.mouseClicked(
                event,
                doubleClick
            );
        }

        popup.clickPopup(
            event.x(),
            event.y()
        );

        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (popup == null) {
            return super.mouseScrolled(
                mouseX,
                mouseY,
                scrollX,
                scrollY
            );
        }

        popup.scrollPopup(scrollY);

        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (popup == null) {
            return super.keyPressed(event);
        }

        popup.keyPopup(event);

        return true;
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        return popup != null || super.charTyped(event);
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }
}
