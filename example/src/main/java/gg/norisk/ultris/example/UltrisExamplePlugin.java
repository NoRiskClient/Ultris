package gg.norisk.ultris.example;

import gg.norisk.ultris.bukkit.UltrisBukkitApi;
import gg.norisk.ultris.bukkit.NrcBukkitPlayer;
import gg.norisk.ultris.packet.c2s.AckPacket;
import gg.norisk.ultris.packet.c2s.InputbarResponsePacket;
import gg.norisk.ultris.packet.c2s.PlayerActionPacket;
import gg.norisk.ultris.packet.c2s.ScreenActionPacket;
import gg.norisk.ultris.packet.model.Coordinates;
import gg.norisk.ultris.packet.model.Dimension;
import gg.norisk.ultris.packet.model.Module;
import gg.norisk.ultris.packet.model.TeamMember;
import gg.norisk.ultris.packet.model.UiAlign;
import gg.norisk.ultris.packet.model.ToastType;
import gg.norisk.ultris.packet.s2c.BorderPacket;
import gg.norisk.ultris.packet.s2c.BorderResetPacket;
import gg.norisk.ultris.packet.s2c.CooldownPacket;
import gg.norisk.ultris.packet.s2c.GlowPacket;
import gg.norisk.ultris.packet.s2c.GlowResetPacket;
import gg.norisk.ultris.packet.s2c.MarkerPacket;
import gg.norisk.ultris.packet.s2c.PacketEnrichmentPacket;
import gg.norisk.ultris.packet.s2c.ServerRulesPacket;
import gg.norisk.ultris.packet.s2c.TeamPacket;
import gg.norisk.ultris.packet.s2c.WaypointPacket;
import gg.norisk.ultris.packet.s2c.WaypointResetPacket;
import gg.norisk.ultris.packet.s2c.WheelResetPacket;
import gg.norisk.ultris.packet.s2c.MarkerResetPacket;
import gg.norisk.ultris.packet.s2c.GamemodePacket;
import gg.norisk.ultris.packet.s2c.InputbarPacket;
import gg.norisk.ultris.packet.s2c.ModuleDeactivatePacket;
import gg.norisk.ultris.packet.s2c.ScreenClosePacket;
import gg.norisk.ultris.packet.s2c.ScreenPacket;
import gg.norisk.ultris.packet.s2c.ToastPacket;
import gg.norisk.ultris.packet.s2c.WheelPacket;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.awt.Color;
import java.util.List;
import java.util.Locale;

public final class UltrisExamplePlugin extends JavaPlugin implements Listener {

    private UltrisBukkitApi api;

