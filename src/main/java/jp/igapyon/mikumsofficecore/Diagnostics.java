package jp.igapyon.mikumsofficecore;

public final class Diagnostics {
    private Diagnostics() {
    }

    public static OfficeDiagnostic createDiagnostic(
            DiagnosticSeverity severity,
            String code,
            String message) {
        return createDiagnostic(severity, code, message, null);
    }

    public static OfficeDiagnostic createDiagnostic(
            DiagnosticSeverity severity,
            String code,
            String message,
            String path) {
        return new OfficeDiagnostic(severity, code, message, path);
    }
}
