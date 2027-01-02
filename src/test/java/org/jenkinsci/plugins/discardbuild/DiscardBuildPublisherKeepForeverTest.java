package org.jenkinsci.plugins.discardbuild;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import hudson.model.FreeStyleProject;
import org.junit.jupiter.api.Test;
import org.jvnet.hudson.test.Issue;
import org.jvnet.hudson.test.JenkinsRule;
import org.jvnet.hudson.test.junit.jupiter.WithJenkins;

/**
 * Checks that builds marked "Keep this build forever" are never discarded.
 */
@WithJenkins
class DiscardBuildPublisherKeepForeverTest {

    @Test
    @Issue("JENKINS-65823")
    void numToKeepSkipsKeptBuild(JenkinsRule r) throws Exception {
        assertKeptBuildSurvives(
                r,
                new DiscardBuildPublisher(
                        "", "", "1", "", false, false, false, false, false, "", "", "", false, false));
    }

    @Test
    @Issue("JENKINS-65823")
    void statusToDiscardSkipsKeptBuild(JenkinsRule r) throws Exception {
        assertKeptBuildSurvives(
                r,
                new DiscardBuildPublisher("", "", "", "", true, false, false, false, false, "", "", "", true, false));
    }

    @Test
    @Issue("JENKINS-65823")
    void regexpSkipsKeptBuild(JenkinsRule r) throws Exception {
        assertKeptBuildSurvives(
                r,
                new DiscardBuildPublisher(
                        "", "", "", "", false, false, false, false, false, "", "", "Finished: SUCCESS", true, false));
    }

    private static void assertKeptBuildSurvives(JenkinsRule r, DiscardBuildPublisher publisher) throws Exception {
        FreeStyleProject project = r.createFreeStyleProject();
        r.buildAndAssertSuccess(project).keepLog(true);
        r.buildAndAssertSuccess(project);
        r.buildAndAssertSuccess(project); // last completed build, protected when keepLastBuilds is set

        project.getPublishersList().add(publisher);
        r.buildAndAssertSuccess(project);

        assertNotNull(project.getBuildByNumber(1), "build marked to be kept forever");
        assertNull(project.getBuildByNumber(2), "build not marked to be kept");
        assertNotNull(project.getBuildByNumber(4), "build that ran the publisher");
    }
}
