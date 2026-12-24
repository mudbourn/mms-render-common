package info.mudbourn.mmsrendercommon.client.panel;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public class LiveButton extends AbstractButton implements Live {
    private final Supplier<Component> text;
    private final Runnable action;
    private BooleanSupplier enabled = () -> true;
    private Supplier<Component> hint = () -> null;
    private Component shownHint;

    public LiveButton(int width, Supplier<Component> text, Runnable action) {
        super(
            0,
            0,
            width,
            20,
            text.get()
        );
        this.text = text;
        this.action = action;
    }

    public static LiveButton toggle(int width, BooleanSupplier value, Consumer<Boolean> onChange) {
        return new LiveButton(
            width,
            () -> value.getAsBoolean() ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF,
            () -> onChange.accept(!value.getAsBoolean())
        );
    }

    public LiveButton enabledWhen(BooleanSupplier condition) {
        enabled = condition;
        refresh();

        return this;
    }

    public LiveButton hint(Supplier<Component> supplier) {
        hint = supplier;
        refresh();

        return this;
    }

    @Override
    public void refresh() {
        setMessage(text.get());
        active = enabled.getAsBoolean();

        Component next = hint.get();

        if (next == null ? shownHint != null : !next.equals(shownHint)) {
            shownHint = next;
            setTooltip(next == null ? null : Tooltip.create(next));
        }
    }

    @Override
    public void onPress(InputWithModifiers input) {
        action.run();
        refresh();
    }

    @Override
    protected void extractContents(
        GuiGraphicsExtractor graphics,
        int mouseX,
        int mouseY,
        float partialTick
    ) {
        extractDefaultSprite(graphics);
        extractDefaultLabel(graphics.textRendererForWidget(
            this,
            GuiGraphicsExtractor.HoveredTextEffects.NONE
        ));
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
