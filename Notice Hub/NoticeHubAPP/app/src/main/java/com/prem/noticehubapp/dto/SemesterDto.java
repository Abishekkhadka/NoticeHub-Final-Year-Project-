package com.prem.noticehubapp.dto;

public class SemesterDto {
    private Long id;
    private String name;

    public Long getId() { return id; }
    public String getName() { return name; }

    // This is the new method that fixes the dropdown display issue.
    @Override
    public String toString() {
        return name;
    }
}
