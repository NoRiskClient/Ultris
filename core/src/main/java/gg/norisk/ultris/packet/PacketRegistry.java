package gg.norisk.ultris.packet;

import gg.norisk.ultris.packet.c2s.AckPacket;
import gg.norisk.ultris.packet.c2s.HandshakeResponsePacket;
import gg.norisk.ultris.packet.c2s.InstalledModsResponsePacket;
import gg.norisk.ultris.packet.c2s.InputbarResponsePacket;
import gg.norisk.ultris.packet.c2s.ScreenActionPacket;
import gg.norisk.ultris.packet.s2c.MarkerPacket;
import gg.norisk.ultris.packet.s2c.GamemodePacket;
import gg.norisk.ultris.packet.s2c.HandshakePacket;
import gg.norisk.ultris.packet.s2c.InputbarPacket;
import gg.norisk.ultris.packet.s2c.InstalledModsPacket;
import gg.norisk.ultris.packet.s2c.ModuleActivatePacket;
import gg.norisk.ultris.packet.s2c.ModuleDeactivatePacket;
import gg.norisk.ultris.packet.s2c.NpcCosmeticsPacket;
import gg.norisk.ultris.packet.s2c.NpcEmotePacket;
import gg.norisk.ultris.packet.s2c.NrcPacket;
import gg.norisk.ultris.packet.s2c.ScreenClosePacket;
import gg.norisk.ultris.packet.s2c.ScreenPacket;
import gg.norisk.ultris.packet.s2c.ToastPacket;
import gg.norisk.ultris.packet.s2c.WheelPacket;
import gg.norisk.ultris.packet.s2c.MarkerRemovePacket;
import gg.norisk.ultris.packet.s2c.MarkerResetPacket;
import gg.norisk.ultris.packet.s2c.WheelRemovePacket;
import gg.norisk.ultris.packet.s2c.WheelResetPacket;
import gg.norisk.ultris.packet.s2c.BorderPacket;
import gg.norisk.ultris.packet.s2c.BorderRemovePacket;
import gg.norisk.ultris.packet.s2c.BorderResetPacket;
import gg.norisk.ultris.packet.s2c.CooldownPacket;
import gg.norisk.ultris.packet.s2c.CooldownRemovePacket;
import gg.norisk.ultris.packet.s2c.CooldownResetPacket;
import gg.norisk.ultris.packet.s2c.GlowPacket;
import gg.norisk.ultris.packet.s2c.GlowRemovePacket;
import gg.norisk.ultris.packet.s2c.GlowResetPacket;
import gg.norisk.ultris.packet.s2c.PacketEnrichmentPacket;
import gg.norisk.ultris.packet.s2c.ServerRulesPacket;
import gg.norisk.ultris.packet.s2c.TeamPacket;
import gg.norisk.ultris.packet.s2c.WaypointPacket;
import gg.norisk.ultris.packet.s2c.WaypointRemovePacket;
import gg.norisk.ultris.packet.s2c.WaypointResetPacket;
import gg.norisk.ultris.packet.c2s.PlayerActionPacket;

