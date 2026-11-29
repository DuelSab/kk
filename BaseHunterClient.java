package vn.kingmc.basehunter;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BarrelBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class BaseHunterClient implements ClientModInitializer {
    private static KeyBinding scanKey;
    private static KeyBinding toggleKey;
    private static boolean enabled = true;

    @Override
    public void onInitializeClient() {
        scanKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.kingmc_basehunter.scan", InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_B, KeyBinding.Category.MISC
        ));
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.kingmc_basehunter.toggle", InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_N, KeyBinding.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.wasPressed()) {
                enabled = !enabled;
                if (client.player != null) {
                    client.player.sendMessage(Text.literal(
                        "§6[BaseHunter] §fScanner " + (enabled ? "§aON" : "§cOFF")
                    ), false);
                }
            }
            while (scanKey.wasPressed()) {
                if (enabled) scanLoadedData(client);
            }
        });
    }

    private static void scanLoadedData(MinecraftClient client) {
        if (client.world == null || client.player == null) return;

        BlockPos origin = client.player.getBlockPos();
        List<Result> results = new ArrayList<>();

        // Storage block entities already known to the client.
        for (BlockEntity entity : client.world.getBlockEntities()) {
            String type = null;
            if (entity instanceof ChestBlockEntity) type = "Chest";
            else if (entity instanceof BarrelBlockEntity) type = "Barrel";
            else if (entity instanceof ShulkerBoxBlockEntity) type = "Shulker";

            if (type != null) {
                BlockPos pos = entity.getPos();
                results.add(new Result(type, pos, origin.getSquaredDistance(pos)));
            }
        }

        // Amethyst-related blocks in a bounded radius around the player.
        // This only checks blocks in the client-loaded world and avoids loading chunks.
        int radius = 24;
        BlockPos.Mutable cursor = new BlockPos.Mutable();
        int yMin = Math.max(client.world.getBottomY(), origin.getY() - 16);
        int yMax = Math.min(client.world.getTopYInclusive(), origin.getY() + 16);
        for (int x = origin.getX() - radius; x <= origin.getX() + radius; x++) {
            for (int y = yMin; y <= yMax; y++) {
                for (int z = origin.getZ() - radius; z <= origin.getZ() + radius; z++) {
                    cursor.set(x, y, z);
                    if (!client.world.isChunkLoaded(cursor)) continue;
                    Block block = client.world.getBlockState(cursor).getBlock();
                    String type = null;
                    if (block == Blocks.BUDDING_AMETHYST) type = "Budding Amethyst";
                    else if (block == Blocks.AMETHYST_CLUSTER) type = "Amethyst Cluster";
                    else if (block == Blocks.AMETHYST_BLOCK) type = "Amethyst Block";
                    if (type != null) {
                        BlockPos pos = cursor.toImmutable();
                        results.add(new Result(type, pos, origin.getSquaredDistance(pos)));
                    }
                }
            }
        }

        results.sort(Comparator.comparingLong(Result::distanceSquared));
        client.player.sendMessage(Text.literal(
            "§6[BaseHunter] §fTìm thấy §e" + results.size()
            + " §fkết quả trong dữ liệu client đã tải."
        ), false);

        int shown = Math.min(results.size(), 25);
        for (int i = 0; i < shown; i++) {
            Result r = results.get(i);
            double distance = Math.sqrt(r.distanceSquared());
            BlockPos p = r.pos();
            client.player.sendMessage(Text.literal(String.format(
                "§e%s §7X:%d Y:%d Z:%d §f(%.1fm)",
                r.type(), p.getX(), p.getY(), p.getZ(), distance
            )), false);
        }
        if (results.size() > shown) {
            client.player.sendMessage(Text.literal(
                "§7Còn " + (results.size() - shown) + " kết quả chưa hiển thị."
            ), false);
        }
    }

    private record Result(String type, BlockPos pos, long distanceSquared) {}
}
