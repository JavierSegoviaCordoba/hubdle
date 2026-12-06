package com.java;

import org.gradle.api.Plugin;
import org.gradle.api.Project;

public class SandboxPlugin implements Plugin<Project> {

    @Override
    public void apply(Project project) {
        project.getTasks().register("sandbox");
    }
}
