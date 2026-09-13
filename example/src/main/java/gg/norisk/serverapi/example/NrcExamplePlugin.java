package gg.norisk.serverapi.example;

import gg.norisk.serverapi.bukkit.NoRiskBukkitApi;
import gg.norisk.serverapi.bukkit.NrcBukkitPlayer;
import gg.norisk.serverapi.packet.c2s.AckPacket;
import gg.norisk.serverapi.packet.c2s.InputbarResponsePacket;
import gg.norisk.serverapi.packet.model.Coordinates;
import gg.norisk.serverapi.packet.model.Dimension;
import gg.norisk.serverapi.packet.model.Module;
import gg.norisk.serverapi.packet.model.ToastType;
import gg.norisk.serverapi.packet.s2c.BeaconBeamPacket;
import gg.norisk.serverapi.packet.s2c.GamemodePacket;
import gg.norisk.serverapi.packet.s2c.InputbarPacket;
import gg.norisk.serverapi.packet.s2c.ModuleDeactivatePacket;
import gg.norisk.serverapi.packet.s2c.ToastPacket;
import gg.norisk.serverapi.packet.s2c.WheelPacket;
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

public final class NrcExamplePlugin extends JavaPlugin implements Listener {

    private NoRiskBukkitApi api;

    @Override
    public void onEnable() {
        api = NoRiskBukkitApi.get();
        getServer().getPluginManager().registerEvents(this, this);
        api.on(AckPacket.class, (player, ack) -> getLogger().info(player.uuid() + " acked a request"));
        api.on(InputbarResponsePacket.class, (player, response) ->
                getLogger().info(player.uuid() + " answered an inputbar outside of a request: " + response));
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        api.getNrc(event.getPlayer()).thenAccept(optionalPlayer -> optionalPlayer.ifPresent(player -> {
            getLogger().info(player.player().getName() + " joined with NoRisk Client " + player.handshake().clientVersion()
                    + " on " + player.handshake().loader() + " " + player.handshake().minecraftVersion());
            player.send(new ToastPacket("NoRisk Server API", "Handshake complete, protocol " + player.protocolVersion(), true, true, player.uuid(), ToastType.SUCCESS));
        }));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sender.sendMessage("/nrcapi <toast|gamemode|modules|wheel|inputbar|beacon|all>");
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
                    case "beacon" -> beacon(player);
                    case "all" -> {
                        toast(player);
                        player.send(new GamemodePacket("Bedwars"));
                        player.send(new ModuleDeactivatePacket(List.of(Module.FULL_BRIGHT, Module.ZOOM)));
                        player.send(new WheelPacket("Spawn", "/spawn"));
                        beacon(player);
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

    private void beacon(NrcBukkitPlayer player) {
        Player bukkitPlayer = player.player();
        Location loc = bukkitPlayer.getLocation();
        Dimension dimension = switch (bukkitPlayer.getWorld().getEnvironment()) {
            case NETHER -> Dimension.NETHER;
            case THE_END -> Dimension.END;
            default -> Dimension.OVERWORLD;
        };
        player.send(new BeaconBeamPacket(
                new Coordinates(loc.getBlockX() + 0.5 + 3, loc.getBlockY(), loc.getBlockZ() + 0.5),
                dimension,
                new Color(85, 212, 255)));
    }
}
