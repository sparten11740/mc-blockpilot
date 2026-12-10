package dev.blockpilot.game;

import dev.blockpilot.api.CommandException;
import dev.blockpilot.api.Fields;
import dev.blockpilot.api.Result;
import dev.blockpilot.api.Row;
import dev.blockpilot.game.common.ClientScreens;
import dev.blockpilot.game.common.Ids;
import dev.blockpilot.game.input.Injection;
import dev.blockpilot.mixin.AbstractContainerScreenAccessor;
//? if >=1.21.11 {
/*import dev.blockpilot.mixin.AbstractWidgetAccessor;
*///?}
import dev.blockpilot.mixin.CreativeModeInventoryScreenAccessor;
import dev.blockpilot.mixin.SelectionListAccessor;
import dev.blockpilot.platform.ClientPlatform;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.ObjectSelectionList;
//? if >=26.4 {
/*import net.minecraft.client.gui.components.TabButton;
*///?}
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
//? if >=26.4 {
/*import net.minecraft.client.gui.components.tabs.Tab;
import net.minecraft.client.gui.components.tabs.TabNavigationBar;
*///?}
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.GenericMessageScreen;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.PauseScreen;
//? if <1.21.11 {
import net.minecraft.client.gui.screens.ReceivingLevelScreen;
//?}
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
//? if <26.4 {
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
//?}
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.CreativeModeTab;

/** Describes the open GUI so agents can read it and click, type and drag on it by GUI-scaled coordinates. */
final class Screens {
    /** Enough for a double chest; the creative inventory's item list is capped. */
    private static final int MAX_SLOT_ROWS = 64;
    /** A creative inventory tab's clickable size, in GUI units. */
    private static final int TAB_WIDTH = 26;
    private static final int TAB_HEIGHT = 32;

    private Screens() {
    }

    /** A stable short name for the screen; container screens use their menu type. */
    static String type(Screen screen) {
        if (screen instanceof TitleScreen) {
            return "title";
        }
        if (screen instanceof PauseScreen) {
            return "pause";
        }
        if (screen instanceof DeathScreen) {
            return "death";
        }
        if (screen instanceof ChatScreen) {
            return "chat";
        }
        if (screen instanceof InventoryScreen) {
            return "inventory";
        }
        if (screen instanceof CreativeModeInventoryScreen) {
            return "creative_inventory";
        }
        if (screen instanceof SelectWorldScreen) {
            return "select_world";
        }
        if (screen instanceof JoinMultiplayerScreen) {
            return "multiplayer";
        }
        //? if >=1.21.11 {
        /*if (screen instanceof ConnectScreen || screen instanceof LevelLoadingScreen
            || screen instanceof GenericMessageScreen) {
        *///?} else {
        if (screen instanceof ConnectScreen || screen instanceof LevelLoadingScreen
            || screen instanceof ReceivingLevelScreen || screen instanceof GenericMessageScreen) {
        //?}
            return "loading";
        }
        if (screen instanceof DisconnectedScreen) {
            return "disconnected";
        }
        if (screen instanceof AbstractContainerScreen<?> container) {
            try {
                return Ids.of(BuiltInRegistries.MENU.getKey(container.getMenu().getType()));
            } catch (UnsupportedOperationException e) {
                return "container";
            }
        }
        String name = screen.getClass().getSimpleName().replaceAll("Screen$", "");
        return name.replaceAll("([a-z0-9])([A-Z])", "$1_$2").toLowerCase();
    }

    static Result describe() {
        Minecraft minecraft = Minecraft.getInstance();
        Screen screen = ClientScreens.current();
        if (screen == null) {
            return Result.ok(new Fields().put("screen", "none", "none")).withRows(List.of());
        }
        var window = minecraft.getWindow();
        int cursorX = (int) (Injection.pointerX() * window.getGuiScaledWidth() / window.getScreenWidth());
        int cursorY = (int) (Injection.pointerY() * window.getGuiScaledHeight() / window.getScreenHeight());
        Fields fields = new Fields().bare("screen", type(screen));
        String title = screen.getTitle().getString();
        if (!title.isEmpty()) {
            fields.put("title", title, "\"" + title + "\"");
        }
        fields.put("size", List.of(window.getGuiScaledWidth(), window.getGuiScaledHeight()),
                "size " + window.getGuiScaledWidth() + "x" + window.getGuiScaledHeight())
            .put("scale", window.getGuiScale(), "scale" + window.getGuiScale())
            .put("cursor", List.of(cursorX, cursorY), "cursor " + cursorX + "," + cursorY);
        List<Row> rows = new ArrayList<>();
        int more = 0;
        if (screen instanceof AbstractContainerScreen<?> container) {
            AbstractContainerScreenAccessor offsets = (AbstractContainerScreenAccessor) container;
            int index = 0;
            int listed = 0;
            for (Slot slot : container.getMenu().slots) {
                if (slot.hasItem() && listed++ >= MAX_SLOT_ROWS) {
                    more++;
                } else if (slot.hasItem()) {
                    var stack = slot.getItem();
                    Fields slotFields = new Fields().put("item", Ids.of(stack), "s" + index + ":" + Ids.of(stack));
                    if (stack.getCount() > 1) {
                        slotFields.put("count", stack.getCount(), "x" + stack.getCount());
                    }
                    slotFields.hidden("at", List.of(offsets.blockpilot$leftPos() + slot.x + 8,
                        offsets.blockpilot$topPos() + slot.y + 8));
                    rows.add(Row.of("s" + index, slotFields));
                }
                index++;
            }
            fields.put("slots", container.getMenu().slots.size(), "slots=" + container.getMenu().slots.size());
        }
        List<Item> widgets = new ArrayList<>();
        collect(screen, widgets);
        for (int index = 0; index < widgets.size(); index++) {
            rows.add(Row.of("w" + index, widget(index, widgets.get(index))));
        }
        if (screen instanceof CreativeModeInventoryScreen creative) {
            List<CreativeModeTab> tabs = ClientPlatform.creativeTabsOnPage(creative);
            for (int index = 0; index < tabs.size(); index++) {
                rows.add(Row.of("t" + index, tab(creative, index, tabs.get(index))));
            }
        }
        return Result.ok(fields).withRows(rows, more);
    }

