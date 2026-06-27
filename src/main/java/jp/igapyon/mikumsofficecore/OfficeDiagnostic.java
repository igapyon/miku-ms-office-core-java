package jp.igapyon.mikumsofficecore;

public final class OfficeDiagnostic {
    private final DiagnosticSeverity severity;
    private final String code;
    private final String message;
    private final String path;

    public OfficeDiagnostic(DiagnosticSeverity severity, String code, String message, String path) {
        this.severity = severity;
        this.code = code;
        this.message = message;
        this.path = path;
    }

    public DiagnosticSeverity getSeverity() {
        return severity;
    }

    public String getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    public String getPath() {
        return path;
    }
}
