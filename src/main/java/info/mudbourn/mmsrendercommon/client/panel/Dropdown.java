package info.mudbourn.mmsrendercommon.client.panel;

import java.util.List;
import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class Dropdown<T> extends AbstractButton implements Live {
    private static final Identifier ARROW = Identifier.fromNamespaceAndPath(
        "mms_render_common",
        "dropdown_arrow"
    );
    private static final int OPTION_HEIGHT = 14;
    private static final int ARROW_SPACE = 14;
    private static final int MARGIN = 4;
    private static final int BORDER = 0xFFA0A0A0;
    private static final int BACKGROUND = 0xFF101010;
    private static final int HIGHLIGHT = 0xFF3A3A3A;
    private static final int CURRENT = 0xFFFFD75E;
    private static final int TEXT = 0xFFFFFFFF;
    private static final int DISABLED = 0xFFA0A0A0;

    private final PanelScreen screen;
    private final Supplier<List<T>> options;
    private final Supplier<T> current;
    private final Function<T, Component> label;
    private final Consumer<T> onSelect;
    private BooleanSupplier enabled = () -> true;
    private List<T> shown = List.of();
    private int popupX;
    private int popupY;
    private int popupWidth;
    private int visibleRows;
    private int scroll;
    private int highlighted;

    public Dropdown(
        PanelScreen screen,
        int width,
        Supplier<List<T>> options,
        Supplier<T> current,
        Function<T, Component> label,
        Consumer<T> onSelect
    ) {
        super(
            0,
            0,
            width,
            20,
            Component.empty()
        );
        this.screen = screen;
        this.options = options;
        this.current = current;
        this.label = label;
        this.onSelect = onSelect;
        refresh();
    }

    public Dropdown<T> enabledWhen(BooleanSupplier condition) {
        enabled = condition;
        refresh();

        return this;
    }

    public Dropdown<T> hint(Component text) {
        setTooltip(Tooltip.create(text));

        return this;
    }

    @Override
    public void refresh() {
        setMessage(label.apply(current.get()));
        active = enabled.getAsBoolean();
    }

    @Override
    public void onPress(InputWithModifiers input) {
        shown = options.get();

        if (shown.isEmpty()) {
            return;
        }

        Font font = Minecraft.getInstance().font;
        int widest = shown.stream()
            .mapToInt(option -> font.width(label.apply(option)))
            .max()
            .orElse(0);
        popupWidth = Mth.clamp(
            widest + 16,
            width,
            Math.max(
                width,
                screen.width - MARGIN * 2
            )
        );

        int below = screen.height - MARGIN - getBottom();
        int above = getY() - MARGIN;
        int wanted = shown.size() * OPTION_HEIGHT + 2;
        boolean opensDown = below >= wanted || below >= above;
        visibleRows = Mth.clamp(
            ((opensDown ? below : above) - 2) / OPTION_HEIGHT,
            1,
            shown.size()
        );

        int popupHeight = visibleRows * OPTION_HEIGHT + 2;
        popupX = Mth.clamp(
            getRight() - popupWidth,
            MARGIN,
            Math.max(
                MARGIN,
                screen.width - MARGIN - popupWidth
            )
        );
        popupY = opensDown ? getBottom() : getY() - popupHeight;
        highlighted = Math.max(
            0,
            indexOfCurrent()
        );
        scroll = 0;
        revealHighlighted();
        screen.openPopup(this);
    }

    void extractPopup(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        Font font = Minecraft.getInstance().font;
        int bottom = popupY + visibleRows * OPTION_HEIGHT + 2;
        int hovered = optionAt(
            mouseX,
            mouseY
        );
        int selected = indexOfCurrent();

        graphics.fill(
            popupX,
            popupY,
            popupX + popupWidth,
            bottom,
            BORDER
        );
        graphics.fill(
            popupX + 1,
            popupY + 1,
            popupX + popupWidth - 1,
            bottom - 1,
            BACKGROUND
        );

        for (int row = 0; row < visibleRows; row++) {
            int index = scroll + row;
            int y = popupY + 1 + row * OPTION_HEIGHT;

            if (index == hovered || hovered < 0 && index == highlighted) {
                graphics.fill(
                    popupX + 1,
                    y,
                    popupX + popupWidth - 1,
                    y + OPTION_HEIGHT,
                    HIGHLIGHT
                );
            }

            TextFit.draw(
                graphics,
                font,
                label.apply(shown.get(index)),
                popupX + 5,
                y + 3,
                popupWidth - 12,
                index == selected ? CURRENT : TEXT
            );
        }

        if (shown.size() > visibleRows) {
            int track = visibleRows * OPTION_HEIGHT;
            int thumb = Math.max(
                8,
                track * visibleRows / shown.size()
            );
            int top = popupY + 1 + (track - thumb) * scroll / (shown.size() - visibleRows);

            graphics.fill(
                popupX + popupWidth - 4,
                top,
                popupX + popupWidth - 1,
                top + thumb,
                BORDER
            );
        }
    }

    void clickPopup(double mouseX, double mouseY) {
        int index = optionAt(
            mouseX,
            mouseY
        );
        screen.closePopup();

        if (index >= 0) {
            choose(index);
        }
    }

    void scrollPopup(double amount) {
        scroll = Mth.clamp(
            scroll - (int) Math.signum(amount),
            0,
            shown.size() - visibleRows
        );
    }

    void keyPopup(KeyEvent event) {
        if (event.isEscape() || event.isCycleFocus()) {
            screen.closePopup();
        } else if (event.isSelection()) {
            screen.closePopup();
            choose(highlighted);
        } else if (event.isUp() || event.isDown()) {
            highlighted = Math.floorMod(
                highlighted + (event.isDown() ? 1 : -1),
                shown.size()
            );
            revealHighlighted();
        }
    }

    @Override
    protected void extractContents(
        GuiGraphicsExtractor graphics,
        int mouseX,
        int mouseY,
        float partialTick
    ) {
        extractDefaultSprite(graphics);
        TextFit.draw(
            graphics,
            Minecraft.getInstance().font,
            getMessage(),
            getX() + 6,
            getY() + (height - 8) / 2,
            width - 8 - ARROW_SPACE,
            active ? TEXT : DISABLED
        );
        graphics.blitSprite(
            RenderPipelines.GUI_TEXTURED,
            ARROW,
            getRight() - ARROW_SPACE,
            getY() + (height - 5) / 2,
            9,
            5
        );
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }

    private void choose(int index) {
        onSelect.accept(shown.get(index));
        refresh();
    }

    private int indexOfCurrent() {
        T value = current.get();

        for (int index = 0; index < shown.size(); index++) {
            if (Objects.equals(
                shown.get(index),
                value
            )) {
                return index;
            }
        }

        return -1;
    }

    private int optionAt(double mouseX, double mouseY) {
        if (mouseX < popupX || mouseX >= popupX + popupWidth || mouseY < popupY + 1) {
            return -1;
        }

        int row = (int) (mouseY - popupY - 1) / OPTION_HEIGHT;

        return row < visibleRows ? scroll + row : -1;
    }

    private void revealHighlighted() {
        if (highlighted < scroll) {
            scroll = highlighted;
        } else if (highlighted >= scroll + visibleRows) {
            scroll = highlighted - visibleRows + 1;
        }
    }
}
