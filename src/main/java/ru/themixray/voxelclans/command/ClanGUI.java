package ru.themixray.voxelclans.command;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.jetbrains.annotations.NotNull;
import ru.themixray.voxelclans.GUITranslate;
import ru.themixray.voxelclans.Main;
import ru.themixray.voxelclans.Utility;
import ru.themixray.voxelclans.command.gui_items.ItemsBase;
import ru.themixray.voxelclans.command.gui_items.Root;
import ru.themixray.voxelclans.command.gui_items.Settings;
import ru.themixray.voxelclans.command.gui_items.ShowList;
import ru.themixray.voxelclans.command.gui_items.settings.Message;
import ru.themixray.voxelclans.command.gui_items.settings.Rename;
import ru.themixray.voxelclans.command.gui_items.settings.Social;
import ru.themixray.voxelclans.command.gui_items.settings.Status;
import ru.themixray.voxelclans.command.request.AllyRequest;
import ru.themixray.voxelclans.command.request.TransferRequest;
import ru.themixray.voxelclans.sql.Clan;
import ru.themixray.voxelclans.sql.Member;
import ru.themixray.voxelclans.sql.SQLite;
import ru.themixray.voxelclans.sql.SQLiteUtility;
import xyz.xenondevs.invui.gui.Gui;
import xyz.xenondevs.invui.gui.structure.Structure;
import xyz.xenondevs.invui.item.builder.ItemBuilder;
import xyz.xenondevs.invui.window.AnvilWindow;
import xyz.xenondevs.invui.window.Window;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

import static ru.themixray.voxelclans.command.ClanCommands.prefix;
import static ru.themixray.voxelclans.command.gui_items.members.Members.getHead;

public class ClanGUI {
    public Gui gui;
    public AnvilWindow window;
    Player p;
    private ItemBuilder voidFill;

    public Gui getGui() {
        return gui;
    }

    public ItemBuilder getVoidFill() {
        return voidFill;
    }

    public static boolean isSupported() {
//        if version < 1.14: false
        String version = Bukkit.getServer().getClass().getPackage().getName();
        String[] ver = version.split("\\.");
        if (ver.length < 4) {
            Utility.debug("ClanGUI -> Unknown version!");
            return true;
        }
        return Integer.parseInt(ver[3].split("_")[1]) >= 14;
    }

    public ClanGUI(Player player) {
        this.p = player;
        voidFill = new ItemBuilder(Material.BLACK_STAINED_GLASS_PANE).setDisplayName(GUITranslate.getTranslate(player).get("glass-name"));

    }

    public void display(String title) {
        if (this.getGui() == null) {
            return;
        }
        Window window = Window.single()
                .setViewer(this.p)
                .setTitle(title)
                .setGui(this.getGui())
                .build();
        window.open();
    }

    public static <T> Optional<T> getItem(List<T> list, int index) {
        if (index < 0) index = list.size() + index;
        return index >= 0 && index < list.size() ? Optional.of(list.get(index)) : Optional.empty();
    }

    public ItemsBase getMember(Player player, String member) {
        return new ItemsBase(player, this, "player_head_"+member, getHead(member), member)
                .setTranslatedName("home.player")
                .replaceName("{player_name}", member)
                .replaceName("&", "§")
                .setTranslatedLore("home.player")
                .replaceLore("{player_clan}", Optional.ofNullable(Member.getClan(member)).orElse("Нет"))
                .replaceLore("{player_status}", Optional.ofNullable(Member.getClan(member)).map(o -> Clan.getLeader(o).equals(member) ? "Руководитель" : "Участник").orElse("-"))
                .replaceLore("{player_rank}", Optional.ofNullable(Member.getClan(member)).map(o -> SQLiteUtility.getMemberRankName(member)).orElse("-"))
                .replaceLore("{clan_joined_at}", Optional.ofNullable(Member.getClan(member)).map(o -> Member.getJoinedAt(member)).orElse("-"))
                .replaceLore("{player_kdr}", Integer.toString(Member.getKDR(member)))
                .replaceLore("{player_kills}", Integer.toString(Member.getKills(member)))
                .replaceLore("{player_deaths}", Integer.toString(Member.getDeaths(member)))
                .replaceLore("{player_enemy_kills}", Integer.toString(Member.getKillsEnemy(member)))
                .replaceLore("{player_enemy_deaths}", Integer.toString(Member.getDeathsEnemy(member)))
                .replaceLore("{player_neutral_kills}", Integer.toString(Member.getKillsNeutral(member)))
                .replaceLore("{player_neutral_deaths}", Integer.toString(Member.getDeathsNeutral(member)))
                .replaceLore("{player_noclan_kills}", Integer.toString(Member.getKillsNoclan(member)))
                .replaceLore("{player_noclan_deaths}", Integer.toString(Member.getDeathsNoclan(member)))
                .replaceLore("{last_clan_1}", getItem(Member.getLastClans(member), 0).orElse("-"))
                .replaceLore("{last_clan_2}", getItem(Member.getLastClans(member), 1).orElse("-"))
                .replaceLore("{last_clan_3}", getItem(Member.getLastClans(member), 2).orElse("-"))
                .replaceLore("{was_online_at}", new SimpleDateFormat("yyyy/MM/dd HH:mm:ss")
                        .format(new Date(Bukkit.getOfflinePlayer(member).getLastPlayed())))
                .replaceLore("&", "§");
    }

