package ac.grim.grimac.checks.impl.misc;

import ac.grim.grimac.checks.Check;
import ac.grim.grimac.checks.CheckData;
import ac.grim.grimac.checks.type.PacketCheck;
import ac.grim.grimac.player.GrimPlayer;
import ac.grim.grimac.utils.item.GrimTags;
import ac.grim.grimac.utils.latency.CompensatedInventory;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.protocol.item.ItemStack;
import com.github.retrooper.packetevents.protocol.item.type.ItemTypes;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.protocol.player.ClientVersion;
import com.github.retrooper.packetevents.protocol.player.DiggingAction;
import com.github.retrooper.packetevents.protocol.world.states.WrappedBlockState;
import com.github.retrooper.packetevents.protocol.world.states.type.StateTypes;
import com.github.retrooper.packetevents.wrapper.play.client.*;
import org.jetbrains.annotations.NotNull;

@CheckData(name = "NoSwing", experimental = true)
public class NoSwing extends Check implements PacketCheck {
    private boolean expectingSwing;
    private String verbose;

    public NoSwing(@NotNull GrimPlayer player) {
        super(player);
    }

    @Override
    public void onPacketReceive(PacketReceiveEvent event) {
        if (player.getClientVersion().isOlderThan(ClientVersion.V_1_9) || isAsync(event.getPacketType())) return;

        if (event.getPacketType() == PacketType.Play.Client.CLIENT_TICK_END
                && player.getClientVersion().isOlderThan(ClientVersion.V_1_21_2)) {
            return;
        }

        if (expectingSwing && event.getPacketType() != PacketType.Play.Client.ANIMATION) {
            flagAndAlert(verbose != null ? verbose : "");
        }
        expectingSwing = false;
        verbose = "";

        if (event.getPacketType() == PacketType.Play.Client.INTERACT_ENTITY) {
            WrapperPlayClientInteractEntity wrapper = new WrapperPlayClientInteractEntity(event);

            expectingSwing = wrapper.getAction() == WrapperPlayClientInteractEntity.InteractAction.ATTACK;
            verbose = "attack";
        } else if (event.getPacketType() == PacketType.Play.Client.USE_ITEM) {
            WrapperPlayClientUseItem wrapper = new WrapperPlayClientUseItem(event);
            ItemStack item = player.inventory.getItemInHand(wrapper.getHand());

            expectingSwing = item != null && (GrimTags.ANIMATED.contains(item.getType())
                    || (player.isGliding && item.getType() == ItemTypes.FIREWORK_ROCKET))
                    && !player.checkManager.getCompensatedCooldown().hasItem(item);
            verbose = "use";
        } else if (event.getPacketType() == PacketType.Play.Client.PLAYER_BLOCK_PLACEMENT) {
            WrapperPlayClientPlayerBlockPlacement wrapper = new WrapperPlayClientPlayerBlockPlacement(event);
            WrappedBlockState block = player.compensatedWorld.getBlock(wrapper.getBlockPosition());
            ItemStack item = player.inventory.getItemInHand(wrapper.getHand());

            expectingSwing = item != null && GrimTags.isPlaceable(item.getType())
                    && block.getType() == StateTypes.AIR && !player.boundingBox.intersects(wrapper.getBlockPosition());
            verbose = "place";
        } else if (event.getPacketType() == PacketType.Play.Client.CLICK_WINDOW) {
            WrapperPlayClientClickWindow wrapper = new WrapperPlayClientClickWindow(event);
            ItemStack item = wrapper.getCarriedItemStack();
            int slot = wrapper.getSlot();

            if (slot == -999 && item.getType() != ItemTypes.AIR) {
                expectingSwing = true;
                verbose = "drop, type=inventory";
            }
        } else if (event.getPacketType() == PacketType.Play.Client.PLAYER_DIGGING) {
            WrapperPlayClientPlayerDigging wrapper = new WrapperPlayClientPlayerDigging(event);
            DiggingAction action = wrapper.getAction();

            if (action == DiggingAction.DROP_ITEM || action == DiggingAction.DROP_ITEM_STACK) {
                ItemStack item = player.inventory.getHeldItem();

                if (item != null && item.getType() != ItemTypes.AIR) {
                    expectingSwing = true;
                    verbose = "drop, type=hand";
                }
            }
        }
    }
}
