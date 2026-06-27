package jp.igapyon.mikumsofficecore;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ZipReadResult {
    private final List<ZipEntry> entries;
    private final List<OfficeDiagnostic> diagnostics;

    public ZipReadResult(List<ZipEntry> entries, List<OfficeDiagnostic> diagnostics) {
        this.entries = Collections.unmodifiableList(new ArrayList<ZipEntry>(entries));
        this.diagnostics = Collections.unmodifiableList(new ArrayList<OfficeDiagnostic>(diagnostics));
    }

    public List<ZipEntry> getEntries() {
        return entries;
    }

    public List<OfficeDiagnostic> getDiagnostics() {
        return diagnostics;
    }
}
