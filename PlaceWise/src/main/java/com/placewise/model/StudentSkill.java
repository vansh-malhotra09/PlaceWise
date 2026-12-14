package com.placewise.model;

/**
 * Represents a student-skill association with proficiency level.
 */
public class StudentSkill {
    private int id;
    private int studentId;
    private int skillId;
    private ProficiencyLevel proficiencyLevel;

    // Transient: populated from JOIN
    private String skillName;
    private String skillCategory;

    public StudentSkill() {
        this.proficiencyLevel = ProficiencyLevel.INTERMEDIATE;
    }

    public StudentSkill(int studentId, int skillId, ProficiencyLevel proficiencyLevel) {
        this.studentId = studentId;
        this.skillId = skillId;
        this.proficiencyLevel = proficiencyLevel;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }

    public int getSkillId() { return skillId; }
    public void setSkillId(int skillId) { this.skillId = skillId; }

    public ProficiencyLevel getProficiencyLevel() { return proficiencyLevel; }
    public void setProficiencyLevel(ProficiencyLevel proficiencyLevel) { this.proficiencyLevel = proficiencyLevel; }

    public String getSkillName() { return skillName; }
    public void setSkillName(String skillName) { this.skillName = skillName; }

    public String getSkillCategory() { return skillCategory; }
    public void setSkillCategory(String skillCategory) { this.skillCategory = skillCategory; }

    @Override
    public String toString() {
        return "StudentSkill{studentId=" + studentId + ", skill='" + skillName +
               "', level=" + proficiencyLevel + '}';
    }
}
