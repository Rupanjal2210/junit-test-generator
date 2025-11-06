package com.junit.generator.plugin;

import org.apache.maven.plugin.AbstractMojo;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugins.annotations.LifecyclePhase;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;

@Mojo(name = "generate-tests", defaultPhase = LifecyclePhase.GENERATE_SOURCES)
public class MavenPlugin extends AbstractMojo {

    @Parameter(defaultValue = "${project.build.directory}/generated-sources/junit", property = "outputDirectory", required = true)
    private String outputDirectory;

    @Override
    public void execute() throws MojoExecutionException {
        getLog().info("Starting JUnit test generation...");
        // Logic to analyze classes and generate JUnit tests
        // This will involve using ClassAnalyzer and TestGenerator
        // Output generated tests to outputDirectory
        getLog().info("JUnit test generation completed.");
    }
}