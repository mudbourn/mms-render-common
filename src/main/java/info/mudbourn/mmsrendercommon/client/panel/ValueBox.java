package info.mudbourn.mmsrendercommon.client.panel;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

public class ValueBox extends EditBox implements Live {
    private static final int ERROR = 0xFFFF5555;
    private static final int NORMAL = 0xFFE0E0E0;

    private final Supplier<String> current;
    private final Predicate<String> valid;
    private final Consumer<String> submit;
    private final BooleanSupplier editable;
    private String base;

    public ValueBox(
        int width,
        Component label,
        int maxLength,
        Supplier<String> current,
        Predicate<String> valid,
        BooleanSupplier editable,
        Consumer<String> submit
    ) {
        super(
            Minecraft.getInstance().font,
            0,
            0,
            width,
            20,
            label
        );
        this.current = current;
        this.valid = valid;
        this.editable = editable;
        this.submit = submit;
        base = current.get();
        setMaxLength(maxLength);
        setValue(base);
        moveCursorToStart(false);
        setResponder(this::recolor);
        refresh();
    }

    public boolean canSubmit() {
        return editable.getAsBoolean() && !getValue().equals(base) && valid.test(getValue());
    }

    public void submit() {
        if (!canSubmit()) {
            return;
        }

        submit.accept(getValue());
        base = current.get();
        setValue(base);
    }

    @Override
    public void refresh() {
        setEditable(editable.getAsBoolean());

        String next = current.get();

        if (next.equals(base)) {
            return;
        }

        boolean untouched = getValue().equals(base);
        base = next;

        if (untouched) {
            setValue(next);
        }
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.isConfirmation() && isFocused()) {
            submit();

            return true;
        }

        return super.keyPressed(event);
    }

    private void recolor(String text) {
        setTextColor(text.equals(base) || valid.test(text) ? NORMAL : ERROR);
    }
}
