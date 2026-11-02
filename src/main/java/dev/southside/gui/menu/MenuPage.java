package dev.southside.gui.menu;

import cc.polyfrost.oneconfig.internal.assets.Colors;
import dev.southside.gui.SouthsideMenuScreen;
import dev.southside.mixin.MenuKeyBindingAccessor;
import dev.southside.mixin.MenuKeyCategoryAccessor;
import dev.southside.mixin.MenuConnectAccessor;
import dev.southside.mixin.MenuServerEntryAccessor;
import dev.southside.mixin.MenuServerListAccessor;
import dev.southside.mixin.MenuWorldListAccessor;
import dev.southside.mixin.MenuWorldEntryAccessor;
import dev.southside.mixin.MenuPackListAccessor;
import dev.southside.mixin.MenuPackEntryAccessor;
import dev.southside.mixin.MenuRuleNameAccessor;
import dev.southside.mixin.MenuRuleCategoryAccessor;
import dev.southside.mixin.MenuOptionSliderAccessor;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.ParentElement;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerServerListWidget;
import net.minecraft.client.gui.screen.world.WorldListWidget;
import net.minecraft.client.gui.screen.pack.PackListWidget;
import net.minecraft.client.gui.widget.*;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.text.Text;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Util;

/** Southside layouts and input; vanilla screen instances supply actions and setting values only. */
public final class MenuPage {
    private final Screen screen;
    private final Map<ClickableWidget, Position> originalPositions = new IdentityHashMap<>();
    private final Map<TextFieldWidget, MenuTextField> fields = new IdentityHashMap<>();
    private final List<Item> body = new ArrayList<>();
    private final List<Control> footer = new ArrayList<>();
    private final List<Control> visibleControls = new ArrayList<>();
    private final List<RowHit> visibleRows = new ArrayList<>();
    private final List<OptionListWidget> options = new ArrayList<>();
    private ClickableWidget captured;
    private ClickableWidget lastFocused;
    private float scroll, maxScroll;
    private int bodyTop, bodyBottom;
    private long shownAt = -1;

    public MenuPage(Screen screen) { this.screen = screen; }

    public void shown() { captured = null; lastFocused = null; shownAt = -1; }

