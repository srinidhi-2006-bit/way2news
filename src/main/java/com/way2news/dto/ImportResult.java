package com.way2news.dto;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Summary of one "fetch latest news" run. */
public class ImportResult {

    private final String provider;
    private final String trigger;
    private final Instant startedAt;
    private Instant finishedAt;
    private int fetched;
    private int imported;
    private int duplicates;
    private int skipped;
    private final Map<String, Integer> importedByCategory = new LinkedHashMap<>();
    private final List<String> errors = new ArrayList<>();
    /** Non-error remarks, e.g. "Sports: the provider returned no stories". */
    private final List<String> notes = new ArrayList<>();

    public ImportResult(String provider, String trigger, Instant startedAt) {
        this.provider = provider;
        this.trigger = trigger;
        this.startedAt = startedAt;
    }

    public void addFetched(int n) { fetched += n; }
    public void addDuplicate() { duplicates++; }
    public void addSkipped() { skipped++; }
    public void addImported(String category) {
        imported++;
        importedByCategory.merge(category, 1, Integer::sum);
    }
    public void addError(String message) { errors.add(message); }
    public void addNote(String message) { notes.add(message); }
    public void finish() { finishedAt = Instant.now(); }

    public String getProvider() { return provider; }
    public String getTrigger() { return trigger; }
    public Instant getStartedAt() { return startedAt; }
    public Instant getFinishedAt() { return finishedAt; }
    public int getFetched() { return fetched; }
    public int getImported() { return imported; }
    public int getDuplicates() { return duplicates; }
    public int getSkipped() { return skipped; }
    public Map<String, Integer> getImportedByCategory() { return importedByCategory; }
    public List<String> getErrors() { return errors; }
    public List<String> getNotes() { return notes; }
    public boolean isSuccess() { return errors.isEmpty(); }
}
