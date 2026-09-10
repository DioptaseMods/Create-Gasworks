package org.dioptase.gasworks.registry;

import com.tterrag.registrate.util.entry.ItemEntry;
import org.dioptase.gasworks.content.logistics.gas.debug.NodeInspectorItem;

import static org.dioptase.gasworks.Gasworks.REGISTRATE;

@SuppressWarnings("unused")
public class GasworksItems {
    public static ItemEntry<NodeInspectorItem> NODE_INSPECTOR = REGISTRATE.item("node_inspector", NodeInspectorItem::new)
            .register();

    public static void init() {}
}