import java.io.File;
import java.lang.reflect.Modifier;
import java.net.URL;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class PacketRegistry {

    private static final Map<String, Class<? extends Packet>> BY_TYPE = new ConcurrentHashMap<>();
    private static final Map<Class<? extends Packet>, String> BY_CLASS = new ConcurrentHashMap<>();

    private static final List<Class<? extends Packet>> BUILT_IN = List.of(
            HandshakePacket.class,
            HandshakeResponsePacket.class,
            AckPacket.class,
            ToastPacket.class,
            GamemodePacket.class,
            ModuleDeactivatePacket.class,
            ModuleActivatePacket.class,
            WheelPacket.class,
            InputbarPacket.class,
            InputbarResponsePacket.class,
            MarkerPacket.class,
            NpcCosmeticsPacket.class,
            NpcEmotePacket.class,
            InstalledModsPacket.class,
            InstalledModsResponsePacket.class,
            ScreenPacket.class,
            ScreenClosePacket.class,
            ScreenActionPacket.class,
            GlowPacket.class,
            GlowRemovePacket.class,
            GlowResetPacket.class,
            CooldownPacket.class,
            CooldownRemovePacket.class,
            CooldownResetPacket.class,
            WaypointPacket.class,
            WaypointRemovePacket.class,
            WaypointResetPacket.class,
            TeamPacket.class,
            ServerRulesPacket.class,
            PacketEnrichmentPacket.class,
            PlayerActionPacket.class,
            BorderPacket.class,
            BorderRemovePacket.class,
            BorderResetPacket.class,
            MarkerRemovePacket.class,
            MarkerResetPacket.class,
            WheelRemovePacket.class,
            WheelResetPacket.class
    );

    static {
        BUILT_IN.forEach(PacketRegistry::register);
    }

    private PacketRegistry() {
    }

    public static void discoverPackets(String packageName) {
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
        if (classLoader != null) {
            discoverPackets(classLoader, packageName);
        }
        ClassLoader defaultClassLoader = PacketRegistry.class.getClassLoader();
        if (defaultClassLoader != null && defaultClassLoader != classLoader) {
            discoverPackets(defaultClassLoader, packageName);
        }
    }

    public static void discoverPackets(ClassLoader classLoader, String packageName) {
        for (Class<? extends Packet> packetClass : findAnnotatedPackets(classLoader, packageName)) {
            register(packetClass);
        }
    }

    public static void register(Class<? extends Packet> packetClass) {
        NrcPacket annotation = packetClass.getAnnotation(NrcPacket.class);
        if (annotation == null) {
            throw new IllegalArgumentException("Packet class " + packetClass.getName() + " is not annotated with @NrcPacket");
        }
        register(resolveType(packetClass, annotation), packetClass);
    }

    public static void register(String type, Class<? extends Packet> packetClass) {
        Class<? extends Packet> previous = BY_TYPE.putIfAbsent(type, packetClass);
        if (previous != null && previous != packetClass) {
            throw new IllegalArgumentException("Packet type '" + type + "' already bound to " + previous.getName());
        }
        BY_CLASS.put(packetClass, type);
    }

    public static Class<? extends Packet> classOf(String type) {
        return BY_TYPE.get(type);
    }

    public static String typeOf(Class<? extends Packet> packetClass) {
        String type = BY_CLASS.get(packetClass);
        if (type == null) {
            throw new IllegalArgumentException("Unregistered packet class " + packetClass.getName());
        }
        return type;
    }

    public static Set<String> types() {
        return Set.copyOf(BY_TYPE.keySet());
    }

    private static Set<Class<? extends Packet>> findAnnotatedPackets(ClassLoader classLoader, String packageName) {
        Set<Class<? extends Packet>> packets = new HashSet<>();
        try {
            Enumeration<URL> resources = classLoader.getResources(packageName.replace('.', '/'));
            while (resources.hasMoreElements()) {
                URL resource = resources.nextElement();
                if ("file".equals(resource.getProtocol())) {
                    File file = new File(resource.toURI());
                    if (file.isDirectory()) {
                        scanDirectory(file, packageName, classLoader, packets);
                    }
                }
            }
        } catch (Exception ignored) {
        }
        return packets;
    }

    private static void scanDirectory(File directory, String packageName, ClassLoader classLoader, Set<Class<? extends Packet>> packets) {
        File[] files = directory.listFiles();
        if (files == null) {
            return;
        }
        for (File file : files) {
            if (file.isDirectory()) {
                scanDirectory(file, packageName + "." + file.getName(), classLoader, packets);
            } else if (file.getName().endsWith(".class")) {
                String simpleClassName = file.getName().substring(0, file.getName().length() - 6);
                checkAndAddClass(packageName.isEmpty() ? simpleClassName : packageName + "." + simpleClassName, classLoader, packets);
            }
        }
    }

    @SuppressWarnings("unchecked")
    private static void checkAndAddClass(String className, ClassLoader classLoader, Set<Class<? extends Packet>> packets) {
        try {
            Class<?> clazz = Class.forName(className, false, classLoader);
            if (Packet.class.isAssignableFrom(clazz)
                    && !clazz.isInterface()
                    && !Modifier.isAbstract(clazz.getModifiers())
                    && clazz.isAnnotationPresent(NrcPacket.class)) {
                packets.add((Class<? extends Packet>) clazz);
            }
        } catch (Throwable ignored) {
        }
    }

    private static String resolveType(Class<? extends Packet> packetClass, NrcPacket annotation) {
        if (!annotation.value().isEmpty()) {
            return annotation.value();
        }
        if (!annotation.id().isEmpty()) {
            return annotation.id();
        }
        if (!annotation.type().isEmpty()) {
            return annotation.type();
        }
        String simpleName = packetClass.getSimpleName();
        if (simpleName.endsWith("Packet") && simpleName.length() > 6) {
            simpleName = simpleName.substring(0, simpleName.length() - 6);
        }
        return simpleName.replaceAll("([a-z0-9])([A-Z])", "$1_$2").toLowerCase(Locale.ROOT);
    }
}
