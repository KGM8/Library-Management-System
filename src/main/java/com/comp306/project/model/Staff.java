package com.comp306.project.model;

public class Staff extends Person {
    private String role;
    private String branch;

    public Staff() {
    }

    public Staff(String id, String firstName, String lastName, String email, String role, String branch) {
        super(id, firstName, lastName, email);
        this.role = role;
        this.branch = branch;
    }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getBranch() { return branch; }
    public void setBranch(String branch) { this.branch = branch; }
}
