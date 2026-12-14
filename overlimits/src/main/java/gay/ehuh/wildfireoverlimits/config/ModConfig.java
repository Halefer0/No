package gay.ehuh.wildfireoverlimits.config;

/** Local feature-toggle settings compatible with Over The Limits 1.1.8. */
public final class ModConfig {
    private boolean enabled = true;
    private boolean apiEnabled = false;
    private String apiUrl = "https://api.ehis.gay";
    private boolean uploadEnabled = false;
    private boolean debug = false;
    private boolean moreDebug = false;
    private String legalAcceptedApi = "";

    public boolean isEnabled() { return enabled; }
    public boolean isApiEnabled() { return apiEnabled; }
    public String getApiUrl() { return apiUrl; }
    public boolean isUploadEnabled() { return uploadEnabled; }
    public boolean isDebug() { return debug; }
    public boolean isMoreDebug() { return moreDebug; }
    public String getLegalAcceptedApi() { return legalAcceptedApi; }

    public void setEnabled(boolean value) { enabled = value; }
    public void setApiEnabled(boolean value) { apiEnabled = value; }
    public void setApiUrl(String value) { if (value != null && !value.trim().isEmpty()) apiUrl = value.trim(); }
    public void setUploadEnabled(boolean value) { uploadEnabled = value; }
    public void setDebug(boolean value) { debug = value; }
    public void setMoreDebug(boolean value) { moreDebug = value; }
    public void setLegalAcceptedApi(String value) { legalAcceptedApi = value == null ? "" : value; }
}