    /** Creative tab {@code t<index>}: its name, its GUI-scaled bounds, and whether it is open. */
    private static Fields tab(CreativeModeInventoryScreen screen, int index, CreativeModeTab tab) {
        String name = tab.getDisplayName().getString();
        //? if >=26.4 {
        /*ScreenRectangle button = tabButton(screen, tab);
        List<Integer> bounds = List.of(button.left(), button.top(), button.width(), button.height());
        *///?} else {
        AbstractContainerScreenAccessor offsets = (AbstractContainerScreenAccessor) screen;
        CreativeModeInventoryScreenAccessor tabs = (CreativeModeInventoryScreenAccessor) screen;
        List<Integer> bounds = List.of(offsets.blockpilot$leftPos() + tabs.blockpilot$tabX(tab),
            offsets.blockpilot$topPos() + tabs.blockpilot$tabY(tab), TAB_WIDTH, TAB_HEIGHT);
        //?}
        Fields fields = new Fields().put("kind", "tab", "t" + index + ":tab").put("label", name, "\"" + name + "\"")
            .put("bounds", bounds, "@" + bounds.get(0) + "," + bounds.get(1) + "," + bounds.get(2) + ","
                + bounds.get(3));
        if (tab == CreativeModeInventoryScreenAccessor.blockpilot$selectedTab()) {
            fields.put("selected", true, "selected");
        }
        return fields;
    }
    //? if >=26.4 {

    /*// The button a tab bar draws for the tab. Its adapter is private to the screen, so its tab is read by reflection.
    private static ScreenRectangle tabButton(CreativeModeInventoryScreen screen, CreativeModeTab tab) {
        CreativeModeInventoryScreenAccessor bars = (CreativeModeInventoryScreenAccessor) screen;
        for (TabNavigationBar bar : List.of(bars.blockpilot$tabBarTop(), bars.blockpilot$tabBarBottom())) {
            for (GuiEventListener child : bar.children()) {
                if (child instanceof TabButton button && creativeTab(button.tab()) == tab) {
                    return button.getRectangle();
                }
            }
        }
        throw new IllegalStateException("no tab bar shows " + tab.getDisplayName().getString());
    }

    private static CreativeModeTab creativeTab(Tab adapter) {
        try {
            var method = adapter.getClass().getMethod("tab");
            method.setAccessible(true);
            return method.invoke(adapter) instanceof CreativeModeTab tab ? tab : null;
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }
    *///?}

    /** What {@code screen} numbers {@code w<i>}: a widget, or a row of a list, with its bounds when it has any. */
    private record Item(GuiEventListener listener, String kind, ScreenRectangle bounds) {
        static Item of(GuiEventListener listener) {
            return new Item(listener, Screens.kind(listener), listener instanceof LayoutElement element
                ? element.getRectangle() : null);
        }
    }

    /** The centre of widget {@code w<index>} as {@code screen} numbers them, in GUI coordinates. */
    static double[] widgetCentre(Screen screen, int index) throws CommandException {
        List<Item> widgets = new ArrayList<>();
        collect(screen, widgets);
        if (index >= widgets.size()) {
            throw new CommandException("syntax", widgets.isEmpty() ? "the screen has no widgets"
                : "the screen has widgets w0-w" + (widgets.size() - 1));
        }
        ScreenRectangle bounds = widgets.get(index).bounds();
        if (bounds == null) {
            throw new CommandException("syntax", "w" + index + " has no bounds; use x,y");
        }
        return new double[] {bounds.left() + bounds.width() / 2.0, bounds.top() + bounds.height() / 2.0};
    }

