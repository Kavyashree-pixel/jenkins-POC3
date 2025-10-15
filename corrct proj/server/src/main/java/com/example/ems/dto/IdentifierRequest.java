public class IdentifierRequest {
    private String identifier; // can be username OR email
    public String getIdentifier() { return identifier; }
    public void setIdentifier(String identifier) { this.identifier = identifier == null ? null : identifier.trim(); }
}
