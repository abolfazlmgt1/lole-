package dev.mgt;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public class ClickGui extends Screen {
    private static final int W = 340, ROW = 18, COL = 164;
    private final long opened = System.currentTimeMillis();
    private EditBox search;
    private Module binding;
    private int page;

    public ClickGui() {
        super(Component.literal("MGT CLIENT"));
    }

    private int left() { return (width - W) / 2; }
    private int top() { return Math.max(4, (height - 210) / 2); }

    @Override
    protected void init() {
        String old = search == null ? "" : search.getValue();
        search = new EditBox(font, left() + 10, top() + 34, W - 20, 16, Component.literal("Search"));
        search.setHint(Component.literal("Search modules..."));
        search.setValue(old);
        addRenderableWidget(search);
    }

    private List<Module> visible() {
        String q = search.getValue().toLowerCase(Locale.ROOT);
        return java.util.Arrays.stream(Module.values())
                .filter(m -> (m.title + " " + m.category).toLowerCase(Locale.ROOT).contains(q))
                .toList();
    }

    private int pages() {
        return Math.max(1, (visible().size() + 11) / 12);
    }

    private List<Module> pageItems() {
        List<Module> all = visible();
        page = Math.min(page, pages() - 1);
        return all.subList(page * 12, Math.min(all.size(), page * 12 + 12));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        int x = left(), y = top(), accent = Config.accent();
        float fade = Math.min(1f, (System.currentTimeMillis() - opened) / 200f);
        g.fill(x, y, x + W, y + 210, 0xF00D0814);
        g.fill(x, y, x + (int) (W * fade), y + 2, accent);
        // Logo
        g.fill(x + 10, y + 8, x + 34, y + 28, accent);
        g.drawString(font, "MGT", x + 13, y + 14, 0xFFFFFFFF, false);
        g.drawString(font, "MGT CLIENT", x + 42, y + 14, 0xFFFFFFFF, false);
        g.fill(x + W - 24, y + 12, x + W - 12, y + 24, accent);

        g.drawString(font, "Speed x" + Config.SPEEDS[Config.speed], x + W - 90, y + 14, accent, false);
        List<Module> list = pageItems();
        for (int i = 0; i < list.size(); i++) {
            Module m = list.get(i);
            int rx = x + 8 + (i % 2) * COL, ry = y + 56 + (i / 2) * ROW;
            boolean hover = mouseX >= rx && mouseX < rx + COL - 4 && mouseY >= ry && mouseY < ry + ROW - 2;
            g.fill(rx, ry, rx + COL - 4, ry + ROW - 2, hover ? 0xFF2A1845 : 0xFF17102A);
            if (m.enabled) g.fill(rx, ry, rx + 3, ry + ROW - 2, accent);
            g.drawString(font, m.title, rx + 8, ry + 4, m.enabled ? 0xFFFFFFFF : 0xFFAAA0BB, false);
            String key = binding == m ? "..." : m.key < 0 ? ""
                    : "[" + InputConstants.Type.KEYSYM.getOrCreate(m.key).getDisplayName().getString() + "]";
            g.drawString(font, key, rx + COL - 8 - font.width(key), ry + 4, accent, false);
        }
        g.drawString(font, "Page " + (page + 1) + "/" + pages() + " >", x + W - 64, y + 182, accent, false);
        g.drawString(font, "Left: toggle  Right: bind  Square: color", x + 10, y + 196, 0xFF756A88, false);
        super.render(g, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (super.mouseClicked(event, doubleClick)) return true;
        double mx = event.x(), my = event.y();
        int x = left(), y = top();
        if (mx >= x + W - 24 && mx < x + W - 12 && my >= y + 12 && my < y + 24) {
            Config.color = (Config.color + 1) % Config.COLORS.length;
            Config.save();
            return true;
        }
        if (mx >= x + W - 68 && mx < x + W - 8 && my >= y + 178 && my < y + 192) {
            page = (page + 1) % pages();
            return true;
        }
        if (mx >= x + W - 92 && mx < x + W - 30 && my >= y + 10 && my < y + 26) {
            Config.speed = (Config.speed + 1) % Config.SPEEDS.length;
            Config.save();
            return true;
        }
        List<Module> list = pageItems();
        for (int i = 0; i < list.size(); i++) {
            Module m = list.get(i);
            int rx = x + 8 + (i % 2) * COL, ry = y + 56 + (i / 2) * ROW;
            if (mx >= rx && mx < rx + COL - 4 && my >= ry && my < ry + ROW - 2) {
                if (event.button() == 1) {
                    binding = m;
                    setFocused(null);
                } else {
                    m.enabled = !m.enabled;
                    Config.save();
                }
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (binding != null) {
            int k = event.key();
            binding.key = (k == GLFW.GLFW_KEY_ESCAPE || k == GLFW.GLFW_KEY_DELETE) ? -1 : k;
            binding = null;
            Config.save();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
