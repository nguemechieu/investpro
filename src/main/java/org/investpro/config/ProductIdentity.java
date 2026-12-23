package org.investpro.config;

/** Display identity only. Stable package, artifact and account identities remain unchanged. */
public final class ProductIdentity {
    public static final String NAME = "TradeAdviser Professional";
    public static final String DESCRIPTION = "Multi-Asset Financial Workstation";
    public static final String TAGLINE = "Global markets. Advanced research. Intelligent execution.";
    public static final String BRAND_ICON_RESOURCE = "images/tradeadviser-brand.png";
    public static final String COMPANY = "SOPOTEK, INC.";

    private ProductIdentity() {
    }

    public static String windowTitle(String workspace) {
        return workspace == null || workspace.isBlank() ? NAME : NAME + " | " + workspace.strip();
    }

    public static String about() {
        return NAME + "\n" + DESCRIPTION + "\n" + TAGLINE + "\n" + COMPANY;
    }
}
