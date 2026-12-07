package com.haitham.symbiote.dialogue;

import com.google.gson.JsonElement;
import com.haitham.symbiote.SymbioteMod;
import com.haitham.symbiote.network.DialogueStatePacket;
import com.haitham.symbiote.network.ModNetwork;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Runs the dialogue: picks the variant that matches the player's relationship,
 * applies the effects of a chosen line and moves to the next node.
 *
 * Every call is server side. The client only draws what it is told.
 */
public final class DialogueManager {

    public static final String DEFAULT_TREE = "venom";

    private static final Map<String, DialogueTree> TREES = new HashMap<>();

    private DialogueManager() {
    }

    public static void loadAll(Map<ResourceLocation, JsonElement> files) {
        Map<String, DialogueTree> loaded = new HashMap<>();
        for (Map.Entry<ResourceLocation, JsonElement> entry : files.entrySet()) {
            try {
                DialogueTree tree = DialogueTree.GSON.fromJson(entry.getValue(), DialogueTree.class);
                if (tree == null || tree.start == null || tree.nodes == null || tree.nodes.isEmpty()) {
                    SymbioteMod.LOGGER.warn("Skipping dialogue file {}: it needs 'start' and 'nodes'.", entry.getKey());
                    continue;
                }
                String id = (tree.id != null && !tree.id.isEmpty()) ? tree.id : entry.getKey().getPath();
                loaded.put(id, tree);
                SymbioteMod.LOGGER.info("Loaded dialogue tree '{}' ({} nodes) from {}", id, tree.nodes.size(), entry.getKey());
            } catch (Exception exception) {
                SymbioteMod.LOGGER.error("Could not parse dialogue file {}: {}", entry.getKey(), exception.toString());
            }
        }
        TREES.clear();
        TREES.putAll(loaded);
    }

    public static DialogueTree tree(String id) {
        DialogueTree cached = TREES.get(id);
        if (cached != null) {
            return cached;
        }
        DialogueTree bundled = loadBundled(id);
        if (bundled != null) {
            TREES.put(id, bundled);
        }
        return bundled;
    }

    /**
     * Reads the copy that ships inside the jar. Used when no datapack has provided
     * the tree (for example before the first /reload on a dedicated server).
     */
    private static DialogueTree loadBundled(String id) {
        String path = "/data/" + SymbioteMod.MODID + "/dialogues/" + id + ".json";
        try (InputStream stream = DialogueManager.class.getResourceAsStream(path)) {
            if (stream == null) {
                return null;
            }
            try (Reader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                DialogueTree tree = DialogueTree.GSON.fromJson(reader, DialogueTree.class);
                if (tree != null) {
                    SymbioteMod.LOGGER.info("Loaded bundled dialogue tree '{}'.", id);
                }
                return tree;
            }
        } catch (Exception exception) {
            SymbioteMod.LOGGER.error("Could not read bundled dialogue '{}': {}", id, exception.toString());
            return null;
        }
    }

    public static void start(ServerPlayer player) {
        DialogueTree tree = tree(DEFAULT_TREE);
        if (tree == null) {
            ModNetwork.sendToPlayer(player, new DialogueStatePacket("", "The symbiote is silent. (Dialogue file missing.)", 0, List.of(), false));
            return;
        }
        Relationship relationship = Relationship.get(player);
        relationship.addTalk();
        show(player, tree, tree.start, relationship);
    }

    private static void show(ServerPlayer player, DialogueTree tree, String nodeId, Relationship relationship) {
        DialogueTree.Node node = tree.nodes.get(nodeId);
        if (node == null) {
            SymbioteMod.LOGGER.warn("Dialogue node '{}' does not exist in tree '{}'.", nodeId, tree.id);
            send(player, nodeId, "The symbiote goes quiet.", relationship, List.of(), true);
            return;
        }
        DialogueTree.Variant variant = pickVariant(node, relationship);
        if (variant == null) {
            send(player, nodeId, "The symbiote goes quiet.", relationship, List.of(), true);
            return;
        }
        List<String> labels = new ArrayList<>();
        if (variant.choices != null) {
            for (DialogueTree.Choice choice : variant.choices) {
                if (matches(choice.requires, relationship)) {
                    labels.add(choice.text == null ? "..." : choice.text);
                }
            }
        }
        send(player, nodeId, variant.text == null ? "..." : variant.text, relationship, labels, false);
    }

