package entity;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class PaperLibrary {

    private final List<String> savedUrls;
    // Personal tags are attached to a saved URL, not to shared search results.
    private final Map<String, Set<String>> geneTags = new LinkedHashMap<>();

    public PaperLibrary() {
        this.savedUrls = new ArrayList<>();
    }

    public boolean savePaper(String url) {
        if (savedUrls.contains(url)) {
            return false;
        }
        savedUrls.add(url);
        return true;
    }

    public boolean removePaper(String url) {
        geneTags.remove(url);
        return savedUrls.remove(url);
    }

    public boolean addGeneTag(String url, String geneId) {
        if (!containsPaper(url)) {
            throw new IllegalArgumentException("Paper is not in this library.");
        }
        if (geneId == null || geneId.isBlank()) {
            throw new IllegalArgumentException("Gene ID cannot be empty.");
        }
        return geneTags.computeIfAbsent(url, key -> new LinkedHashSet<>()).add(geneId);
    }

    public List<String> getGeneTags(String url) {
        return List.copyOf(geneTags.getOrDefault(url, Set.of()));
    }

    public boolean containsPaper(String url) {
        return savedUrls.contains(url);
    }

    public List<String> getSavedUrls() {
        return List.copyOf(savedUrls);
    }
}