    public ItemsBase getClan(Player player, String clan_name, boolean home) {
        List<String> members = SQLiteUtility.member_clan.entrySet()
                .stream()
                .filter(o -> o.getValue().equals(clan_name))
                .map(Map.Entry::getKey)
                .toList();

        return new ItemsBase(player, this, "clan_"+clan_name,
                Optional.ofNullable(Clan.getBanner(clan_name)).orElse(
                        new ItemStack(Utility.configItem("gui.default_clan_banner"))), "") {
                    @Override
                    public void handleClick(@NotNull ClickType clickType,
                                            @NotNull Player player,
                                            @NotNull InventoryClickEvent inventoryClickEvent,
                                            String id) {
                        if (!home) return;
                        String clan;
                        if ((clan = Member.getClan(player.getName())) != null &&
                                Clan.getLeader(clan).equals(player.getName())) {
                            player.closeInventory();
                            ClanGUI gui = new ClanGUI(player);
                            gui.clanSettings(player, clan);
                            gui.display(Utility.lang(player, "gui.clan_settings_title"));
                        }
                    }
                }
            .setTranslatedLore("home.clan")
            .setTranslatedName("home.clan")
            .replaceLore("&", "§")
            .replaceName("&", "§")
            .replaceName("{clan_name}", Utility.hex(Clan.getTag(clan_name)))
            .replaceLore("{clan_leader}", Clan.getLeader(clan_name))
            .replaceLore("{clan_created_at}", Clan.getCreatedAt(clan_name))
            .replaceLore("{clan_members_online}", String.valueOf(members.stream().filter(o -> Bukkit.getPlayer(o) != null).count()))
            .replaceLore("{clan_members_total}", String.valueOf(members.size()))
            .replaceLore("{clan_max_members}", String.valueOf(Clan.getMax_player(clan_name)))
            .replaceLore("{clan_kdr}", String.valueOf((int) members.stream().mapToInt(Member::getKDR).average().orElse(0d)))
            .replaceLore("{clan_enemy_kills}", String.valueOf(members.stream().mapToInt(Member::getKillsEnemy).sum()))
            .replaceLore("{clan_neutral_kills}", String.valueOf(members.stream().mapToInt(Member::getKillsNeutral).sum()))
            .replaceLore("{clan_noclan_kills}", String.valueOf(members.stream().mapToInt(Member::getKillsNoclan).sum()))
            .replaceLore("{clan_kills}", String.valueOf(members.stream().mapToInt(Member::getKills).sum()))
            .replaceLore("{clan_enemy_deaths}", String.valueOf(members.stream().mapToInt(Member::getDeathsEnemy).sum()))
            .replaceLore("{clan_neutral_deaths}", String.valueOf(members.stream().mapToInt(Member::getDeathsNeutral).sum()))
            .replaceLore("{clan_noclan_deaths}", String.valueOf(members.stream().mapToInt(Member::getDeathsNoclan).sum()))
            .replaceLore("{clan_deaths}", String.valueOf(members.stream().mapToInt(Member::getDeaths).sum()))
            .replaceLore("{clan_tax}", String.valueOf(Clan.getTax(clan_name)))
            .replaceLore("{clan_description}", Utility.hex(Clan.getDescription(clan_name)))
            .replaceLore("{clan_allies_1}", getItem(Clan.getAllies(clan_name), -1).orElse("-"))
            .replaceLore("{clan_allies_2}", getItem(Clan.getAllies(clan_name), -2).orElse("-"))
            .replaceLore("{clan_allies_3}", getItem(Clan.getAllies(clan_name), -3).orElse("-"))
            .replaceLore("{clan_enemies_1}", getItem(Clan.getEnemies(clan_name), -1).orElse("-"))
            .replaceLore("{clan_enemies_2}", getItem(Clan.getEnemies(clan_name), -2).orElse("-"))
            .replaceLore("{clan_enemies_3}", getItem(Clan.getEnemies(clan_name), -3).orElse("-"));
    }

    public void home(Player player) {
        gui = Gui.empty(9, 3);

        gui.setItem(Utility.configPos("gui.pos.home_player"), getMember(player, player.getName()));

        if (Member.getClan(player.getName()) == null) {
            gui.setItem(Utility.configPos("gui.pos.home_clan"), new ItemsBase(player, this, "clan", Utility.configItem("gui.no_clan_banner")) {
                @Override
                public void handleClick(@NotNull ClickType clickType, @NotNull Player player, @NotNull InventoryClickEvent inventoryClickEvent, String id) {
                    ClanGUI gui = new ClanGUI(player);
                    gui.createClan(player);
                }
            }
                    .setTranslatedLore("home.clan_null")
                    .setTranslatedName("home.clan_null")
                    .replaceLore("&", "§")
                    .replaceName("&", "§"));
        } else {
            String clan_name = Member.getClan(player.getName());
            gui.setItem(Utility.configPos("gui.pos.home_clan"), getClan(player, clan_name, true));
        }

        gui.setItem(Utility.configPos("gui.pos.home_leave"), new ItemsBase(player, this, "leave",
                        new ItemStack(Utility.configItem("gui.leave_clan")), "") {
                    @Override
                    public void handleClick(@NotNull ClickType clickType, @NotNull Player player, @NotNull InventoryClickEvent inventoryClickEvent, String id) {
                        String clan;
                        if ((clan = Member.getClan(player.getName())) != null) {
                            if (!Clan.getLeader(clan).equals(player.getName())) {
                                Clan.kick(clan, player.getName());
                                player.sendMessage(Utility.hex(prefix + "&aВы покинули клан"));
                                player.closeInventory();
                            }
                        }
                    }
                }
                        .setTranslatedLore("home.leave")
                        .setTranslatedName("home.leave")
                        .replaceLore("&", "§")
                        .replaceName("&", "§")
        );

        gui.setItem(Utility.configPos("gui.pos.home_help"), new ItemsBase(player, this, "help",
                        new ItemStack(Utility.configItem("gui.help_commands")), "") {
                    @Override
                    public void handleClick(@NotNull ClickType clickType, @NotNull Player player, @NotNull InventoryClickEvent inventoryClickEvent, String id) {
                        player.sendMessage(Utility.hex(Utility.lang(player, "help_msg")));
                        player.closeInventory();
                    }
                }
                        .setTranslatedLore("home.help")
                        .setTranslatedName("home.help")
                        .replaceLore("&", "§")
                        .replaceName("&", "§")
        );

        gui.setItem(Utility.configPos("gui.pos.home_killers_list"), new ItemsBase(player, this, "killers",
                        new ItemStack(Utility.configItem("gui.killers_list")), "") {
                    @Override
                    public void handleClick(@NotNull ClickType clickType, @NotNull Player player, @NotNull InventoryClickEvent inventoryClickEvent, String id) {
                        player.closeInventory();
                        openKillersList(player);
                    }
                }
                        .setTranslatedLore("home.killers_list")
                        .setTranslatedName("home.killers_list")
                        .replaceLore("&", "§")
                        .replaceName("&", "§")
        );

        gui.setItem(Utility.configPos("gui.pos.home_clans_list"), new ItemsBase(player, this, "clans_list",
                        new ItemStack(Utility.configItem("gui.clans_list")), "") {
                    @Override
                    public void handleClick(@NotNull ClickType clickType, @NotNull Player player, @NotNull InventoryClickEvent inventoryClickEvent, String id) {
                        player.closeInventory();
                        openClansList(player);
                    }
                }
                        .setTranslatedLore("home.clans_list")
                        .setTranslatedName("home.clans_list")
                        .replaceLore("&", "§")
                        .replaceName("&", "§")
        );
    }

