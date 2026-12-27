package midvightmirage.payload.client.handler.pack.item.tab;

import midvightmirage.payload.client.handler.pack.PackJsonInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.List;

public class TabInfo implements PackJsonInfo {
    private String id;
    private MutableComponent title = Component.empty();
    private String icon = "minecraft:air";
    private List<String> displayItems;

    public String getId() {
        return id;
    }
    public MutableComponent getTitle() {
        return title;
    }
    public String getIcon() {
        return icon;
    }
    public List<String> getDisplayItems() {
        return displayItems;
    }

    public void setId(String id) {
        this.id = id;
    }
    public void setTitle(MutableComponent title) {
        this.title = title;
    }
    public void setIcon(String icon) {
        this.icon = icon;
    }
    public void setDisplayItems(List<String> displayItems) {
        this.displayItems = displayItems;
    }
}