    public static void choose(ServerPlayer player, String nodeId, int index) {
        DialogueTree tree = tree(DEFAULT_TREE);
        if (tree == null) {
            return;
        }
        DialogueTree.Node node = tree.nodes.get(nodeId);
        if (node == null) {
            return;
        }
        Relationship relationship = Relationship.get(player);
        DialogueTree.Variant variant = pickVariant(node, relationship);
        if (variant == null || variant.choices == null) {
            return;
        }
        List<DialogueTree.Choice> available = new ArrayList<>();
        for (DialogueTree.Choice choice : variant.choices) {
            if (matches(choice.requires, relationship)) {
                available.add(choice);
            }
        }
        if (index < 0 || index >= available.size()) {
            return;
        }
        DialogueTree.Choice choice = available.get(index);
        applyEffects(player, relationship, choice.effects);

        String next = choice.next;
        if (next == null || next.isEmpty() || "end".equalsIgnoreCase(next)) {
            send(player, nodeId, "", relationship, List.of(), true);
            return;
        }
        show(player, tree, next, relationship);
    }

    private static void send(ServerPlayer player, String nodeId, String text, Relationship relationship,
                             List<String> choices, boolean ended) {
        ModNetwork.sendToPlayer(player, new DialogueStatePacket(nodeId, text, relationship.getTrust(), choices, ended));
    }

    private static DialogueTree.Variant pickVariant(DialogueTree.Node node, Relationship relationship) {
        if (node == null || node.variants == null) {
            return null;
        }
        for (DialogueTree.Variant variant : node.variants) {
            if (matches(variant.conditions, relationship)) {
                return variant;
            }
        }
        return null;
    }

    private static boolean matches(DialogueTree.Conditions conditions, Relationship relationship) {
        if (conditions == null) {
            return true;
        }
        if (conditions.minTrust != null && relationship.getTrust() < conditions.minTrust) {
            return false;
        }
        if (conditions.maxTrust != null && relationship.getTrust() > conditions.maxTrust) {
            return false;
        }
        if (conditions.minFeeds != null && relationship.getFeedCount() < conditions.minFeeds) {
            return false;
        }
        if (conditions.maxFeeds != null && relationship.getFeedCount() > conditions.maxFeeds) {
            return false;
        }
        if (conditions.flag != null && !relationship.hasFlag(conditions.flag)) {
            return false;
        }
        if (conditions.notFlag != null && relationship.hasFlag(conditions.notFlag)) {
            return false;
        }
        return true;
    }

    private static void applyEffects(ServerPlayer player, Relationship relationship, DialogueTree.Effects effects) {
        if (effects == null) {
            return;
        }
        if (effects.trust != null) {
            relationship.addTrust(effects.trust);
        }
        if (effects.feed != null) {
            relationship.addFeed(effects.feed);
        }
        if (effects.flags != null) {
            for (Map.Entry<String, Boolean> flag : effects.flags.entrySet()) {
                relationship.setFlag(flag.getKey(), Boolean.TRUE.equals(flag.getValue()));
            }
        }
        if (effects.give != null && !effects.give.isEmpty()) {
            Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(effects.give));
            if (item != null) {
                int count = effects.giveCount == null ? 1 : Math.max(1, effects.giveCount);
                ItemStack stack = new ItemStack(item, count);
                if (!player.getInventory().add(stack)) {
                    player.drop(stack, false);
                }
            } else {
                SymbioteMod.LOGGER.warn("Unknown item '{}' in dialogue effects.", effects.give);
            }
        }
        if (effects.effect != null && !effects.effect.isEmpty()) {
            MobEffect mobEffect = ForgeRegistries.MOB_EFFECTS.getValue(new ResourceLocation(effects.effect));
            if (mobEffect != null) {
                int seconds = effects.effectSeconds == null ? 30 : Math.max(1, effects.effectSeconds);
                int amplifier = effects.effectAmplifier == null ? 0 : Math.max(0, effects.effectAmplifier);
                player.addEffect(new MobEffectInstance(mobEffect, seconds * 20, amplifier));
            } else {
                SymbioteMod.LOGGER.warn("Unknown effect '{}' in dialogue effects.", effects.effect);
            }
        }
    }
}
