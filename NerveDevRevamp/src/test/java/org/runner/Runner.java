package org.runner;

import org.junit.AfterClass;
import org.junit.runner.RunWith;
import org.report.Report;

import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;
import io.cucumber.junit.CucumberOptions.SnippetType;

@RunWith(Cucumber.class)
@CucumberOptions(features = "E:\\Selenium\\NerveDevRevamp\\src\\test\\resources\\NerveFeatures\\Nerve.feature", 
					snippets = SnippetType.CAMELCASE, 
					glue = "org.nerve2026",
					tags="@CreateTicket",
					plugin = {"pretty", 
							"html:target/cucumber-report.html", 
							"json:target/cucumber.json" 
							}, 
					monochrome = true)
public class Runner {

	@AfterClass
	public static void report() {
		Report.generateReport();
	}
}
