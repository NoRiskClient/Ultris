package gg.norisk.serverapi.example;

import gg.norisk.serverapi.NoRiskServerApi;
import gg.norisk.serverapi.NrcPlayer;
import gg.norisk.serverapi.packet.c2s.AckPacket;
import gg.norisk.serverapi.packet.c2s.InputbarResponsePacket;
import gg.norisk.serverapi.packet.model.Dimension;
import gg.norisk.serverapi.packet.model.Module;
import gg.norisk.serverapi.packet.model.RGBColor;
import gg.norisk.serverapi.packet.model.ToastType;
import gg.norisk.serverapi.packet.model.XYZ;
import gg.norisk.serverapi.packet.s2c.BeaconBeamPacket;
import gg.norisk.serverapi.packet.s2c.GamemodePacket;
import gg.norisk.serverapi.packet.s2c.InputbarPacket;
import gg.norisk.serverapi.packet.s2c.ModuleDeactivatePacket;
import gg.norisk.serverapi.packet.s2c.ToastPacket;
import gg.norisk.serverapi.packet.s2c.WheelPacket;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

public final class NrcExamplePlugin extends JavaPlugin {

    private NoRiskServerApi api;

    @Override
    public void onEnable() {
        api = NoRiskServerApi.get();
        api.onJoin(player -> {
            getLogger().info(player.uuid() + " joined with NoRisk Client " + player.handshake().clientVersion()
                    + " on " + player.handshake().loader() + " " + player.handshake().minecraftVersion());
            player.send(new ToastPacket(true, "NoRisk Server API", "Handshake complete, protocol " + player.handshake().protocolVersion(), true, player.uuid(), ToastType.SUCCESS));
        });
        api.onQuit(player -> getLogger().info(player.uuid() + " left"));
        api.on(AckPacket.class, (player, ack) -> getLogger().info(player.uuid() + " acked a request"));
        api.on(InputbarResponsePacket.class, (player, response) ->
                getLogger().info(player.uuid() + " answered an inputbar outside of a request: " + response));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sender.sendMessage("/nrcapi <players|toast|gamemode|modules|wheel|inputbar|beacon|all>");
            return true;
        }
        String sub = args[0].toLowerCase(Locale.ROOT);
        if (sub.equals("players")) {
            sender.sendMessage("NoRisk players: " + api.players().size());
            api.players().forEach(p -> sender.sendMessage(" - " + p.uuid() + " " + p.handshake()));
            return true;
        }
        if (!(sender instanceof Player bukkitPlayer)) {
            sender.sendMessage("Players only");
            return true;
        }
        Optional<NrcPlayer> nrc = api.player(bukkitPlayer.getUniqueId());
        if (nrc.isEmpty()) {
            sender.sendMessage("You are not connected with a NoRisk Client that finished the handshake");
            return true;
        }
        NrcPlayer player = nrc.get();
        switch (sub) {
            case "toast" -> toast(player, bukkitPlayer);
            case "gamemode" -> player.send(new GamemodePacket(args.length > 1 ? String.join(" ", List.of(args).subList(1, args.length)) : "Bedwars"));
            case "modules" -> player.send(new ModuleDeactivatePacket(List.of(Module.FULL_BRIGHT, Module.ZOOM, Module.FREE_LOOK)));
            case "wheel" -> {
                player.send(new WheelPacket("Spawn", "/spawn"));
                player.send(new WheelPacket("Ping", "/nrcapi toast"));
            }
            case "inputbar" -> inputbar(player, bukkitPlayer);
            case "beacon" -> beacon(player, bukkitPlayer);
            case "all" -> {
                toast(player, bukkitPlayer);
                player.send(new GamemodePacket("Bedwars"));
                player.send(new ModuleDeactivatePacket(List.of(Module.FULL_BRIGHT, Module.ZOOM)));
                player.send(new WheelPacket("Spawn", "/spawn"));
                beacon(player, bukkitPlayer);
                inputbar(player, bukkitPlayer);
            }
            default -> sender.sendMessage("Unknown packet " + sub);
        }
        return true;
    }

    private void toast(NrcPlayer player, Player bukkitPlayer) {
        player.send(new ToastPacket(true, "Hello " + bukkitPlayer.getName(), "This toast came from the server", true, bukkitPlayer.getUniqueId(), ToastType.INFO));
    }

    private void inputbar(NrcPlayer player, Player bukkitPlayer) {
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

    private void beacon(NrcPlayer player, Player bukkitPlayer) {
        Location loc = bukkitPlayer.getLocation();
        Dimension dimension = switch (bukkitPlayer.getWorld().getEnvironment()) {
            case NETHER -> Dimension.NETHER;
            case THE_END -> Dimension.END;
            default -> Dimension.OVERWORLD;
        };
        player.send(new BeaconBeamPacket(
                new XYZ(loc.getBlockX() + 0.5 + 3, loc.getBlockY(), loc.getBlockZ() + 0.5),
                dimension,
                new RGBColor(85, 212, 255)));
    }
}