    @Override
    public void onEnable() {
        api = UltrisBukkitApi.get();
        getServer().getPluginManager().registerEvents(this, this);
        api.on(AckPacket.class, (player, ack) -> getLogger().info(player.uuid() + " acked a request"));
        api.on(InputbarResponsePacket.class, (player, response) ->
                getLogger().info(player.uuid() + " answered an inputbar outside of a request: " + response));
        api.on(ScreenActionPacket.class, this::screenAction);
        api.on(PlayerActionPacket.class, (player, action) -> getLogger().info(player.uuid() + " " + action));
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        api.getNrc(event.getPlayer()).thenAccept(optionalPlayer -> optionalPlayer.ifPresent(player -> {
            getLogger().info(player.player().getName() + " joined with NoRisk Client " + player.handshake().clientVersion()
                    + " on " + player.handshake().loader() + " " + player.handshake().minecraftVersion());
            player.send(new ToastPacket("Ultris", "Handshake complete, protocol " + player.protocolVersion(), true, true, player.uuid(), ToastType.SUCCESS));
        }));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sender.sendMessage("/nrcapi <toast|gamemode|modules|wheel|inputbar|marker|mods|screen|plus|glow|cooldown|waypoint|team|rules|enrich|border|reset|all>");
            return true;
        }
        if (!(sender instanceof Player bukkitPlayer)) {
            sender.sendMessage("Players only");
            return true;
        }
        String sub = args[0].toLowerCase(Locale.ROOT);
        api.getNrc(bukkitPlayer).thenAccept(opt -> {
            if (opt.isEmpty()) {
                getServer().getScheduler().runTask(this, () -> sender.sendMessage("You are not connected with a NoRisk Client that finished the handshake"));
                return;
            }
            NrcBukkitPlayer player = opt.get();
            getServer().getScheduler().runTask(this, () -> {
                switch (sub) {
                    case "toast" -> toast(player);
                    case "gamemode" -> player.send(new GamemodePacket(args.length > 1 ? String.join(" ", List.of(args).subList(1, args.length)) : "Bedwars"));
                    case "modules" -> player.send(new ModuleDeactivatePacket(List.of(Module.FULL_BRIGHT, Module.ZOOM, Module.FREE_LOOK)));
                    case "wheel" -> {
                        player.send(new WheelPacket("Spawn", "/spawn"));
                        player.send(new WheelPacket("Ping", "/nrcapi toast"));
                    }
                    case "inputbar" -> inputbar(player);
                    case "marker" -> marker(player);
                    case "mods" -> player.mods().thenAccept(mods -> mods.forEach(mod -> sender.sendMessage(mod.id() + " " + mod.version() + " " + mod.type())));
                    case "screen" -> screen(player, args.length > 1 ? args[1] : "https://www.gstatic.com/webp/gallery/1.webp");
                    case "plus" -> sender.sendMessage("NoRisk Client+: " + player.hasNrcPlus());
                    case "glow" -> glow(player);
                    case "cooldown" -> player.send(new CooldownPacket("pearl", "Ender Pearl", 15_000, "minecraft:ender_pearl"));
                    case "waypoint" -> player.send(new WaypointPacket("spawn", "Spawn", coordinates(player.player().getWorld().getSpawnLocation()), dimension(player.player()), new Color(85, 255, 85)));
                    case "team" -> team(player);
                    case "rules" -> player.send(new ServerRulesPacket(1.0, true));
                    case "enrich" -> player.send(new PacketEnrichmentPacket(true));
                    case "border" -> border(player);
                    case "reset" -> {
                        player.send(new GlowResetPacket());
                        player.send(new WaypointResetPacket());
                        player.send(new TeamPacket(List.of()));
                        player.send(new ServerRulesPacket(null, false));
                        player.send(new PacketEnrichmentPacket(false));
                        player.send(new BorderResetPacket());
                        player.send(new WheelResetPacket());
                        player.send(new MarkerResetPacket());
                    }
                    case "all" -> {
                        toast(player);
                        player.send(new GamemodePacket("Bedwars"));
                        player.send(new ModuleDeactivatePacket(List.of(Module.FULL_BRIGHT, Module.ZOOM)));
                        player.send(new WheelPacket("Spawn", "/spawn"));
                        marker(player);
                        inputbar(player);
                    }
                    default -> sender.sendMessage("Unknown packet " + sub);
                }
            });
        });
        return true;
    }

    private void toast(NrcBukkitPlayer player) {
        Player bukkitPlayer = player.player();
        player.send(new ToastPacket("Hello " + bukkitPlayer.getName(), "This toast came from the server", true, true, player.uuid(), ToastType.INFO));
    }

    private void inputbar(NrcBukkitPlayer player) {
        Player bukkitPlayer = player.player();
        player.request(new InputbarPacket("What is your favourite server?", "Type a server name", 32), InputbarResponsePacket.class)
                .thenAccept(response -> getServer().getScheduler().runTask(this, () -> {
                    if (response.canceled()) {
                        bukkitPlayer.sendMessage("You canceled the prompt");
                    } else {
                        bukkitPlayer.sendMessage("You typed: " + response.input());
                    }
                }))
                .exceptionally(t -> {
                    getServer().getScheduler().runTask(this, () -> bukkitPlayer.sendMessage("No answer: " + t.getMessage()));
                    return null;
                });
    }

    private void screen(NrcBukkitPlayer player, String imageUrl) {
        player.send(ScreenPacket.builder("example")
                .title("Ultris Shop")
                .width(300)
                .page("shop", "Shop", page -> page
                        .image(imageUrl, 200, 150)
                        .row(row -> row.item("minecraft:diamond", "Diamond").text("Diamond", new Color(85, 255, 255)).button("buy_diamond", "Buy", "50 coins each"))
                        .row(row -> row.item("minecraft:golden_apple", "Golden Apple").text("Golden Apple", new Color(255, 170, 0)).button("buy_apple", "Buy", "20 coins each"))
                        .divider("Order")
                        .slider("amount", "Amount", 1, 64, 1, 1)
                        .dropdown("payment", List.of("Coins", "Gems"), "Coins")
                        .checkbox("gift", "Gift wrap", false)
                        .progress(0.35, "Daily limit", new Color(85, 255, 85))
                        .navigate("Settings", "settings").align(UiAlign.RIGHT).fixedWidth(80))
                .page("settings", "Settings", page -> page
                        .text("Rendered by the client", new Color(85, 212, 255))
                        .input("name", "Your name", 16)
                        .checkbox("notify", "Notify me about sales", true)
                        .spacer(4)
                        .row(UiAlign.RIGHT, 6, row -> row.navigate("Back", "shop").button("greet", "Greet me").button("close", "Close")))
                .build());
    }

    private void screenAction(NrcBukkitPlayer player, ScreenActionPacket action) {
        if (!"example".equals(action.screen()) || action.closed()) {
            return;
        }
        if ("close".equals(action.element())) {
            player.send(new ScreenClosePacket("example"));
            return;
        }
        String message = "greet".equals(action.element())
                ? "Hello " + action.inputs().getOrDefault("name", "")
                : action.element() + " on " + action.page() + " with " + action.inputs();
        getServer().getScheduler().runTask(this, () -> player.player().sendMessage(message));
    }

    private void glow(NrcBukkitPlayer player) {
        for (Player other : getServer().getOnlinePlayers()) {
            if (!other.equals(player.player())) {
                player.send(new GlowPacket(other.getUniqueId(), new Color(255, 85, 85)));
            }
        }
    }

    private void team(NrcBukkitPlayer player) {
        List<TeamMember> members = getServer().getOnlinePlayers().stream()
                .filter(other -> !other.equals(player.player()))
                .map(other -> new TeamMember(other.getUniqueId(), other.getName(), new Color(85, 170, 255), coordinates(other.getLocation())))
                .toList();
        player.send(new TeamPacket(members));
    }

    private void border(NrcBukkitPlayer player) {
        Location center = player.player().getLocation();
        player.send(new BorderPacket("arena", dimension(player.player()),
                new Coordinates(center.getBlockX() - 16, 0, center.getBlockZ() - 16),
                new Coordinates(center.getBlockX() + 16, 0, center.getBlockZ() + 16),
                new Color(255, 85, 85)));
    }

    private Coordinates coordinates(Location location) {
        return new Coordinates(location.getX(), location.getY(), location.getZ());
    }

    private Dimension dimension(Player player) {
        return switch (player.getWorld().getEnvironment()) {
            case NETHER -> Dimension.NETHER;
            case THE_END -> Dimension.END;
            default -> Dimension.OVERWORLD;
        };
    }

    private void marker(NrcBukkitPlayer player) {
        Player bukkitPlayer = player.player();
        Location loc = bukkitPlayer.getLocation();
        Dimension dimension = switch (bukkitPlayer.getWorld().getEnvironment()) {
            case NETHER -> Dimension.NETHER;
            case THE_END -> Dimension.END;
            default -> Dimension.OVERWORLD;
        };
        player.send(new MarkerPacket(
                new Coordinates(loc.getBlockX() + 0.5 + 3, loc.getBlockY(), loc.getBlockZ() + 0.5),
                dimension,
                new Color(85, 212, 255)));
    }
}