    public void clanSettings(Player player, String clan_name) {
        gui = Gui.empty(9, 6);

        gui.setItem(Utility.configPos("gui.pos.settings_back"), new ItemsBase(player, this, "back", Utility.configItem("gui.back")) {
            @Override
            public void handleClick(@NotNull ClickType clickType,
                                    @NotNull Player player,
                                    @NotNull InventoryClickEvent inventoryClickEvent,
                                    String id) {
                player.closeInventory();
                ClanGUI gui = new ClanGUI(player);
                gui.home(player);
                gui.display(Utility.lang(player, "gui.title"));
            }
        }
            .setTranslatedLore("home.back")
            .setTranslatedName("home.back")
            .replaceLore("&", "§")
            .replaceName("&", "§"));

        gui.setItem(Utility.configPos("gui.pos.settings_clan"), getClan(player, clan_name, false));

        gui.setItem(Utility.configPos("gui.pos.settings_players_list"), new ItemsBase(player, this, "players_list", Utility.configItem("gui.players_list")) {
            @Override
            public void handleClick(@NotNull ClickType clickType,
                                    @NotNull Player player,
                                    @NotNull InventoryClickEvent inventoryClickEvent,
                                    String id) {
                player.closeInventory();

                List<String> members = SQLiteUtility.member_clan.entrySet().stream()
                        .filter(o -> o.getValue().equals(clan_name))
                        .map(Map.Entry::getKey).toList();

                ShowList.display(player, Utility.lang(player, "gui.players_list_title"), (s,e,p) -> {
                    if (s >= members.size()) return List.of();
                    return members.subList(Math.max(s,0), Math.min(e,members.size())).stream()
                            .map(o -> getMember(player, o)).toList();
                }, 0, o -> {
                    ClanGUI gui = new ClanGUI(player);
                    gui.clanSettings(player, clan_name);
                    gui.display(Utility.lang(player, "gui.clan_settings_title"));
                }, o -> {}, 6);
            }
        }
                .setTranslatedLore("home.players_list")
                .setTranslatedName("home.players_list")
                .replaceLore("&", "§")
                .replaceName("&", "§"));

        gui.setItem(Utility.configPos("gui.pos.settings_ranks"), new ItemsBase(player, this, "ranks",
                Utility.configItem("gui.edit_ranks")) {
            @Override
            public void handleClick(@NotNull ClickType clickType,
                                    @NotNull Player player,
                                    @NotNull InventoryClickEvent inventoryClickEvent,
                                    String id) {
                player.closeInventory();

                openRanksEditor(player, clan_name);
            }
        }
                .setTranslatedLore("home.ranks")
                .setTranslatedName("home.ranks")
                .replaceLore("&", "§")
                .replaceName("&", "§"));


        gui.setItem(Utility.configPos("gui.pos.settings_rename"), new ItemsBase(player, this, "rename", Utility.configItem("gui.rename")) {
            @Override
            public void handleClick(@NotNull ClickType clickType,
                                    @NotNull Player player,
                                    @NotNull InventoryClickEvent inventoryClickEvent,
                                    String id) {
                player.closeInventory();

                if (Main.getEconomy().getBalance(player) < Utility.configInt("change_name_money") || player.getLevel() < Utility.configInt("change_name_levels")) {
                    player.sendMessage(Utility.hex(prefix + "&aУ вас недостаточно валюты или уровней опыта для изменения названия - " + Utility.configInt("change_name_money") + " монет и " + Utility.configInt("change_name_levels") + " уровней"));
                    return;
                }

                ClanGUI clanGUI = new ClanGUI(player);

                Gui gui2 = Gui.empty(3, 1);
                gui2.applyStructure(new Structure("..."));
                gui2.setItem(0, 0, new ItemsBase(player, clanGUI, "name", new ItemStack(Material.LIME_STAINED_GLASS), clan_name));
                clanGUI.gui = gui2;

                clanGUI.displayAnvil("Название клана", a -> {
                    gui2.setItem(2, 0, new ItemsBase(player, clanGUI, "name", new ItemStack(Material.LIME_STAINED_GLASS), a.replace(" ", "_")) {
                        @Override
                        public void handleClick(@NotNull ClickType clickType, @NotNull Player player, @NotNull InventoryClickEvent inventoryClickEvent, String id) {
                            String o = a.replace(" ", "_");

                            if (Clan.hasClanName(o)) {
                                player.sendMessage(Utility.hex(prefix + "&aТакое название клана уже используется!"));
                                return;
                            }

                            if (Main.getEconomy().getBalance(player) < Utility.configInt("change_name_money") ||
                                    player.getLevel() < Utility.configInt("change_name_levels")) {
//                                player.closeInventory();
                                return;
                            }

                            Main.getEconomy().withdrawPlayer(player, Utility.configInt("change_name_money"));
                            player.setLevel(player.getLevel() - Utility.configInt("change_name_levels"));

                            Clan.setClanName(clan_name, o);
                            player.closeInventory();
                            ClanGUI gui = new ClanGUI(player);
                            gui.clanSettings(player, o);
                            gui.display(Utility.lang(player, "gui.clan_settings_title"));

                            player.sendMessage(Utility.hex(prefix + "&aНазвание установлено!"));
                        }
                    });
                });
            }
        }
                .setTranslatedLore("home.rename")
                .setTranslatedName("home.rename")
                .replaceLore("&", "§")
                .replaceName("&", "§"));

        gui.setItem(Utility.configPos("gui.pos.settings_allies_list"), new ItemsBase(player, this, "allies", Utility.configItem("gui.allies")) {
            @Override
            public void handleClick(@NotNull ClickType clickType,
                                    @NotNull Player player,
                                    @NotNull InventoryClickEvent inventoryClickEvent,
                                    String id) {
                player.closeInventory();

                List<String> allies = Clan.getAllies(clan_name);

                ShowList.display(player, Utility.lang(player, "gui.allies_list_title"), (s,e,p) -> {
                    if (s >= allies.size()) return List.of();
                    return allies.subList(Math.max(s,0), Math.min(e,allies.size())).stream()
                            .map(o -> getClan(player, o, false)).toList();
                }, 0, o -> {
                    ClanGUI gui = new ClanGUI(player);
                    gui.clanSettings(player, clan_name);
                    gui.display(Utility.lang(player, "gui.clan_settings_title"));
                }, o -> {}, 6);
            }
        }
                .setTranslatedLore("home.allies_list")
                .setTranslatedName("home.allies_list")
                .replaceLore("&", "§")
                .replaceName("&", "§"));

        gui.setItem(Utility.configPos("gui.pos.settings_rival_list"), new ItemsBase(player, this, "rival", Utility.configItem("gui.rival")) {
            @Override
            public void handleClick(@NotNull ClickType clickType,
                                    @NotNull Player player,
                                    @NotNull InventoryClickEvent inventoryClickEvent,
                                    String id) {
                player.closeInventory();

                List<String> rival = Clan.getEnemies(clan_name);

                ShowList.display(player, Utility.lang(player, "gui.rival_list_title"), (s,e,p) -> {
                    if (s >= rival.size()) return List.of();
                    return rival.subList(Math.max(s,0), Math.min(e,rival.size())).stream()
                            .map(o -> getClan(player, o, false)).toList();
                }, 0, o -> {
                    ClanGUI gui = new ClanGUI(player);
                    gui.clanSettings(player, clan_name);
                    gui.display(Utility.lang(player, "gui.clan_settings_title"));
                }, o -> {}, 6);
            }
        }
                .setTranslatedLore("home.rival_list")
                .setTranslatedName("home.rival_list")
                .replaceLore("&", "§")
                .replaceName("&", "§"));

        gui.setItem(Utility.configPos("gui.pos.settings_transfer_clan"), new ItemsBase(player, this, "transfer_clan", Utility.configItem("gui.transfer_clan")) {
            @Override
            public void handleClick(@NotNull ClickType clickType,
                                    @NotNull Player player,
                                    @NotNull InventoryClickEvent inventoryClickEvent,
                                    String id) {
                player.closeInventory();

                player.sendMessage(Utility.hex(prefix + "&aНапишите ник нового руководителя в чат (либо НЕТ)"));

                AtomicBoolean completed = new AtomicBoolean(false);

                Listener listener = new Listener() {
                    @EventHandler
                    public void onChat(AsyncPlayerChatEvent event) {
                        if (completed.get()) return;

                        if (event.getPlayer().equals(player)) {
                            event.setCancelled(true);

                            String name = event.getMessage();

                            completed.set(true);

                            if (!name.equals("НЕТ") && SQLiteUtility.members.containsKey(name) && Bukkit.getPlayer(name) != null) {
                                if (TransferRequest.request.get(name) != null) {
                                    if (TransferRequest.request.get(name).equalsIgnoreCase(Clan.getUID(clan_name))) {
                                        player.sendMessage(Utility.hex(prefix + "&aВы уже отправили запрос этому игроку"));
                                        return;
                                    }
                                }
                                String clan = Member.getClan(name);
                                if (clan != null && !clan.equals(clan_name)) {
                                    player.sendMessage(Utility.hex(prefix + "&aВы не можете отправить запрос этому игроку"));
                                    return;
                                }
                                TransferRequest.addRequest(clan_name, name);
                                Bukkit.getPlayer(name).sendMessage(Utility.hex(prefix +
                                        "&aВам предложили стать лидером клана "+clan_name+"\n" +
                                        "&aДля того что бы принять запрос &2/clan transfer_accept\n" +
                                        "&aДля отклонения запроса - &2/clan transfer_deny"));
                                player.sendMessage(Utility.hex(prefix + "Вы предложили стать лидером клана, игроку - "+name));
                            } else {
                                player.sendMessage(Utility.hex(prefix + "&aКлан остался вашим"));
                            }
                        }
                    }
                };

                Bukkit.getPluginManager().registerEvents(listener, Main.getInstance());

                new BukkitRunnable() {
                    public void run() {
                        if (!completed.get()) {
                            player.sendMessage(Utility.hex(prefix + "&aКлан остался вашим"));
                            completed.set(true);
                            HandlerList.unregisterAll(listener);
                        }
                    }
                }.runTaskLater(Main.getInstance(), 20 * 60);
            }
        }
                .setTranslatedLore("home.transfer_clan")
                .setTranslatedName("home.transfer_clan")
                .replaceLore("&", "§")
                .replaceName("&", "§"));

        gui.setItem(Utility.configPos("gui.pos.settings_bank"), new ItemsBase(player, this, "bank", Utility.configItem("gui.bank")) {
            @Override
            public void handleClick(@NotNull ClickType clickType,
                                    @NotNull Player player,
                                    @NotNull InventoryClickEvent inventoryClickEvent,
                                    String id) {
                if (clickType.isLeftClick()) {
                    Clan.setAllowDeposit(clan_name, !Clan.getAllowDeposit(clan_name));
                } else if (clickType.isRightClick()) {
                    Clan.setAllowWithdraw(clan_name, !Clan.getAllowWithdraw(clan_name));
                }
                ClanGUI gui = new ClanGUI(player);
                gui.clanSettings(player, clan_name);
                gui.display(Utility.lang(player, "gui.clan_settings_title"));
            }
        }
            .setTranslatedLore("home.bank")
            .setTranslatedName("home.bank")
            .replaceLore("&", "§")
            .replaceName("&", "§")
            .replaceLore("{bank_balance}", String.valueOf(Clan.getCash(clan_name)))
            .replaceLore("{bank_allow_withdraw}", Clan.getAllowWithdraw(clan_name) ? "вкл" : "выкл")
            .replaceLore("{bank_allow_deposit}", Clan.getAllowDeposit(clan_name) ? "вкл" : "выкл")
            .replaceName("{bank_balance}", String.valueOf(Clan.getCash(clan_name))));

        gui.setItem(Utility.configPos("gui.pos.settings_add_place"), new ItemsBase(player, this, "add_place", Utility.configItem("gui.add_place")) {
            @Override
            public void handleClick(@NotNull ClickType clickType,
                                    @NotNull Player player,
                                    @NotNull InventoryClickEvent inventoryClickEvent,
                                    String id) {
                openConfirmation(player, () -> {
                    if (Clan.getCash(clan_name) < Utility.configInt("add_place_money")) {
                        player.sendMessage(Utility.hex(prefix + "&aУ клана недостаточно монет для добавления места - " + Utility.configInt("change_name_money") + " монет"));
                        return;
                    }

                    Clan.setCash(clan_name, String.valueOf(Clan.getCash(clan_name) - Utility.configInt("add_place_money")));
                    Clan.setMax_player(clan_name, String.valueOf(Clan.getMax_player(clan_name) + 1));
                    player.sendMessage(Utility.hex(prefix + "&aДобавлено еще одно место для участника: всего мест - "+Clan.getMax_player(clan_name)));

                    ClanGUI gui = new ClanGUI(player);
                    gui.clanSettings(player, clan_name);
                    gui.display(Utility.lang(player, "gui.clan_settings_title"));
                }, () -> {
                    ClanGUI gui = new ClanGUI(player);
                    gui.clanSettings(player, clan_name);
                    gui.display(Utility.lang(player, "gui.clan_settings_title"));
                });
            }
        }
        .setTranslatedLore("home.add_place")
        .setTranslatedName("home.add_place")
        .replaceLore("&", "§")
        .replaceName("&", "§"));

        gui.setItem(Utility.configPos("gui.pos.settings_remove_clan"), new ItemsBase(player, this, "remove_clan", Utility.configItem("gui.remove_clan")) {
            @Override
            public void handleClick(@NotNull ClickType clickType,
                                    @NotNull Player player,
                                    @NotNull InventoryClickEvent inventoryClickEvent,
                                    String id) {
                openConfirmation(player, () -> {
                    SQLiteUtility.delete(clan_name);
                    player.sendMessage(Utility.hex(prefix + "&aКлан удален"));
                    player.closeInventory();
                }, () -> {
                    ClanGUI gui = new ClanGUI(player);
                    gui.clanSettings(player, clan_name);
                    gui.display(Utility.lang(player, "gui.clan_settings_title"));
                });
            }
        }
        .setTranslatedLore("home.remove_clan")
        .setTranslatedName("home.remove_clan")
        .replaceLore("&", "§")
        .replaceName("&", "§"));
    }

