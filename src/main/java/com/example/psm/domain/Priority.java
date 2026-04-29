package com.example.psm.domain;

public enum Priority {
    IMPORTANT_URGENT(1, "중요 & 긴급", "danger"),
    IMPORTANT        (2, "중요",        "warning"),
    URGENT           (3, "긴급",        "primary"),
    NONE             (4, "해당없음",    "secondary");

    private final int    order;
    private final String label;
    private final String badgeColor;

    Priority(int order, String label, String badgeColor) {
        this.order      = order;
        this.label      = label;
        this.badgeColor = badgeColor;
    }

    public int    getOrder()      { return order; }
    public String getLabel()      { return label; }
    public String getBadgeColor() { return badgeColor; }
}
