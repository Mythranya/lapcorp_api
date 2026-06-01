package runner;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.annotations.AfterSuite;

import java.io.File;

/**
 * TestNG runner for the Labcorp API BDD scenarios.
 */
@CucumberOptions(
        features = "classpath:features/api/sample-request.feature",
        glue = {"stepdefinitions.api"},
        plugin = {
                "pretty",
                "html:target/cucumber/cucumber.html"
        },
        monochrome = true
)
public class ApiTestRunner extends AbstractTestNGCucumberTests {

        @AfterSuite
        public void printReportPath() {
                String reportPath = System.getProperty("user.dir") + "/target/cucumber/cucumber.html";
                File reportFile = new File(reportPath);

                System.out.println("\n========================================================================");
                System.out.println("EXECUTION COMPLETE! CLICK LINK TO VIEW NATIVE REPORT:");
                System.out.println("file:///" + reportFile.getAbsolutePath().replace("\\", "/"));
                System.out.println("========================================================================\n");
        }
}