    public void openRankPermsEditor(Player player, String clan_name, String rank_name, int page) {
        ShowList.display(player, Utility.lang(player, "gui.rank_edit_title"), (s,e,p) -> {
            if (s >= SQLiteUtility.RANK_PRETTY_PERMISSIONS.size()) return List.of();
            return SQLiteUtility.RANK_PRETTY_PERMISSIONS.subList(
                            Math.max(s,0), Math.min(e,SQLiteUtility.RANK_PRETTY_PERMISSIONS.size()))
                    .stream()
                    .map(x -> {
                        int index = SQLiteUtility.RANK_PRETTY_PERMISSIONS.indexOf(x);
                        boolean status = SQLiteUtility.getRank(clan_name, rank_name)[index];
                        return new ItemsBase(player, ClanGUI.this, "rank_perm_"+x,
                                Utility.configItem("gui.rank_perm"+
                                        (status ? "" : "_disabled"))) {
                            @Override
                            public void handleClick(@NotNull ClickType clickType,
                                                    @NotNull Player player,
                                                    @NotNull InventoryClickEvent inventoryClickEvent,
                                                    String id) {
                                SQLiteUtility.updateRank(clan_name, rank_name, y -> {
                                    y[index] = !y[index];
                                });
                                openRankPermsEditor(player, clan_name, rank_name, p);
                            }
                        }
                        .setTranslatedLore("home.rank_perm")
                        .setTranslatedName("home.rank_perm")
                        .replaceLore("&", "§")
                        .replaceName("&", "§")
                        .replaceLore("{rank_perm_name}", x)
                        .replaceName("{rank_perm_name}", x)
                        .replaceLore("{rank_perm_status}", status ? "разрешено" : "запрещено")
                        .replaceName("{rank_perm_status}", status ? "разрешено" : "запрещено");
                    }).toList();
        }, page, o -> {
            openRanksEditor(player, clan_name);
        }, gui -> {
            gui.setItem(Utility.configPos("gui.pos.ranks_remove_rank"),
                new ItemsBase(player, this, "remove_rank", Utility.configItem("gui.remove_rank")) {
                    @Override
                    public void handleClick(@NotNull ClickType clickType,
                                            @NotNull Player player,
                                            @NotNull InventoryClickEvent inventoryClickEvent,
                                            String id) {
                        SQLiteUtility.removeRank(clan_name, rank_name);
                        player.sendMessage(Utility.hex(prefix + "&aРанг удален"));
                        openRanksEditor(player, clan_name);
                    }
                }
                        .setTranslatedLore("home.remove_rank")
                        .setTranslatedName("home.remove_rank")
                        .replaceLore("&", "§")
                        .replaceName("&", "§"));

            gui.setItem(Utility.configPos("gui.pos.ranks_rename_rank"),
                new ItemsBase(player, this, "rename_rank", Utility.configItem("gui.rename_rank")) {
                    @Override
                    public void handleClick(@NotNull ClickType clickType,
                                            @NotNull Player player,
                                            @NotNull InventoryClickEvent inventoryClickEvent,
                                            String id) {
                        ClanGUI clanGUI = new ClanGUI(player);

                        Gui gui2 = Gui.empty(3, 1);
                        gui2.applyStructure(new Structure("..."));
                        gui2.setItem(0, 0, new ItemsBase(player, clanGUI, "rank_name", new ItemStack(Material.LIME_BANNER), ""));

                        clanGUI.gui = gui2;
                        clanGUI.displayAnvil("Название ранга", o -> gui2.setItem(2, 0, new ItemsBase(player, clanGUI, "rank_name", new ItemStack(Material.LIME_BANNER), o) {
                            @Override
                            public void handleClick(@NotNull ClickType clickType, @NotNull Player player, @NotNull InventoryClickEvent inventoryClickEvent, String id) {
                                if (SQLiteUtility.getRank(clan_name, o) != null) {
                                    player.sendMessage(Utility.hex(prefix + "&aРанг с таким названием уже существует"));
                                    return;
                                }

                                for (String member : Member.getMembers(clan_name)) {
                                    if (SQLiteUtility.members.get(member)[1].equals(rank_name)) {
                                        SQLiteUtility.setMemberRank(member, o);
                                    }
                                }

                                Boolean[] perms = SQLiteUtility.getRank(clan_name, rank_name);
                                SQLiteUtility.removeRank(clan_name, rank_name);
                                SQLiteUtility.addRank(clan_name, o, perms);

                                player.closeInventory();
                                openRanksEditor(player, clan_name);
                                player.sendMessage(Utility.hex(prefix + "&aРанг переименован"));
                            }
                        }));
                    }
                }
                .setTranslatedLore("home.rename_rank")
                .setTranslatedName("home.rename_rank")
                .replaceLore("&", "§")
                .replaceName("&", "§"));
        }, 3);
    }