    /** The widgets, and after a list its rows in view: a row's own widgets, or the row itself. */
    private static void collect(ContainerEventHandler parent, List<Item> out) {
        for (GuiEventListener child : parent.children()) {
            //? if >=26.4 {
            /*// 26.4's creative tabs are buttons in tab bars, which screen lists as tabs instead.
            if (parent instanceof CreativeModeInventoryScreen && child instanceof TabNavigationBar) {
                continue;
            }
            *///?}
            if (child instanceof AbstractSelectionList<?> list) {
                out.add(Item.of(list));
                rows(list, out);
            } else if (child instanceof AbstractWidget || !(child instanceof ContainerEventHandler)) {
                out.add(Item.of(child));
            } else {
                collect((ContainerEventHandler) child, out);
            }
        }
    }

    private static void rows(AbstractSelectionList<?> list, List<Item> out) {
        //? if >=1.21 {
        // A hidden list shows no rows.
        if (!visible(list)) {
            return;
        }
        //?}
        SelectionListAccessor geometry = (SelectionListAccessor) list;
        for (int index = 0; index < list.children().size(); index++) {
            int top = geometry.blockpilot$rowTop(index);
            int height = geometry.blockpilot$rowBottom(index) - top;
            //? if >=1.21 {
            if (top < list.getY() || top + height > list.getBottom()) {
            //?} else {
            /*if (top < geometry.blockpilot$top() || top + height > geometry.blockpilot$bottom()) {
            *///?}
                continue;
            }
            GuiEventListener entry = list.children().get(index);
            if (entry instanceof ContainerEventHandler row && !row.children().isEmpty()) {
                row.children().forEach(widget -> out.add(Item.of(widget)));
            } else {
                out.add(new Item(entry, "row", new ScreenRectangle(list.getRowLeft(), top, list.getRowWidth(),
                    height - 4)));
            }
        }
    }

    private static Fields widget(int index, Item item) {
        GuiEventListener listener = item.listener();
        Fields fields = new Fields();
        fields.put("kind", item.kind(), "w" + index + ":" + item.kind());
        if (listener instanceof AbstractWidget widget) {
            String label = widget.getMessage().getString();
            if (!label.isEmpty()) {
                fields.put("label", label, "\"" + label + "\"");
            }
            if (widget instanceof EditBox edit) {
                fields.put("value", edit.getValue(), "value=\"" + edit.getValue() + "\"");
            }
            if (widget instanceof Checkbox checkbox) {
                fields.put("checked", checkbox.selected(), checkbox.selected() ? "checked" : "unchecked");
            }
            if (!visible(widget)) {
                fields.put("visible", false, "hidden");
            }
            if (!widget.active) {
                fields.put("active", false, "inactive");
            }
            //? if >=1.21.11 {
            /*boolean tooltip = ((AbstractWidgetAccessor) widget).blockpilot$tooltip().get() != null;
            *///?} else {
            boolean tooltip = widget.getTooltip() != null;
            //?}
            if (tooltip && label.isEmpty()) {
                fields.put("tooltip", true, "has_tooltip");
            }
        }
        //? if <26.4 {
        // Before 26.4 the recipe book is no widget but hides as one.
        if (listener instanceof RecipeBookComponent book && !book.isVisible()) {
            fields.put("visible", false, "hidden");
        }
        //?}
        if (listener instanceof ObjectSelectionList.Entry<?> entry) {
            String label = rowLabel(entry.getNarration());
            fields.put("label", label, "\"" + label + "\"");
        }
        if (listener instanceof AbstractSelectionList<?> list) {
            fields.put("rows", list.children().size(), "rows=" + list.children().size());
        }
        if (item.bounds() != null) {
            ScreenRectangle rectangle = item.bounds();
            List<Integer> bounds = List.of(rectangle.left(), rectangle.top(), rectangle.width(), rectangle.height());
            fields.put("bounds", bounds, "@" + bounds.get(0) + "," + bounds.get(1) + "," + bounds.get(2) + ","
                + bounds.get(3));
        }
        return fields;
    }

    private static boolean visible(AbstractWidget widget) {
        //? if >=26.4 {
        /*return widget.isVisible();
        *///?} else {
        return widget.visible;
        //?}
    }

    /** A row's narration without the narrator's "Selected …" phrasing: its parts, such as a world's name and mode. */
    private static String rowLabel(Component narration) {
        if (narration.getContents() instanceof TranslatableContents contents
            && contents.getKey().startsWith("narrator.select") && contents.getArgs().length > 0) {
            List<String> parts = new ArrayList<>();
            for (Object part : contents.getArgs()) {
                parts.add(part instanceof Component component ? rowLabel(component) : String.valueOf(part));
            }
            return String.join(", ", parts);
        }
        return narration.getString();
    }

    private static String kind(GuiEventListener listener) {
        if (listener instanceof AbstractSelectionList<?>) {
            return "list";
        }
        if (listener instanceof EditBox) {
            return "text";
        }
        if (listener instanceof AbstractSliderButton) {
            return "slider";
        }
        if (listener instanceof Checkbox) {
            return "checkbox";
        }
        if (listener instanceof CycleButton<?>) {
            return "cycle";
        }
        if (listener instanceof Button) {
            return "button";
        }
        return listener.getClass().getSimpleName();
    }
}
