package com.placewise.ats;

/**
 * Categories and percentage weights for the PlaceWise ATS resume scoring model.
 * Total weight = 100%.
 */
public enum ATSScoreCategory {
    TECHNICAL_SKILLS("Technical Skills Matching", 35),
    REQUIRED_KEYWORDS("Required Keywords", 25),
    RELEVANT_PROJECTS("Relevant Projects", 15),
    EDUCATION("Education Requirements", 10),
    CERTIFICATIONS("Certifications", 5),
    RESUME_COMPLETENESS("Resume Completeness", 10);

    private final String displayName;
    private final int weight;

    ATSScoreCategory(String displayName, int weight) {
        this.displayName = displayName;
        this.weight = weight;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getWeight() {
        return weight;
    }
}
