package hu.jgj52.xaerosminimapsquaremapaddon.client;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.registry.RegistryKey;
import net.minecraft.world.World;
import xaero.common.minimap.waypoints.Waypoint;
import xaero.hud.minimap.waypoint.WaypointColor;
import xaero.hud.minimap.waypoint.WaypointPurpose;
import xaero.hud.minimap.waypoint.set.WaypointSet;
import xaeroplus.feature.waypoint.WaypointAPI;
import hu.jgj52.xaerosminimapsquaremapaddon.client.Config;

import java.io.IOException;
import java.lang.reflect.Type;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.Map;

public class MainClient implements ClientModInitializer {

    private int tickCounter = 0;
    private static final Config config = Config.createAndLoad();

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.getCurrentServerEntry() == null) return;

            String ip = client.getCurrentServerEntry().address;
            if (!ip.equals(config.serverIP())) return;

            tickCounter++;
            if (tickCounter < 20) return;
            tickCounter = 0;

            if (WaypointAPI.getCurrentWaypointSet().getName().equals("players")) {
                ArrayList<Object> players = fetchPlayersArray();
                String world;
                RegistryKey<World> world1;
                if (client.world.getRegistryKey() == World.OVERWORLD) {
                    world = "minecraft_overworld";
                    world1 = World.OVERWORLD;
                } else if (client.world.getRegistryKey() == World.NETHER) {
                    world = "minecraft_the_nether";
                    world1 = World.NETHER;
                } else if (client.world.getRegistryKey() == World.END) {
                    world = "minecraft_the_end";
                    world1 = World.END;
                } else {
                    world = "unknown";
                    world1 = World.OVERWORLD;
                }

                WaypointSet wp = WaypointAPI.getOrCreateWaypointSetInWorld(WaypointAPI.getMinimapWorld(world1), "players");

                if (!wp.isEmpty()) {
                    wp.clear();
                }
                for (Object playerObj : players) {
                    Map<String, Object> player = (Map<String, Object>) playerObj;
                    if (player.get("world").toString().equals(world)) {
                        wp.add(new Waypoint(
                                (int) Double.parseDouble(player.get("x").toString()),
                                (int) Double.parseDouble(player.get("y").toString()),
                                (int) Double.parseDouble(player.get("z").toString()),
                                player.get("name").toString(),
                                player.get("name").toString(),
                                WaypointColor.getRandom(),
                                WaypointPurpose.NORMAL
                        ));
                    }
                }
            }
        });
    }

    public static ArrayList<Object> fetchPlayersArray() {
        try {
            HttpClient client = HttpClient.newBuilder()
                    .version(HttpClient.Version.HTTP_1_1)
                    .build();

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(config.squareMapURL() + "/tiles/players.json"))
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            String json = response.body();

            Type rootType = new TypeToken<Map<String, Object>>() {}.getType();
            Map<String, Object> root = new Gson().fromJson(json, rootType);

            Object playersObj = root.get("players");
            if (playersObj == null) return new ArrayList<>();

            String playersJson = new Gson().toJson(playersObj);
            Type listType = new TypeToken<ArrayList<Object>>() {}.getType();
            ArrayList<Object> playersList = new Gson().fromJson(playersJson, listType);

            return playersList;

        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
}
