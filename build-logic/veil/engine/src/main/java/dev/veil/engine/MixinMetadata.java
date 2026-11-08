package dev.veil.engine;
import com.google.gson.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.function.UnaryOperator;

/** Merge only adjacent, single-lane configs with identical semantics and no plugins. */
final class MixinMetadata {
    private static final List<String> LANES = List.of("mixins", "client", "server");
    private static final Gson JSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private final Map<String, byte[]> resources;
    final Set<String> mixins = new HashSet<>();
    final Set<String> pinnedClasses = new HashSet<>();
    final List<String> notes;
    private final JsonObject fabric;
    private final List<Entry> entries = new ArrayList<>();
    private record Entry(String path, JsonElement declaration, JsonObject config) {}

    MixinMetadata(Map<String, byte[]> resources, List<String> notes) {
        this.resources = resources; this.notes = notes;
        fabric = resources.containsKey("fabric.mod.json") ? object("fabric.mod.json") : null;
        if (fabric == null || !fabric.has("mixins")) return;
        for (JsonElement declaration : fabric.getAsJsonArray("mixins")) {
            String path = declaration.isJsonPrimitive() ? declaration.getAsString() : declaration.getAsJsonObject().get("config").getAsString();
            JsonObject config = object(path);
            entries.add(new Entry(path, declaration, config));
            String prefix = config.has("package") ? config.get("package").getAsString() : "";
            Set<String> names = new HashSet<>();
            for (String lane : LANES) if (config.has(lane)) for (JsonElement e : config.getAsJsonArray(lane))
                names.add(qualified(prefix, e.getAsString()).replace('.', '/'));
            mixins.addAll(names);
            if (config.has("plugin")) {
                pinnedClasses.add(config.get("plugin").getAsString().replace('.', '/'));
                pinnedClasses.addAll(names);
                notes.add("Plugin-backed config kept separate; names pinned: " + path);
            }
        }
    }
    private JsonObject object(String name) {
        byte[] bytes = resources.get(name);
        if (bytes == null) throw new IllegalArgumentException("Missing referenced Mixin resource: " + name);
        return JsonParser.parseString(new String(bytes, StandardCharsets.UTF_8)).getAsJsonObject();
    }
    private static String qualified(String prefix, String name) { return prefix.isEmpty() ? name : prefix + "." + name; }
    void rewrite(Map<String, String> names, boolean merge) {
        UnaryOperator<String> map = s -> names.getOrDefault(s.replace('.', '/'), s.replace('.', '/')).replace('/', '.');
        // Update config lists first, retaining each original filename for external references.
        for (Entry e : entries) {
            JsonObject config = e.config;
            String prefix = config.has("package") ? config.get("package").getAsString() : "";
            if (prefix.isBlank()) throw new IllegalArgumentException("Mixin config requires a non-empty package: " + e.path);
            String targetPrefix=prefix;
            List<String> mappedClasses=new ArrayList<>();
            for(String lane:LANES)if(config.has(lane))for(JsonElement value:config.getAsJsonArray(lane))mappedClasses.add(map.apply(qualified(prefix,value.getAsString())));
            if(!config.has("plugin")&&!mappedClasses.isEmpty()&&mappedClasses.stream().noneMatch(s->s.startsWith(prefix+"."))) {
                targetPrefix=mappedClasses.getFirst().substring(0,mappedClasses.getFirst().lastIndexOf('.'));
                // All relocated Mixin packages live below one dedicated root, allowing safe cross-package config merging.
                int marker=targetPrefix.indexOf(".m.");if(marker>=0)targetPrefix=targetPrefix.substring(0,marker+2);
                while(true){String check=targetPrefix;if(mappedClasses.stream().allMatch(s->s.startsWith(check+".")))break;int end=targetPrefix.lastIndexOf('.');if(end<0)throw new IllegalArgumentException("No common Mixin package");targetPrefix=targetPrefix.substring(0,end);}
            }
            for (String lane : LANES) if (config.has(lane)) {
                JsonArray array = new JsonArray();
                for (JsonElement value : config.getAsJsonArray(lane)) {
                    String mapped = map.apply(qualified(prefix, value.getAsString()));
                    if (!mapped.startsWith(targetPrefix + ".")) throw new IllegalArgumentException("Mixin package relocation requires a dedicated package: " + mapped);
                    array.add(mapped.substring(targetPrefix.length() + 1));
                }
                config.add(lane, array);
            }
            config.addProperty("package",targetPrefix);
            if (config.has("plugin")) config.addProperty("plugin", map.apply(config.get("plugin").getAsString()));
            if (config.has("refmap")) {
                String refmap = config.get("refmap").getAsString();
                put(refmap, remapJson(object(refmap), names));
            }
            put(e.path, config);
        }
        if (fabric == null) return;
        // Entrypoints and language adapters may contain class::method strings.
        if (fabric.has("entrypoints")) fabric.add("entrypoints", remapJson(fabric.get("entrypoints"), names));
        if (fabric.has("languageAdapters")) fabric.add("languageAdapters", remapJson(fabric.get("languageAdapters"), names));
        JsonArray declarations = new JsonArray();
        int serial = 0;
        for (int index = 0; index < entries.size();) {
            Entry first = entries.get(index++);
            JsonObject combined = first.config.deepCopy();
            JsonObject refs = combined.has("refmap") ? object(combined.get("refmap").getAsString()) : new JsonObject();
            int count = 1;
            while (merge && index < entries.size() && compatible(first, entries.get(index))) {
                Entry next = entries.get(index);
                JsonObject otherRefs = next.config.has("refmap") ? object(next.config.get("refmap").getAsString()) : new JsonObject();
                JsonObject trial = refs.deepCopy();
                if (!mergeObjects(trial, otherRefs)) { notes.add("Refmap conflict: kept separate " + next.path); break; }
                refs = trial;
                for (String lane : LANES) if (next.config.has(lane)) {
                    if (!combined.has(lane)) combined.add(lane, new JsonArray());
                    next.config.getAsJsonArray(lane).forEach(v -> combined.getAsJsonArray(lane).add(v.deepCopy()));
                }
                index++; count++;
            }
            if (count == 1) { declarations.add(first.declaration.deepCopy()); continue; }
            String path = "veil.merged." + serial++ + ".mixins.json";
            if (resources.containsKey(path)) throw new IllegalArgumentException("Reserved resource collision: " + path);
            if (!refs.isEmpty()) {
                String refPath = path.replace(".mixins.json", ".refmap.json");
                if (resources.containsKey(refPath)) throw new IllegalArgumentException("Reserved resource collision: " + refPath);
                put(refPath, refs); combined.addProperty("refmap", refPath);
            } else combined.remove("refmap");
            put(path, combined);
            if (first.declaration.isJsonPrimitive()) declarations.add(path);
            else { JsonObject d = first.declaration.deepCopy().getAsJsonObject(); d.addProperty("config", path); declarations.add(d); }
            notes.add("Merged " + count + " adjacent configs into " + path);
        }
        if (!entries.isEmpty()) fabric.add("mixins", declarations);
        put("fabric.mod.json", fabric);
    }
    private static JsonObject options(Entry e) {
        JsonObject o = e.config.deepCopy();
        LANES.forEach(o::remove); o.remove("refmap");
        return o;
    }
    private static String lane(Entry e) {
        List<String> lanes = LANES.stream().filter(l -> e.config.has(l) && !e.config.getAsJsonArray(l).isEmpty()).toList();
        return lanes.size() == 1 ? lanes.getFirst() : null;
    }
    private static JsonObject condition(Entry e) {
        JsonObject o = e.declaration.isJsonObject() ? e.declaration.deepCopy().getAsJsonObject() : new JsonObject();
        o.remove("config"); return o;
    }
    private static boolean compatible(Entry a, Entry b) {
        return !a.config.has("plugin") && !b.config.has("plugin") && lane(a) != null && lane(a).equals(lane(b))
            && options(a).equals(options(b)) && condition(a).equals(condition(b));
    }
    private static boolean mergeObjects(JsonObject target, JsonObject source) {
        for (var e : source.entrySet()) {
            JsonElement old = target.get(e.getKey());
            if (old == null) target.add(e.getKey(), e.getValue().deepCopy());
            else if (old.isJsonObject() && e.getValue().isJsonObject()) {
                if (!mergeObjects(old.getAsJsonObject(), e.getValue().getAsJsonObject())) return false;
            } else if (!old.equals(e.getValue())) return false;
        }
        return true;
    }
    static JsonElement remapJson(JsonElement input, Map<String, String> names) {
        if (input.isJsonObject()) {
            JsonObject result = new JsonObject();
            input.getAsJsonObject().entrySet().forEach(e -> result.add(remapText(e.getKey(), names), remapJson(e.getValue(), names)));
            return result;
        }
        if (input.isJsonArray()) { JsonArray a = new JsonArray(); input.getAsJsonArray().forEach(v -> a.add(remapJson(v, names))); return a; }
        if (input.isJsonPrimitive() && input.getAsJsonPrimitive().isString()) return new JsonPrimitive(remapText(input.getAsString(), names));
        return input.deepCopy();
    }
    static String remapText(String text, Map<String, String> names) {
        String exact = names.get(text);
        if (exact != null) return exact;
        exact = names.get(text.replace('.', '/'));
        if (exact != null) return exact.replace('/', '.');
        int split = text.indexOf("::");
        if (split > 0) return remapText(text.substring(0, split), names) + text.substring(split);
        // Descriptor owners, including refmap values such as Lowner;method()V.
        String result = text;
        for (var e : names.entrySet()) result = result.replace("L" + e.getKey() + ";", "L" + e.getValue() + ";");
        return result;
    }
    private void put(String name, JsonElement value) { resources.put(name, JSON.toJson(value).getBytes(StandardCharsets.UTF_8)); }
}