    public void openRanksEditor(Player player, String clan_name) {
        List<String> ranks = SQLiteUtility.clan_ranks.keySet().stream()
                .filter(o -> o.startsWith(clan_name+" "))
                .map(o -> o.substring(clan_name.length()+1))
                .toList();

        ShowList.display(player, Utility.lang(player, "gui.ranks_title"), (s,e,p) -> {
            if (s >= ranks.size()) return List.of();
            System.out.println(s+" "+e);
            return ranks.subList(Math.max(s,0), Math.min(e,ranks.size())).stream()
                    .map(o -> new ItemsBase(player, this, "rank_"+o,
                            Utility.configItem("gui.rank")) {
                        @Override
                        public void handleClick(@NotNull ClickType clickType,
                                                @NotNull Player player,
                                                @NotNull InventoryClickEvent inventoryClickEvent,
                                                String id) {
                            openRankPermsEditor(player, clan_name, o, 0);
                        }
                    }
                    .setTranslatedLore("home.rank")
                    .setTranslatedName("home.rank")
                    .replaceLore("&", "§")
                    .replaceName("&", "§")
                    .replaceLore("{rank_name}", o)
                    .replaceName("{rank_name}", o)).toList();
        }, 0, o -> {
            ClanGUI gui = new ClanGUI(player);
            gui.clanSettings(player, clan_name);
            gui.display(Utility.lang(player, "gui.clan_settings_title"));
        }, gui -> {
            gui.setItem(Utility.configPos("gui.pos.ranks_create_rank"),
                new ItemsBase(player, this, "create_rank", Utility.configItem("gui.create_rank")) {
                    @Override
                    public void handleClick(@NotNull ClickType clickType,
                                            @NotNull Player player,
                                            @NotNull InventoryClickEvent inventoryClickEvent,
                                            String id) {
                        if (Main.getEconomy().getBalance(player) < Utility.configInt("create_rank_money") || player.getLevel() < Utility.configInt("create_rank_levels")) {
                            player.sendMessage(Utility.hex(prefix + "&aУ вас недостаточно валюты или уровней опыта для создания ранга - " + Utility.configInt("create_rank_money") + " монет и " + Utility.configInt("create_rank_levels") + " уровней"));
                            return;
                        }

                        ClanGUI clanGUI = new ClanGUI(player);

                        Gui gui2 = Gui.empty(3, 1);
                        gui2.applyStructure(new Structure("..."));
                        gui2.setItem(0, 0, new ItemsBase(player, clanGUI, "rank_name", new ItemStack(Material.LIME_BANNER), ""));

                        clanGUI.gui = gui2;
                        clanGUI.displayAnvil("Название ранга", o -> gui2.setItem(2, 0, new ItemsBase(player, clanGUI, "rank_name", new ItemStack(Material.LIME_BANNER), o) {
                            @Override
                            public void handleClick(@NotNull ClickType clickType, @NotNull Player player, @NotNull InventoryClickEvent inventoryClickEvent, String id) {
                                if (o.isEmpty() || Main.getEconomy().getBalance(player) < Utility.configInt("create_rank_money") ||
                                        player.getLevel() < Utility.configInt("create_rank_levels")) {
                                    return;
                                }

                                if (SQLiteUtility.getRank(clan_name, o) != null) {
                                    player.sendMessage(Utility.hex(prefix + "&aРанг с таким названием уже существует"));
                                    return;
                                }

                                Main.getEconomy().withdrawPlayer(player, Utility.configInt("create_rank_money"));
                                player.setLevel(player.getLevel() - Utility.configInt("create_rank_levels"));

                                SQLiteUtility.addRank(clan_name, o, SQLiteUtility.fillPerms(false));
                                player.closeInventory();
                                openRanksEditor(player, clan_name);
                                player.sendMessage(Utility.hex(prefix + "&aРанг создан"));
                            }
                        }));
                    }
                }
                .setTranslatedLore("home.create_rank")
                .setTranslatedName("home.create_rank")
                .replaceLore("&", "§")
                .replaceName("&", "§"));
        }, 3);
    }