    public void draw(DrawContext context, int mouseX, int mouseY) {
        if (shownAt < 0 && MinecraftClient.getInstance().getOverlay() == null) shownAt = Util.getMeasuringTimeMs();
        body.clear();
        footer.clear();
        options.clear();
        visibleControls.clear();
        visibleRows.clear();
        boolean home = screen instanceof SouthsideMenuScreen;
        List<Element> roots = new ArrayList<>(screen.children());
        for (Element root : roots) if (root instanceof ClickableWidget widget) {
            originalPositions.computeIfAbsent(widget, w -> new Position(w.getY(), w.getY() >= screen.height - 56));
        }
        roots.sort(Comparator.comparingInt(e -> e instanceof ClickableWidget w ? originalPositions.get(w).y : 0));
        for (Element root : roots) collect(root, List.of(screen), true, home);
        if (captured == null) for (var list : options) list.applyAllPendingValues();
        if (!home) {
            String message = screen instanceof MenuConnectAccessor connecting ? connecting.menuStatus().getString()
                    : screen.getNarratedTitle().getString();
            String title = screen.getTitle().getString();
            if (message.startsWith(title)) message = message.substring(title.length()).strip();
            if (!message.isBlank()) body.add(0, Item.label(message));
        }

        if (home) {
            bodyTop = Math.max(90, (screen.height - body.size() * 48) / 2 + 24);
            MenuTheme.title(context, 28, bodyTop - 42);
        } else {
            MenuTheme.text(context, screen.getTitle().getString(), 28, 31, 24, Colors.WHITE);
            bodyTop = 66;
        }
        int columns = footer.size() > 4 ? 3 : Math.max(1, Math.min(2, footer.size()));
        int footerRows = (footer.size() + columns - 1) / columns;
        bodyBottom = screen.height - 18 - footerRows * 36;
        int contentHeight = 0;
        for (Item item : body) contentHeight += height(item, home);
        maxScroll = Math.max(0, contentHeight - (bodyBottom - bodyTop));
        scroll = Math.max(0, Math.min(scroll, maxScroll));
        context.enableScissor(24, bodyTop - 2, screen.width - 24, bodyBottom);
        int y = bodyTop - Math.round(scroll);
        int entranceIndex = 0;
        for (Item item : body) {
            int height = height(item, home);
            boolean onScreen = y + height >= bodyTop && y < bodyBottom;
            int rowX = 28 + entranceOffset(onScreen ? entranceIndex++ : 0);
            if (item.control != null) {
                var control = item.control;
                boolean field = control.widget instanceof TextFieldWidget;
                control.widget.setDimensionsAndPosition(screen.width - 56, field ? 34 : home ? 40 : 30, rowX, y + (field ? 18 : 0));
                if (y + height >= bodyTop && y < bodyBottom) {
                    if (field) MenuTheme.text(context, control.widget.getMessage().getString(), rowX + 2, y + 8, 10, Colors.WHITE_60);
                    drawControl(context, control, mouseX, mouseY);
                }
            } else if (item.entry != null) {
                item.list.setDimensionsAndPosition(screen.width - 56, bodyBottom - bodyTop, 28, bodyTop);
                if (y + height >= bodyTop && y < bodyBottom) {
                    String title, detail = "";
                    if (item.entry instanceof MultiplayerServerListWidget.ServerEntry serverEntry) {
                        var server = serverEntry.getServer();
                        var access = (MenuServerEntryAccessor) serverEntry;
                        if (server.getStatus() == ServerInfo.Status.INITIAL) {
                            server.setStatus(ServerInfo.Status.PINGING);
                            server.label = Text.empty();
                            server.playerCountLabel = Text.empty();
                            MenuServerListAccessor.menuPinger().submit(access::menuPing);
                        }
                        access.menuUpdateStatus();
                        title = server.name;
                        detail = server.label == null || server.label.getString().isBlank() ? server.address : server.label.getString();
                    } else if (item.entry instanceof WorldListWidget.WorldEntry worldEntry) {
                        title = worldEntry.getLevelDisplayName();
                        detail = ((MenuWorldEntryAccessor) (Object) worldEntry).menuSummary().getDetails().getString();
                    } else if (item.entry instanceof PackListWidget.ResourcePackEntry packEntry) {
                        var pack = ((MenuPackEntryAccessor) packEntry).menuPack();
                        title = pack.getDisplayName().getString();
                        detail = pack.getDescription().getString();
                    } else if (item.entry instanceof AlwaysSelectedEntryListWidget.Entry<?> entry) {
                        title = entry.getNarration().getString();
                    } else title = item.label;
                    boolean hover = mouseX >= rowX && mouseX < rowX + screen.width - 56 && mouseY >= y && mouseY < y + height - 6;
                    MenuTheme.row(context, title, detail, rowX, y, screen.width - 56, height - 6,
                            item.list.getSelectedOrNull() == item.entry, hover);
                    if (item.entry instanceof MenuPackEntryAccessor packEntry) {
                        var pack = packEntry.menuPack();
                        if (pack.canMoveTowardStart()) MenuTheme.arrow(context, rowX + screen.width - 80, y + 12, true);
                        if (pack.canMoveTowardEnd()) MenuTheme.arrow(context, rowX + screen.width - 80, y + 38, false);
                    }
                    visibleRows.add(new RowHit(item, rowX, y, screen.width - 56, height - 6));
                }
            } else if (y + height >= bodyTop && y < bodyBottom) {
                MenuTheme.paragraph(context, item.label, rowX + 2, y + 12, screen.width - 60);
            }
            y += height;
        }
        context.disableScissor();
        for (int i = 0; i < footer.size(); i++) {
            int width = (screen.width - 56 - (columns - 1) * 8) / columns;
            Control control = footer.get(i);
            control.widget.setDimensionsAndPosition(width, 28, 28 + i % columns * (width + 8) + entranceOffset(entranceIndex + i),
                    bodyBottom + 8 + i / columns * 36);
            drawControl(context, control, mouseX, mouseY);
        }
        if (maxScroll > 0) MenuTheme.scrollbar(context, screen.width - 17, bodyTop, bodyBottom - bodyTop, contentHeight, scroll);
        for (Item item : body) if (item.control != null && item.control.widget.isFocused()
                && item.control.widget != lastFocused) {
            var widget = item.control.widget;
            if (widget.getY() < bodyTop) scroll += widget.getY() - bodyTop;
            else if (widget.getBottom() > bodyBottom) scroll += widget.getBottom() - bodyBottom;
            lastFocused = widget;
        }
    }

