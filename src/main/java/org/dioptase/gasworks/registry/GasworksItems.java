package org.dioptase.gasworks.registry;

import com.tterrag.registrate.util.entry.ItemEntry;
import org.dioptase.gasworks.content.logistics.gas.debug.BicyclePumpItem;
import org.dioptase.gasworks.content.logistics.gas.debug.NodeInspectorItem;

import static org.dioptase.gasworks.Gasworks.REGISTRATE;

@SuppressWarnings("unused")
public class GasworksItems {

    //DEBUG ITEMS
    public static ItemEntry<NodeInspectorItem> NODE_INSPECTOR = REGISTRATE.item("node_inspector", NodeInspectorItem::new)
            .register();

    public static ItemEntry<BicyclePumpItem> BICYCLE_PUMP = REGISTRATE.item("bicycle_pump", BicyclePumpItem::new)
            .register();

    public static void init() {}
}