    public static void openConfirmation(Player player, Runnable confirm, Runnable cancel) {
        ClanGUI clanGUI = new ClanGUI(player);
        Gui gui = Gui.empty(9, 3);

        gui.setItem(3, 1, new ItemsBase(player, clanGUI, "confirm", Utility.configItem("gui.done")) {
            @Override
            public void handleClick(@NotNull ClickType clickType,
                                    @NotNull Player player,
                                    @NotNull InventoryClickEvent inventoryClickEvent,
                                    String id) {
                player.closeInventory();
                confirm.run();
            }
        }
        .setTranslatedName("home.done")
        .replaceName("&", "§"));

        gui.setItem(5, 1, new ItemsBase(player, clanGUI, "back", Utility.configItem("gui.back")) {
            @Override
            public void handleClick(@NotNull ClickType clickType,
                                    @NotNull Player player,
                                    @NotNull InventoryClickEvent inventoryClickEvent,
                                    String id) {
                player.closeInventory();
                cancel.run();
            }
        }
        .setTranslatedLore("home.back")
        .setTranslatedName("home.back")
        .replaceLore("&", "§")
        .replaceName("&", "§"));

        clanGUI.gui = gui;
        clanGUI.display(Utility.lang(player,"gui.confirmation_title"));
    }

    public void openKillersList(Player player) {
        List<String> members = new ArrayList<>(SQLiteUtility.members.keySet().stream().sorted(Comparator.comparingInt(Member::getKDR)).toList());
        Collections.reverse(members);

        ShowList.display(player, Utility.lang(player, "gui.killers_list_title"), (s,e,p) -> {
            if (s >= members.size()) return List.of();
            return members.subList(Math.max(s,0), Math.min(e,members.size())).stream()
                    .map(o -> getMember(player, o)).toList();
        }, 0, o -> {
            ClanGUI gui = new ClanGUI(player);
            gui.home(player);
            gui.display(Utility.lang(player, "gui.title"));
        }, o -> {}, 6);
    }

