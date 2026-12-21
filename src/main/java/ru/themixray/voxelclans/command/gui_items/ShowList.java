package ru.themixray.voxelclans.command.gui_items;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import ru.themixray.voxelclans.Utility;
import ru.themixray.voxelclans.command.ClanGUI;
import xyz.xenondevs.invui.gui.Gui;
import xyz.xenondevs.invui.item.Item;

import java.util.List;
import java.util.function.Consumer;

public class ShowList {
    public interface PageGetter {
        List<ItemsBase> getPage(int startIndex, int endIndex, int page);
    }

    public static void display(Player player, String title, PageGetter page_getter, int page, Consumer<Player> back, Consumer<Gui> edit_gui, int height) {
        display(player, title, page_getter, page, back, edit_gui, height, true);
    }

    public static void display(Player player, String title, PageGetter page_getter, int page, Consumer<Player> back, Consumer<Gui> edit_gui, int height, boolean render_arrows) {
        ClanGUI clanGUI = new ClanGUI(player);

        displayGui(clanGUI, title, player, page_getter, page, back, edit_gui, height, render_arrows);

        clanGUI.display(title);
    }

    private static void displayGui(ClanGUI clanGUI, String title, Player player, PageGetter page_getter, int page, Consumer<Player> back, Consumer<Gui> edit_gui, int height, boolean render_arrows) {
        Gui gui = Gui.empty(9, height);

        int i = 9;
        for (ItemsBase item : page_getter.getPage(page * (height-2) * 9, (page + 1) * ((height-2) * 9), page)) {
            gui.setItem(i, item);
            i++;
        }

        if (render_arrows) {
            gui.setItem(0, height - 1, new ItemsBase(player, clanGUI, "prev_page", Utility.configItem("gui.prev_page")) {
                @Override
                public void handleClick(
                        @NotNull ClickType clickType,
                        @NotNull Player player,
                        @NotNull InventoryClickEvent inventoryClickEvent,
                        String id) {
                    if (page > 0) {
                        displayGui(clanGUI, title, player, page_getter, page - 1, back, edit_gui, height, render_arrows);
                    }
                }
            }
                    .setTranslatedLore("home.prev_page")
                    .setTranslatedName("home.prev_page")
                    .replaceLore("&", "§")
                    .replaceName("&", "§"));

            gui.setItem(8, height - 1, new ItemsBase(player, clanGUI, "next_page", Utility.configItem("gui.next_page")) {
                @Override
                public void handleClick(
                        @NotNull ClickType clickType,
                        @NotNull Player player,
                        @NotNull InventoryClickEvent inventoryClickEvent,
                        String id) {
                    if (!page_getter.getPage((page + 1) * ((height - 2) * 9), (page + 1) * ((height - 2) * 9) + 1, page+1).isEmpty()) {
                        displayGui(clanGUI, title, player, page_getter, page + 1, back, edit_gui, height, render_arrows);
                    }
                }
            }
                    .setTranslatedLore("home.next_page")
                    .setTranslatedName("home.next_page")
                    .replaceLore("&", "§")
                    .replaceName("&", "§"));
        }

        gui.setItem(0, 0, new ItemsBase(player, clanGUI, "back", Utility.configItem("gui.back")) {
            @Override
            public void handleClick(@NotNull ClickType clickType,
                                    @NotNull Player player,
                                    @NotNull InventoryClickEvent inventoryClickEvent,
                                    String id) {
                player.closeInventory();
                back.accept(player);
            }
        }
                .setTranslatedLore("home.back")
                .setTranslatedName("home.back")
                .replaceLore("&", "§")
                .replaceName("&", "§"));

        edit_gui.accept(gui);

        gui.fillRow(0, new ItemsBase(player, clanGUI, "empty", Material.GRAY_STAINED_GLASS_PANE, " ")
                .setTranslatedName("home.now_page")
                .replaceName("{now_page}", String.valueOf(page+1))
                .replaceName("&", "§"), false);
        gui.fillRow(height-1, new ItemsBase(player, clanGUI, "empty", Material.GRAY_STAINED_GLASS_PANE, " ")
                .setTranslatedName("home.now_page")
                .replaceName("{now_page}", String.valueOf(page+1))
                .replaceName("&", "§"), false);

        clanGUI.gui = gui;
        clanGUI.display(title);
    }
}
