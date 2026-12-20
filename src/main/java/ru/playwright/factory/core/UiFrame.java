package ru.playwright.factory.core;
import ru.playwright.factory.annotation.Frame;

import com.microsoft.playwright.FrameLocator;

/**
 * Обёртка над Playwright {@link FrameLocator}, добавляющая человекочитаемое
 * название фрейма.
 *
 * <p>Создаётся фабрикой из аннотации {@link Frame}. Локаторы внутри фрейма
 * резолвятся от {@link #getFrameLocator()}.
 */
public class UiFrame {

    protected FrameLocator frameLocator;
    protected String name;

    protected UiFrame() {
        // Инжектируется фабрикой.
    }

    public UiFrame(FrameLocator frameLocator, String name) {
        this.frameLocator = frameLocator;
        this.name = name;
    }

    public static <T extends UiFrame> T wrap(T frame, FrameLocator frameLocator, String name) {
        frame.frameLocator = frameLocator;
        frame.name = name;
        return frame;
    }

    public FrameLocator getFrameLocator() {
        return frameLocator;
    }

    public String getName() {
        return name;
    }
}