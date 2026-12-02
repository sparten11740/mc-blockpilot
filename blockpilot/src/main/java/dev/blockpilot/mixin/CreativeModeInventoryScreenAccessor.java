package dev.blockpilot.mixin;

//? if >=26.4 {
/*import net.minecraft.client.gui.components.tabs.TabNavigationBar;
*///?}
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.item.CreativeModeTab;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
//? if <26.4 {
import org.spongepowered.asm.mixin.gen.Invoker;
//?}

/**
 * Where the creative inventory draws a tab, relative to the screen's top left, and which tab is open. From 26.4 the
 * tabs are buttons in two tab bars.
 */
@Mixin(CreativeModeInventoryScreen.class)
public interface CreativeModeInventoryScreenAccessor {
    //? if >=26.4 {
    /*@Accessor("tabBarTop")
    TabNavigationBar blockpilot$tabBarTop();

    @Accessor("tabBarBottom")
    TabNavigationBar blockpilot$tabBarBottom();
    *///?} else {
    @Invoker("getTabX")
    int blockpilot$tabX(CreativeModeTab tab);

    @Invoker("getTabY")
    int blockpilot$tabY(CreativeModeTab tab);
    //?}

    @Accessor("selectedTab")
    static CreativeModeTab blockpilot$selectedTab() {
        throw new AssertionError();
    }
}
