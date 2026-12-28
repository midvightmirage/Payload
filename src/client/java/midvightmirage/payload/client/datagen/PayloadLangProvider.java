package midvightmirage.payload.client.datagen;

import midvightmirage.payload_editor.PayloadEditor;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.minecraft.core.HolderLookup;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class PayloadLangProvider extends FabricLanguageProvider {
    public PayloadLangProvider(FabricPackOutput dataOutput, CompletableFuture<HolderLookup.Provider> registryLookup) {
        super(dataOutput, "en_us", registryLookup);
    }

    @Override
    public void generateTranslations(HolderLookup.@NotNull Provider provider, @NotNull TranslationBuilder translationBuilder) {
        translationBuilder.add("payload.addons", "Addons");

        for (Map.Entry<String, String> entry : PayloadEditor.translations.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();

            translationBuilder.add("payload_editor." + key, value);
        }

        translationBuilder.add("modmenu.descriptionTranslation.payload", "Simple block and item registry for games.");
        translationBuilder.add("languageAuthors", "MaxURhino & MidvightMirage");
    }
}
