package ac.grim.grimac.utils.item;

import com.github.retrooper.packetevents.protocol.item.type.ItemType;
import com.github.retrooper.packetevents.protocol.item.type.ItemTypes;
import com.github.retrooper.packetevents.protocol.world.states.defaulttags.ItemTags;
import com.github.retrooper.packetevents.protocol.world.states.type.StateType;
import com.github.retrooper.packetevents.protocol.world.states.type.StateTypes;

import java.util.List;

public class GrimTags {
    public static final List<ItemType> ANIMATED = List.of(
            ItemTypes.FISHING_ROD,

            ItemTypes.EGG,
            ItemTypes.SNOWBALL,
            ItemTypes.ENDER_PEARL,
            ItemTypes.WIND_CHARGE,
            ItemTypes.EXPERIENCE_BOTTLE,

            ItemTypes.POTION,
            ItemTypes.SPLASH_POTION,
            ItemTypes.LINGERING_POTION
    );

    public static boolean isPlaceable(ItemType type) {
        StateType block = StateTypes.getByName(type.getName().toString());

        return type.getPlacedType() != null && ItemTypes.getTypePlacingState(block) == type;
    }
}