    private void collect(Element element, List<ParentElement> path, boolean root, boolean home) {
        if (element instanceof EntryListWidget<?> list) {
            if (list instanceof MenuPackListAccessor packList) body.add(Item.label(packList.menuTitle().getString()));
            if (list instanceof WorldListWidget) {
                var access = (MenuWorldListAccessor) list;
                var loaded = access.menuLoadedWorlds();
                if (loaded != access.menuVisibleWorlds()) access.menuShowWorlds(loaded);
            }
            if (list instanceof OptionListWidget optionList) options.add(optionList);
            var nested = append(path, list);
            for (Element entry : list.children()) {
                if (entry instanceof MenuKeyCategoryAccessor category) {
                    body.add(Item.label(category.menuCategory().getString()));
                    continue;
                }
                if (entry instanceof MenuRuleCategoryAccessor category) {
                    body.add(Item.label(category.menuName().getString()));
                    continue;
                }
                if (entry instanceof ParentElement parent && !parent.children().isEmpty()) {
                    if (entry instanceof MenuKeyBindingAccessor binding) body.add(Item.label(binding.menuBindingName().getString()));
                    if (entry instanceof MenuRuleNameAccessor rule) {
                        var name = new StringBuilder();
                        for (var line : rule.menuName()) line.accept((index, style, codePoint) -> { name.appendCodePoint(codePoint); return true; });
                        body.add(Item.label(name.toString()));
                    }
                    for (Element child : parent.children()) collect(child, append(nested, parent), false, home);
                } else body.add(new Item(null, list, entry, ""));
            }
        } else if (element instanceof AbstractTextWidget text) {
            if (!text.getMessage().getString().equals(screen.getTitle().getString())) body.add(Item.label(text.getMessage().getString()));
        } else if (element instanceof ClickableWidget widget) {
            if (!widget.visible) return;
            Control control = new Control(widget, path);
            Position position = originalPositions.computeIfAbsent(widget, w -> new Position(w.getY(), w.getY() >= screen.height - 56));
            if (root && !home && widget instanceof PressableWidget && position.footer) footer.add(control);
            else body.add(new Item(control, null, null, ""));
        } else if (element instanceof ParentElement parent) {
            for (Element child : parent.children()) collect(child, append(path, parent), false, home);
        }
    }

    private void drawControl(DrawContext context, Control control, int mouseX, int mouseY) {
        var widget = control.widget;
        if (widget != captured && widget instanceof MenuOptionSliderAccessor pending) pending.menuApplyPendingValue();
        visibleControls.add(control);
        if (widget instanceof TextFieldWidget field) fields.computeIfAbsent(field, ignored -> new MenuTextField()).draw(context, field);
        else if (widget instanceof SliderWidget slider) MenuTheme.slider(context, slider, ((MenuSliderAccess) slider).menuValue());
        else if (widget instanceof PressableWidget button) MenuTheme.button(context, button, widget.isMouseOver(mouseX, mouseY));
        else MenuTheme.text(context, widget.getMessage().getString(), widget.getX(), widget.getY() + 15, 12, Colors.WHITE_90);
    }

