package com.haitham.symbiote.dialogue;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

import java.util.Map;

/**
 * Loads every data/<namespace>/dialogues/*.json file on world load and on /reload,
 * so a datapack can add or override dialogue trees.
 */
public class DialogueReloadListener extends SimpleJsonResourceReloadListener {

    private static final Gson GSON = new Gson();

    public DialogueReloadListener() {
        super(GSON, "dialogues");
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager resourceManager, ProfilerFiller profiler) {
        DialogueManager.loadAll(files);
    }
}