    public void openClansList(Player player) {
        List<String> clans = new ArrayList<>(SQLiteUtility.clans.keySet().stream().sorted(Comparator.comparingInt(o -> (int) Member.getMembers(o).stream().mapToInt(Member::getKDR).average().orElse(0))).toList());
        Collections.reverse(clans);

        ShowList.display(player, Utility.lang(player, "gui.clans_list_title"), (s,e,p) -> {
            if (s >= clans.size()) return List.of();
            return clans.subList(Math.max(s,0), Math.min(e,clans.size())).stream()
                    .map(o -> getClan(player, o, false)).toList();
        }, 0, o -> {
            ClanGUI gui = new ClanGUI(player);
            gui.home(player);
            gui.display(Utility.lang(player, "gui.title"));
        }, o -> {}, 6);
    }

    public void settings(Player player) {
        gui = Gui.empty(9, 3);
        gui.applyStructure(new Structure(
                "####.####",
                "#.......#",
                "####.###.")
                .addIngredient('#', voidFill)
        );

        if (SQLiteUtility.member_clan.containsKey(p.getName())) {
            String clanName = SQLiteUtility.member_clan.get(p.getName());
            gui.setItem(2, 1, Settings.message(this, player));
            gui.setItem(3, 1, Settings.status(this, player));
            gui.setItem(4, 0, Settings.social(this, player));
            gui.setItem(4, 1, Settings.pvp(this, player, clanName));
            gui.setItem(4, 2, Settings.rename(this, player));
            gui.setItem(5, 1, Settings.type(this, player, clanName));
            gui.setItem(6, 1, Settings.setrole(this, player));

            gui.setItem(8, 2, Root.go_back(this, player));
        }
    }