    public boolean click(double x, double y, int button) {
        for (Control control : visibleControls) {
            ClickableWidget widget = control.widget;
            boolean inBody = y >= bodyTop && y < bodyBottom;
            if (!widget.active || !widget.isMouseOver(x, y) || !inBody && !footer.contains(control)) continue;
            focus(control.path, widget);
            if (widget instanceof TextFieldWidget field && button == 0) {
                fields.computeIfAbsent(field, ignored -> new MenuTextField()).click(field, x, false);
                captured = field;
                return true;
            }
            if (widget.mouseClicked(x, y, button)) {
                captured = widget;
                return true;
            }
        }
        if (y < bodyTop || y >= bodyBottom) return false;
        for (RowHit row : visibleRows) {
            if (x < row.x || x >= row.x + row.width || y < row.y || y >= row.y + row.height) continue;
            screen.setFocused(row.item.list);
            if (row.item.entry instanceof PackListWidget.ResourcePackEntry packEntry && button == 0) {
                var pack = ((MenuPackEntryAccessor) packEntry).menuPack();
                if (x >= row.x + row.width - 32 && y < row.y + row.height / 2 && pack.canMoveTowardStart()) pack.moveTowardStart();
                else if (x >= row.x + row.width - 32 && y >= row.y + row.height / 2 && pack.canMoveTowardEnd()) pack.moveTowardEnd();
                else packEntry.toggle();
                return true;
            }
            int offset = row.item.list instanceof WorldListWidget || row.item.list instanceof MultiplayerServerListWidget ? 40 : 16;
            return row.item.entry.mouseClicked(row.item.list.getRowLeft() + offset,
                    row.item.list.getRowTop(row.item.list.children().indexOf(row.item.entry)) + 10, button);
        }
        return false;
    }

    public boolean release(double x, double y, int button) {
        if (captured == null) return false;
        captured.mouseReleased(x, y, button);
        captured = null;
        for (var list : options) list.applyAllPendingValues();
        return true;
    }

    public boolean drag(double x, double y, int button, double dx, double dy) {
        if (captured instanceof TextFieldWidget field) {
            fields.get(field).click(field, x, true);
            return true;
        }
        return captured != null && captured.mouseDragged(x, y, button, dx, dy);
    }

    public boolean scroll(double amount) {
        scroll = (float) Math.max(0, Math.min(maxScroll, scroll - amount * 40));
        return maxScroll > 0;
    }

    private static void focus(List<ParentElement> path, Element target) {
        for (int i = 0; i < path.size(); i++) path.get(i).setFocused(i + 1 < path.size() ? path.get(i + 1) : target);
        target.setFocused(true);
    }

    private static List<ParentElement> append(List<ParentElement> path, ParentElement parent) {
        var result = new ArrayList<>(path);
        result.add(parent);
        return result;
    }

    private int height(Item item, boolean home) {
        if (item.entry != null) return 62;
        if (item.control == null) {
            int lines = 0;
            for (String line : item.label.split("\n", -1)) {
                int estimatedWidth = line.codePoints().map(c -> c > 255 ? 13 : 7).sum();
                lines += Math.max(1, (estimatedWidth + screen.width - 61) / (screen.width - 60));
            }
            return Math.max(30, lines * 18 + 8);
        }
        if (item.control.widget instanceof TextFieldWidget) return 60;
        return home ? 48 : 38;
    }

    private int entranceOffset(int index) {
        long elapsed = shownAt < 0 ? 0 : Util.getMeasuringTimeMs() - shownAt;
        float progress = Math.max(0, Math.min(1, (elapsed - Math.min(index, 10) * 55) / 320F));
        return -Math.round((screen.width + 32) * (float) Math.pow(1 - progress, 4));
    }

    private record Position(int y, boolean footer) {}
    private record Control(ClickableWidget widget, List<ParentElement> path) {}
    private record Item(Control control, EntryListWidget<?> list, Element entry, String label) {
        static Item label(String label) { return new Item(null, null, null, label); }
    }
    private record RowHit(Item item, int x, int y, int width, int height) {}
}
