package midvightmirage.payload.client.handler;

import org.jspecify.annotations.Nullable;

import java.util.Map;

public class PackInfo {
    public PackInfo() {}

    private Pack pack;

    public void setPack(Pack pack) {
        this.pack = pack;
    }

    public Pack getPack() {
        return this.pack;
    }

    public static class Pack {
        /// Name of the pack
        @Nullable private String name;
        /// Identifier of the pack
        private String id = "";
        /// Description of the pack
        @Nullable private String description;
        /// Version of the pack
        private String version = "";
        /// Icon path for the pack
        @Nullable private String icon;
        /// UPic path for the pack
        @Nullable private String title;
        /// Dependencies for the pack, in the format of: `{dependency} => {version range}`
        @Nullable private Map<String, String> dependencies;

        public void setName(@Nullable String name) {
            this.name = name;
        }
        public void setId(String id) {
            this.id = id;
        }
        public void setDescription(@Nullable String description) {
            this.description = description;
        }
        public void setVersion(String version) {
            this.version = version;
        }
        public void setIcon(@Nullable String icon) {
            this.icon = icon;
        }
        public void setTitle(@Nullable String title) {
            this.title = title;
        }
        public void setDependencies(@Nullable Map<String, String> dependencies) {
            this.dependencies = dependencies;
        }

        public @Nullable String getName() {
            return this.name;
        }
        public String getId() {
            return id;
        }
        public @Nullable String getDescription() {
            return description;
        }
        public String getVersion() {
            return version;
        }
        public @Nullable String getIcon() {
            return icon;
        }
        public @Nullable String getTitle() {
            return title;
        }
        public @Nullable Map<String, String> getDependencies() {
            return dependencies;
        }
    }
}
