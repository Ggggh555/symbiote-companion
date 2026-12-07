package com.haitham.symbiote.dialogue;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.util.List;
import java.util.Map;

/**
 * Plain data model for one dialogue file. Field names match the JSON keys, so the
 * files under data/symbiote/dialogues/ can be edited without touching Java.
 */
public class DialogueTree {

    public static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public String id;
    public String start;
    public Map<String, Node> nodes;

    public static class Node {
        public List<Variant> variants;
    }

    public static class Variant {
        public Conditions conditions;
        public String text;
        public List<Choice> choices;
    }

    public static class Choice {
        public String text;
        public String next;
        public Conditions requires;
        public Effects effects;
    }

    public static class Conditions {
        public Integer minTrust;
        public Integer maxTrust;
        public Integer minFeeds;
        public Integer maxFeeds;
        public String flag;
        public String notFlag;
    }

    public static class Effects {
        public Integer trust;
        public Integer feed;
        public Map<String, Boolean> flags;
        public String give;
        public Integer giveCount;
        public String effect;
        public Integer effectSeconds;
        public Integer effectAmplifier;
    }
}
