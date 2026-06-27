package jp.igapyon.mikumsofficecore;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class OfficePackage {
    private final List<ZipEntry> entries;
    private final OpcContentTypes contentTypes;
    private final List<OfficeDiagnostic> diagnostics;

    public OfficePackage(List<ZipEntry> entries, OpcContentTypes contentTypes, List<OfficeDiagnostic> diagnostics) {
        this.entries = Collections.unmodifiableList(new ArrayList<ZipEntry>(entries));
        this.contentTypes = contentTypes;
        this.diagnostics = Collections.unmodifiableList(new ArrayList<OfficeDiagnostic>(diagnostics));
    }

    public List<ZipEntry> getEntries() {
        return entries;
    }

    public OpcContentTypes getContentTypes() {
        return contentTypes;
    }

    public List<OfficeDiagnostic> getDiagnostics() {
        return diagnostics;
    }
}
