package com.example.scaffold;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;

@Mod(modid = "scaffoldmod", name = "Scaffold", version = "1.0", clientSideOnly = true)
public class ScaffoldMod {
    private static final Minecraft mc = Minecraft.getMinecraft();
    private final KeyBinding toggleKey = new KeyBinding("Toggle Scaffold", Keyboard.KEY_R, "Scaffold");
    private boolean enabled = false;

    @EventHandler
    public void init(FMLInitializationEvent event) {
        ClientRegistry.registerKeyBinding(toggleKey);
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        if (mc.thePlayer == null || mc.theWorld == null) return;

        if (toggleKey.isPressed()) {
            enabled = !enabled;
            mc.thePlayer.addChatMessage(new ChatComponentText("Scaffold: " + (enabled ? "ON" : "OFF")));
        }
        if (!enabled) return;

        BlockPos below = new BlockPos(mc.thePlayer.posX, mc.thePlayer.posY - 1.0, mc.thePlayer.posZ);
        if (!mc.theWorld.isAirBlock(below)) return;

        int slot = -1;
        for (int i = 0; i < 9; i++) {
            ItemStack s = mc.thePlayer.inventory.getStackInSlot(i);
            if (s != null && s.getItem() instanceof ItemBlock && s.stackSize > 0) {
                slot = i;
                break;
            }
        }
        if (slot == -1) return;
        mc.thePlayer.inventory.currentItem = slot;
        ItemStack held = mc.thePlayer.inventory.getStackInSlot(slot);

        for (EnumFacing face : EnumFacing.values()) {
            BlockPos neighbor = below.offset(face);
            if (mc.theWorld.isAirBlock(neighbor)) continue;
            if (mc.theWorld.getBlockState(neighbor).getBlock().getMaterial().isLiquid()) continue;

            EnumFacing side = face.getOpposite();
            Vec3 hit = new Vec3(neighbor.getX() + 0.5, neighbor.getY() + 0.5, neighbor.getZ() + 0.5)
                    .addVector(side.getFrontOffsetX() * 0.5,
                               side.getFrontOffsetY() * 0.5,
                               side.getFrontOffsetZ() * 0.5);

            if (mc.playerController.onPlayerRightClick(mc.thePlayer, mc.theWorld, held, neighbor, side, hit)) {
                mc.thePlayer.swingItem();
            }
            break;
        }
    }
}