    public void createClan(Player player) {
        if (Main.getEconomy().getBalance(player) < Utility.configInt("create_clan_money") || player.getLevel() < Utility.configInt("create_clan_levels")) {
            player.sendMessage(Utility.hex(prefix + "&aУ вас недостаточно валюты или уровней опыта для создания клана - " + Utility.configInt("create_clan_money") + " монет и " + Utility.configInt("create_clan_levels") + " уровней"));
            return;
        }

        gui = Gui.empty(3, 1);
        gui.applyStructure(new Structure("..."));
        gui.setItem(0, 0, new ItemsBase(player, this, "clan_name", new ItemStack(Material.LIME_BANNER), ""));

        displayAnvil("Название клана", a -> gui.setItem(2, 0, new ItemsBase(player, this, "clan_name", new ItemStack(Material.LIME_BANNER), a.replace(" ", "_")) {
            @Override
            public void handleClick(@NotNull ClickType clickType, @NotNull Player player, @NotNull InventoryClickEvent inventoryClickEvent, String id) {
                String o = a.replace(" ", "_");

                if (Clan.hasClanName(o)) {
                    player.sendMessage(Utility.hex(prefix + "&aТакое название клана уже используется!"));
                    return;
                }

                if (o.length() < 3 || Main.getEconomy().getBalance(player) < Utility.configInt("create_clan_money") ||
                        player.getLevel() < Utility.configInt("create_clan_levels")) {
                    return;
                }

                Main.getEconomy().withdrawPlayer(player, Utility.configInt("create_clan_money"));
                player.setLevel(player.getLevel() - Utility.configInt("create_clan_levels"));

                SQLiteUtility.create(o, player.getName());
                player.closeInventory();
                ClanGUI gui = new ClanGUI(player);
                gui.home(player);
                gui.display(Utility.lang(player, "gui.title"));
            }
        }));
    }

    public Message message(Player player) {
        gui = Gui.empty(3, 1);
        gui.applyStructure(new Structure(
                "...")
        );
        if (SQLiteUtility.member_clan.containsKey(p.getName())) {
            String clanName = SQLiteUtility.member_clan.get(p.getName());
            gui.setItem(0, 0, Message.oldMessage(this, player, Clan.getMessage(clanName)));
        }
        Message newMessage = Message.newMessage(this, player);
        gui.setItem(2, 0, newMessage);
        return newMessage;
    }

    public void description(Player player, String clan_name) {
        if (Main.getEconomy().getBalance(player) < Utility.configInt("change_description_money") || player.getLevel() < Utility.configInt("change_description_levels")) {
            player.sendMessage(Utility.hex(prefix + "&aУ вас недостаточно валюты или уровней опыта для изменения описания - " + Utility.configInt("change_description_money") + " монет и " + Utility.configInt("change_description_levels") + " уровней"));
            return;
        }

        gui = Gui.empty(3, 1);
        gui.applyStructure(new Structure("..."));
        gui.setItem(0, 0, new ItemsBase(player, this, "description", new ItemStack(Material.LIME_STAINED_GLASS), Clan.getDescription(clan_name)));

        displayAnvil("Описание клана", o -> {
            gui.setItem(2, 0, new ItemsBase(player, this, "description", new ItemStack(Material.LIME_STAINED_GLASS), Utility.hex(o)) {
                @Override
                public void handleClick(@NotNull ClickType clickType, @NotNull Player player, @NotNull InventoryClickEvent inventoryClickEvent, String id) {
                    if (Main.getEconomy().getBalance(player) < Utility.configInt("change_description_money") ||
                            player.getLevel() < Utility.configInt("change_description_levels")) {
//                        player.closeInventory();
                        return;
                    }

                    if (o.length() > Utility.configInt("max_description_length")) {
                        player.sendMessage(Utility.hex(prefix + "&aСлишком длинное описание - максимально: " + Utility.configInt("max_description_length") + " символов"));
//                        player.closeInventory();
                        return;
                    }

                    Main.getEconomy().withdrawPlayer(player, Utility.configInt("change_description_money"));
                    player.setLevel(player.getLevel() - Utility.configInt("change_description_levels"));

                    Clan.setDescription(clan_name, o);
                    player.closeInventory();

                    player.sendMessage(Utility.hex(prefix + "&aОписание установлено!"));
                }
            });
        });
    }

    public Status status(Player player) {
        gui = Gui.empty(3, 1);
        gui.applyStructure(new Structure(
                "...")
        );
        if (SQLiteUtility.member_clan.containsKey(p.getName())) {
            String clanName = SQLiteUtility.member_clan.get(p.getName());
            gui.setItem(0, 0, Status.oldStatus(this, player, Clan.getStatus(clanName)));
        }
        Status newStatus = Status.newStatus(this, player);
        gui.setItem(2, 0, newStatus);
        return newStatus;

    }

    public Social social(Player player) {
        gui = Gui.empty(3, 1);
        gui.applyStructure(new Structure(
                "...")
        );
        if (SQLiteUtility.member_clan.containsKey(p.getName())) {
            String clanName = SQLiteUtility.member_clan.get(p.getName());
            gui.setItem(0, 0, Social.oldSocial(this, player, Clan.getSocial(clanName)));
        }
        Social newSocial = Social.newSocial(this, player);
        gui.setItem(2, 0, newSocial);
        return newSocial;
    }

    public Rename rename(Player player) {
        gui = Gui.empty(3, 1);
        gui.applyStructure(new Structure(
                "...")
        );
        if (SQLiteUtility.member_clan.containsKey(p.getName())) {
            String clanName = SQLiteUtility.member_clan.get(p.getName());
            gui.setItem(0, 0, Rename.oldMessage(this, player, clanName));
        }
        Rename newSocial = Rename.newMessage(this, player);
        gui.setItem(2, 0, newSocial);
        return newSocial;

    }

    public void displayAnvil(String title) {
        window = AnvilWindow.single()
                .setViewer(p)
                .setGui(gui)
                .setTitle(title)
                .build();
        window.open();
    }

    public void displayAnvil(String title, Consumer<String> callback) {
        window = AnvilWindow.single()
                .setViewer(p)
                .setGui(gui)
                .setTitle(title)
                .addRenameHandler(callback)
                .build();
        window.open();
    }
}
