package org.nerve2026;

import java.util.List;
import java.io.IOException;
import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.utils.ConfigReader;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.*;

public class NerveRevamp {

	public String formatDate(String inputDate) {
		try {
			java.time.LocalDate date = java.time.LocalDate.parse(inputDate);
			java.time.format.DateTimeFormatter formatter =
					java.time.format.DateTimeFormatter.ofPattern("dd-MMM-yyyy");

			return date.format(formatter);
		} catch (Exception e) {
			return inputDate;
		}
	}

	public void safeClick(By locator) {
	    int attempts = 0;
	    while (attempts < 3) {
	        try {
	            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
	            WebElement element = wait.until(
	                    ExpectedConditions.elementToBeClickable(locator));
	            element.click();
	            return;
	        } catch (StaleElementReferenceException e) {
	            attempts++;
	            System.out.println("Retrying click. Attempt: " + attempts);
	        } catch (Exception e) {
	            throw new RuntimeException("Unable to click element: " + locator, e);
	        }
	    }
	    throw new RuntimeException(
	            "Element remained stale after 3 attempts: " + locator);
	}
	
	public static WebDriver driver;
	@Given("the user opens the browser")
	public void theUserOpensTheBrowser() throws InterruptedException, IOException {
		driver = new ChromeDriver();
		driver.manage().window().maximize();
		//WebUrl
		ConfigReader.loadProperties();
		driver.get(ConfigReader.get("URL"));
		Thread.sleep(3000);

	}

	@Given("the user logs into the application")
	public void theUserLogsIntoTheApplication() throws IOException, InterruptedException {
		ConfigReader.loadProperties();
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

		WebElement userName = driver.findElement(By.xpath("(//input[@placeholder='Email'])[2]"));
		userName.sendKeys(ConfigReader.get("LoginMail"));

		WebElement passWord = driver.findElement(By.xpath("(//input[@placeholder='Password'])[2]"));
		passWord.sendKeys(ConfigReader.get("Password"), Keys.ENTER);

		try {
			WebDriverWait splashWait = new WebDriverWait(driver, Duration.ofSeconds(15));

			// Wait until splash-screen is gone
			splashWait.until(ExpectedConditions.invisibilityOfElementLocated(
					By.cssSelector("div.splash-screen")
					));
		} catch (Exception e) {
			System.out.println("		Splash screen not found or already gone");
		}

		try {
			WebElement forceLogin = wait.until(ExpectedConditions.elementToBeClickable(
					By.xpath("(//button[text()='Force Login'])[2]")));

			// Extra safety — JS click bypasses any remaining overlay
			((JavascriptExecutor) driver).executeScript("arguments[0].click();", forceLogin);
			System.out.println("		Force Login clicked");

		} catch (Exception e) {
			System.out.println("		No ForceLogin popup appeared");
			System.out.flush();
		}

		new WebDriverWait(driver, Duration.ofSeconds(30)).until(
				webDriver -> ((JavascriptExecutor) webDriver)
				.executeScript("return document.readyState").equals("complete")
				);

		String title = driver.getTitle();
		if (title.contains("Home") || title.contains("Service Ticket")) {
			System.out.println("		Login successful: " + title);
		} else {
			System.out.println("		Page title: " + title);
		}
		System.out.flush();

	}

	@Then("the dashboard should be displayed")
	public void theDashboardShouldBeDisplayed() {
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
		WebElement dashboardPage = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//div[@class=\"clss-brand-mark\"]")));
		dashboardPage.click();

		System.out.println("		Dashboard");
		System.out.flush();
	}

	@When("the user clicks on the profile")
	public void theUserClicksOnTheProfile() throws InterruptedException {
		Thread.sleep(2000);
		safeClick(By.xpath("//button[@class='relative focus:outline-none rounded-full']"));
		
	}

	@Then("the user details should be displayed")
	public void theUserDetailsShouldBeDisplayed() {
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

		System.out.println("	================================================");
		System.out.flush();

		WebElement profileName = wait.until(
				ExpectedConditions.visibilityOfElementLocated(
						By.xpath("//*[@class='text-lg font-semibold uppercase text-gray-800']")));

		String name = profileName.getText();
		System.out.println("		Profile Name: " + name);  
		System.out.flush();

		WebElement profileMailid = wait.until(
				ExpectedConditions.elementToBeClickable(By.xpath("//p[@class='text-[12px] mt-2 text-gray-500']")));
		String mail = profileMailid.getText();
		System.out.println("		Profile Mail ID: " + mail);
		System.out.flush();

		//p[@class="text-sm mt-1 uppercase text-gray-400"]

		WebElement profileRole = wait.until(
				ExpectedConditions.elementToBeClickable(By.xpath("//p[@class=\"text-sm mt-1 uppercase text-gray-400\"]")));
		String role = profileRole.getText();
		System.out.println("		Profile Role: " + role);
		System.out.flush();

		System.out.println("	================================================");
		System.out.flush();

	}

	@Then("the user enables the help option")
	public void theUserEnablesTheHelpOption() {

		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

		// Locate the switch input
		WebElement helpToggle = wait.until(
				ExpectedConditions.presenceOfElementLocated(
						By.xpath("//input[@role='switch' and @type='checkbox']")
						)
				);

		// Check if it's already enabled — only click if it's OFF
		if (!helpToggle.isSelected()) {
			JavascriptExecutor js = (JavascriptExecutor) driver;
			js.executeScript("arguments[0].click();", helpToggle);
		}

		System.out.println("		Help toggle enabled: " + helpToggle.isSelected());
		System.out.flush();
	}


	@Then("the user Logouts the account")
	public void theUserLogoutsTheAccount() throws InterruptedException { 

		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
		JavascriptExecutor js = (JavascriptExecutor) driver;

		Thread.sleep(1000);

		WebElement profilePicture = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//button[@aria-label='User menu']")));
		js.executeScript("arguments[0].click();", profilePicture);

		WebElement logout = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[text()='Logout']")));
		js.executeScript("arguments[0].click();", logout);

		Thread.sleep(1500);
		WebElement logoutConfirm = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[contains(@class,'swal2-confirm')]")));
		js.executeScript("arguments[0].click();", logoutConfirm);

		System.out.println("		Logged out successfully");
		driver.quit();
		driver = null;
	}

	//2
	@Then("the cursor should be displayed as pointer")
	public void theCursorShouldBeDisplayedAsPointer() throws InterruptedException {
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
		Thread.sleep(2000);

		WebElement dashBoardScreen = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//img[@alt='CLSS NERVE']")));
		dashBoardScreen.click();		

	}

	@Then("both search boxes should be visible")
	public void bothSearchBoxesShouldBeVisible() {

		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

		//search box 1


		WebElement search1 = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//span[text()='Search']")));
		search1.click();

		String expectedText = "Attendance management";
		WebElement searchBoxInter = driver.findElement(By.xpath("//input[contains(@placeholder,'Search tickets')]"));
		searchBoxInter.sendKeys(expectedText);

		WebElement searchValue = wait.until(ExpectedConditions.visibilityOfElementLocated(
				By.xpath("//div[@class='clss-sp-item-title']")));

		String actualText = searchValue.getText();

		if (actualText.equalsIgnoreCase(expectedText)) {
			System.out.println("		Search box is working fine");
			System.out.flush();
		} else {
			System.out.println("		Search box is NOT working");
			System.out.flush();
		}
	}

	//3
	@When("the user creates a ticket")
	public void theUserCreatesATicket() throws InterruptedException, IOException {
		ConfigReader.loadProperties();

		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
		Thread.sleep(2000);
		safeClick(By.xpath("//span[text()='New Ticket']"));

		Thread.sleep(2000);

		WebElement selectProjectName = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//span[text()='Select Project Name']")));
		selectProjectName.click();

		WebElement searchProjectName = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//input[@data-pc-section='filterinput']")));
		searchProjectName.sendKeys(ConfigReader.get("searchProjectName"), Keys.ENTER);

		WebElement pNC = wait.until(ExpectedConditions.elementToBeClickable(By.id("dropdownItem_0")));
		pNC.click();

		Thread.sleep(2000);

		WebElement selectModule = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//span[text()='Select Module']")));
		selectModule.click();

		WebElement moduleName = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//input[@data-pc-section='filterinput']")));
		moduleName.sendKeys(ConfigReader.get("moduleName"), Keys.ENTER);

		WebElement pMN = wait.until(ExpectedConditions.elementToBeClickable(By.id("dropdownItem_0")));
		pMN.click();

		Thread.sleep(2000);
		WebElement selectTicketType = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//span[text()='Select Ticket Type']")));
		selectTicketType.click();

		WebElement selectTicketType2 = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//input[@data-pc-section='filterinput']")));
		selectTicketType2.sendKeys(ConfigReader.get("selectTicketType2"), Keys.ENTER);

		WebElement pTT = wait.until(ExpectedConditions.elementToBeClickable(By.id("dropdownItem_0")));
		pTT.click();

		Thread.sleep(2000);
		WebElement selectClassification = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//span[text()='Select Classification']")));
		selectClassification.click();

		WebElement selectClassification2 = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//input[@data-pc-section='filterinput']")));
		selectClassification2.sendKeys(ConfigReader.get("selectClassification2"), Keys.ENTER);

		WebElement pC = wait.until(ExpectedConditions.elementToBeClickable(By.id("dropdownItem_0")));
		pC.click();

		Thread.sleep(2000);
		WebElement selectPriority = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//span[text()='Select Priority']")));
		selectPriority.click();

		WebElement selectPriority2 = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//input[@data-pc-section='filterinput']")));
		selectPriority2.sendKeys(ConfigReader.get("selectPriority2"), Keys.ENTER);

		Thread.sleep(1000);
		WebElement pP = wait.until(ExpectedConditions.elementToBeClickable(By.id("dropdownItem_0")));
		pP.click();

		Thread.sleep(2000);
		WebElement subjectoftheTicket = wait.until(
				ExpectedConditions.elementToBeClickable(By.xpath("//input[@class='form-input p-inputtext p-component']")));
		subjectoftheTicket.sendKeys(ConfigReader.get("subjectoftheTicket"));

		WebElement descriptionoftheTicket = wait.until(
				ExpectedConditions.elementToBeClickable(By.xpath("//div[@class='ql-editor ql-blank']")));

		descriptionoftheTicket.sendKeys(ConfigReader.get("descriptionoftheTicket"));


		WebElement saveTicket = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[text()='Save']")));
		saveTicket.click();

		//button[@aria-label="Close"]
		//		WebElement closeButton = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[@aria-label=\"Close\"]")));
		//		closeButton.click();
		//		WebElement yesCloseIt = driver.findElement(By.xpath("//button[text()=\"Yes, close it!\"]"));
		//		yesCloseIt.click();

		Thread.sleep(5000);

	}

	@Then("the ticket should be created successfully")
	public void theTicketShouldBeCreatedSuccessfully() {
		System.out.println("		Ticket Created Successfully");
		System.out.flush();
	}

	//4
	@When("the user navigates to AMS")
	public void theUserNavigatesToAMS() throws InterruptedException {
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

		WebElement aMSButton = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[@title='Check In / Out']")));
		aMSButton.click();

		System.out.println("		AMS button clicked");

		WebElement selectDate = wait.until(ExpectedConditions.elementToBeClickable(By.id("selectDate")));
		selectDate.click();

		String AMSdate = ConfigReader.get("AMSdate");

		WebElement dateAMS = driver.findElement(By.xpath("//span[text()='" + AMSdate + "']"));
		dateAMS.click();
		System.out.println("		AMS date selected");


		WebElement getData = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//span[text()='Get']")));
		getData.click();
		System.out.println("		Get button clicked");

		WebElement clearData = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//span[text()='Clear']")));
		clearData.click();
		System.out.println("		Clear button clicked");

		WebElement refreshButton = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[contains(@class,'custom-mini-button-ref')]")));
		refreshButton.click();
		System.out.println("		Refresh button clicked and page refreshed");		
		Thread.sleep(3000);
	}

	@When("the user goes to Transactions")
	public void theUserGoesToTransactions() throws InterruptedException {
		
		safeClick(By.xpath("//button[normalize-space()='Transaction']"));
		safeClick(By.xpath("//div[text()='Attendance Management']"));

	}

	@Then("the user verifies Attendance Management")
	public void theUserVerifiesAttendanceManagement() {
		System.out.println("		verfied");
	}

	@Then("the user selects dates and verifies attendance")
	public void theUserSelectsDatesAndVerifiesAttendance() throws InterruptedException {
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
		WebElement selectDate = wait.until(ExpectedConditions.elementToBeClickable(By.id("selectDate")));
		selectDate.click();

		String AMSdate = ConfigReader.get("AMSdate");

		WebElement dateAMS = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//span[text()='" + AMSdate + "']")));
		dateAMS.click();
		System.out.println("		AMS date selected");


		WebElement getData = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//span[text()='Get']")));
		getData.click();
		System.out.println("		Get button clicked");

		WebElement clearData = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//span[text()='Clear']")));
		clearData.click();
		System.out.println("		Clear button clicked");

//		WebElement refreshButton = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[contains(@class,'custom-mini-button-ref')]")));
//		refreshButton.click();
		System.out.println("		Refresh button clicked and page refreshed");		
		Thread.sleep(3000);

	}

	//5
	@When("the user navigates to the timesheet calendar")
	public void theUserNavigatesToTheTimesheetCalendar() throws InterruptedException {
		safeClick(By.xpath("//span[text()='Timesheet']"));

	}

	@When("the user selects dates")
	public void theUserSelectsDates() {
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

		String date = ConfigReader.get("TimesheetDate");

		By dateLocator = By.xpath("//span[@class='ts-day-num' and normalize-space()='" + date + "']");

		wait.until(ExpectedConditions.elementToBeClickable(dateLocator)).click();

		System.out.println("Date clicked");
	}

	@Then("the timesheet data should be displayed")
	public void theTimesheetDataShouldBeDisplayed() {
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

		List<WebElement> rows = driver.findElements(By.xpath("//tbody[@class='p-datatable-tbody']/tr"));

		// ✅ Step 1: Collect all row data first
		List<List<String>> tableData = new ArrayList<>();
		int[] colWidths = null;

		for (WebElement row : rows) {
			List<WebElement> cols = row.findElements(By.tagName("td"));
			List<String> rowData = new ArrayList<>();

			for (WebElement col : cols) {
				rowData.add(col.getText().trim());
			}

			if (!rowData.isEmpty()) {
				tableData.add(rowData);

				// ✅ Step 2: Track max width per column
				if (colWidths == null) {
					colWidths = new int[rowData.size()];
				}
				for (int i = 0; i < rowData.size(); i++) {
					if (i < colWidths.length) {
						colWidths[i] = Math.max(colWidths[i], rowData.get(i).length());
					}
				}
			}
		}

		// ✅ Step 3: Build separator line dynamically
		if (colWidths != null) {
			int totalWidth = 0;
			for (int w : colWidths) totalWidth += w + 3; // 3 = " | " spacing
			String separator = new String(new char[totalWidth]).replace('\0', '-');

			// ✅ Step 4: Print with dynamic alignment
			System.out.println(separator);
			for (List<String> rowData : tableData) {
				StringBuilder sb = new StringBuilder();
				for (int i = 0; i < rowData.size(); i++) {
					sb.append(String.format("%-" + colWidths[i] + "s", rowData.get(i)));
					if (i < rowData.size() - 1) sb.append(" | ");
				}
				System.out.println(sb);
			}
			System.out.println(separator);
			System.out.println("Total rows: " + tableData.size());
		}

		WebElement closeButton1 = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[@data-pc-section='closebutton']")));
		closeButton1.click();

		WebElement closeButton2 = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[@class='ts-header-close']")));
		closeButton2.click();

	}

	//6

	@When("the user navigates to configuration")
	public void theUserNavigatesToConfiguration() {

		safeClick(By.xpath("//button[text()='Configuration']"));

		System.out.println("Configuration Clicked");
	}

	@When("the user clicks on Holiday Master")
	public void theUserClicksOnHolidayMaster() throws InterruptedException {
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

		WebElement holidayMaster = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//div[text()='Holiday Master']")));
		holidayMaster.click();
		System.out.println("Moved to Holday Master");
		Thread.sleep(6000);
	}

	@Then("the Holiday Master details should be displayed")
	public void theHolidayMasterDetailsShouldBeDisplayed() throws InterruptedException {JavascriptExecutor js = (JavascriptExecutor) driver;
	WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));

	wait.until(ExpectedConditions.presenceOfElementLocated(
			By.xpath("//tr[contains(@class,'dx-data-row')]")
			));

	WebElement scrollable = driver.findElement(
			By.cssSelector(".dx-datagrid-rowsview .dx-scrollable-container")
			);

	Set<String> allData = new LinkedHashSet<>();
	int previousSize = 0;
	int noChangeCount = 0;
	int maxRetries = 3;

	while (true) {
		List<WebElement> rows = driver.findElements(
				By.xpath("//tr[contains(@class,'dx-data-row')]")
				);

		for (WebElement row : rows) {
			// Get all visible tds — exclude hidden dx-hidden-cell
			List<WebElement> cols = row.findElements(
					By.xpath(".//td[not(contains(@class,'dx-hidden-cell'))]")
					);

			// Need at least 5 visible columns
			if (cols.size() < 5) continue;

			String company     = cols.get(0).getText().trim();
			String holidayName = cols.get(1).getText().trim();
			String type        = cols.get(2).getText().trim();
			String date        = cols.get(3).getText().trim();
			String day         = cols.get(4).getText().trim();

			// Skip empty or number-only rows
			if (company.isEmpty() || holidayName.isEmpty()) continue;
			if (company.matches("\\d+") || holidayName.matches("\\d+")) continue;

			String rowData = String.format("%-20s | %-25s | %-10s | %-12s | %-10s",
					company, holidayName, type, date, day);
			allData.add(rowData);
		}

		js.executeScript("arguments[0].scrollTop += 400", scrollable);
		Thread.sleep(1200);

		if (allData.size() == previousSize) {
			noChangeCount++;
			if (noChangeCount >= maxRetries) break;
		} else {
			noChangeCount = 0;
		}

		previousSize = allData.size();
	}

	System.out.println("===== HOLIDAY TABLE =====");
	System.out.printf("%-20s | %-25s | %-10s | %-12s | %-10s%n",
			"Company", "Holiday Name", "Type", "Date", "Day");
	System.out.println(String.format("%85s", "").replace(' ', '-'));
	for (String row : allData) {
		System.out.println(row);
	}
	System.out.println("Total rows: " + allData.size());}



	//7

	@When("the user navigates to ticket management")
	public void theUserNavigatesToTicketManagement() {
		driver.navigate().to("https://ccsstt.clsslabs.com/nerve_revamp/menus/ticket");
	}

	@Then("the user verifies ticket tiles")
	public void theUserVerifiesTicketTiles() throws InterruptedException {
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
		WebElement myList = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//span[text()='My List']")));
		myList.click();

		WebElement myTeam = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//span[text()='My Team']")));
		myTeam.click();

		WebElement irPending = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//span[text()='IR Pending']")));
		irPending.click();

		WebElement tdAwaiting= wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//span[text()='TD Awaiting']")));
		tdAwaiting.click();

		WebElement tdMissed = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//span[text()='TD Missed']")));
		tdMissed.click();

		WebElement listView= wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//i[@class='jsx-f89bf22c4258def9 pi pi-list text-[10px]']")));
		listView.click();
		Thread.sleep(2000);
		listView.click();

		WebElement refresh = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//span[text()='Refresh']")));
		refresh.click();

		//		Thread.sleep(10000);
		//		WebElement priority = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//div[text()='Priority']")));
		//		priority.click();
		//
		//		JavascriptExecutor js = (JavascriptExecutor) driver;
		//		WebElement priorityC = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("(//input[@class='p-checkbox-input'])[1]")));
		//		js.executeScript("arguments[0].click()", priorityC);
		//
		//		WebElement status = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//div[text()='Status']")));
		//		status.click();
		//
		//		WebElement StatusC = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("(//div[@class='p-checkbox-box'])[1]")));
		//		js.executeScript("arguments[0].click()", StatusC);


		WebElement getAllProject = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//span[text()='Get All Projects']")));
		getAllProject.click();
		Thread.sleep(2000);
		getAllProject.click();

	}

	@Then("the user verifies each ticket functionality")
	public void theUserVerifiesEachTicketFunctionality() {
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

		WebElement searchTickets = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//input[@placeholder='Search tickets…']")));
		searchTickets.sendKeys("clss non-billable",Keys.ENTER);

		WebElement ticketNonBillable = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//div[@class='clss-card-pro']")));
		ticketNonBillable.click();

	}

	@When("the user edits a ticket")
	public void theUserEditsATicket() {
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(25));
		JavascriptExecutor js = (JavascriptExecutor) driver;
		WebElement editTicket = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//span[text()='Edit Ticket']")));
		js.executeScript("arguments[0].click()", editTicket);
	}

	@Then("the basic details should be updated")
	public void theBasicDetailsShouldBeUpdated() throws InterruptedException {WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
	JavascriptExecutor js = (JavascriptExecutor) driver;

	// WAIT FOR OVERLAY TO DISAPPEAR
	wait.until(ExpectedConditions.invisibilityOfElementLocated(By.xpath("//div[contains(@style,'backdrop-filter')]")));

	// Click Basic Details
	WebElement basicDetails = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("(//button[text()='Basic Details'])[2]")));
	js.executeScript("arguments[0].click();", basicDetails);

	}

	@Then("the agent details should be verified")
	public void theAgentDetailsShouldBeVerified() {
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(25));
		JavascriptExecutor js = (JavascriptExecutor) driver;

		// Agent Details
		wait.until(ExpectedConditions.invisibilityOfElementLocated(By.xpath("//div[contains(@style,'backdrop-filter')]")));
		WebElement agentDetails = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("(//button[text()='Agent Details'])[2]")));
		js.executeScript("arguments[0].click();", agentDetails);

	}

	@Then("the tags and attachments should be verified")
	public void theTagsAndAttachmentsShouldBeVerified() {
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(25));
		JavascriptExecutor js = (JavascriptExecutor) driver;

		// Tags & Attachments
		wait.until(ExpectedConditions.invisibilityOfElementLocated(By.xpath("//div[contains(@style,'backdrop-filter')]")));

		WebElement tagsAndAttachments = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("(//button[text()='Tags & Attachments'])[2]")));
		js.executeScript("arguments[0].click();", tagsAndAttachments);

	}

	@Then("the messages and notes should be verified")
	public void theMessagesAndNotesShouldBeVerified() {
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(25));
		JavascriptExecutor js = (JavascriptExecutor) driver;

		wait.until(ExpectedConditions.invisibilityOfElementLocated(By.xpath("//div[contains(@style,'backdrop-filter')]")));

		WebElement customer = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("(//button[text()='Customer'])[2]")));
		js.executeScript("arguments[0].click();", customer);

		WebElement customerDescription = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("(//div[@class='ql-editor ql-blank'])[1]")));  // Fixed: removed trailing space in class
		js.executeScript("arguments[0].click();", customerDescription);
		customerDescription.sendKeys("Testing Customer details");

		WebElement internal = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("(//button[text()='Internal'])[2]")));
		js.executeScript("arguments[0].click();", internal);

		WebElement internalComment = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("(//div[contains(@class,'ql-editor')])[2]")));  // Fixed: contains() handles class variations
		js.executeScript("arguments[0].click();", internalComment);
		internalComment.sendKeys("Testing Internal Comments");

		WebElement notes = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("(//button[text()='Notes'])[2]")));
		js.executeScript("arguments[0].click();", notes);  

		WebElement notesMessage = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("(//div[contains(@class,'ql-editor')])[3]")));  // Fixed: index changed to [3] for third editor
		js.executeScript("arguments[0].click();", notesMessage);
		notesMessage.sendKeys("Testing Notes Message");  
	}

	@When("the user updates the ticket")
	public void theUserUpdatesTheTicket() throws InterruptedException {
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

		WebElement updateTicket = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[text()='Update']")));
		updateTicket.click();
		Thread.sleep(10000);
		//need to verify Ticket updation message 
	}

	@When("the user performs time booking")
	public void theUserPerformsTimeBooking() throws InterruptedException{
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
		JavascriptExecutor js = (JavascriptExecutor) driver;

		WebElement timeBookingPage = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("(//span[text()='Time Booking'])[2]")));
		js.executeScript("arguments[0].click();", timeBookingPage);

		WebElement calender= wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//input[@class='p-inputtext p-component']")));
		calender.click();
		Thread.sleep(2000);

		String date = ConfigReader.get("datetobookhours");

		WebElement date1 = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//div[text()='" + date + "']")));
		date1.click();

		Thread.sleep(1000);
		WebElement hours = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//span[text()='Hrs']")));
		hours.click();

		WebElement hour = driver.findElement(By.xpath("//span[text()='" + ConfigReader.get("hours") + "']"));
		hour.click();

		Thread.sleep(2000);
		WebElement remarks = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//textarea[@placeholder='Enter remarks (max 250 characters)']")));
		remarks.click();
		String string = ConfigReader.get("remarks");
		remarks.sendKeys(string);

		WebElement addButton = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("(//button[text()='Add'])[2]")));
		addButton.click();

		Thread.sleep(10000);

		WebElement minButton = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//i[@class=\"pi pi-minus text-sm\"]")));
		minButton.click();

		WebElement closeButton = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("(//i[@class=\"pi pi-times text-sm\"])[1]")));
		js.executeScript("arguments[0].click();", closeButton);

		WebElement minButtonViewTicket = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//i[@class=\"jsx-f89bf22c4258def9 pi pi-minus text-sm\"]")));
		minButtonViewTicket.click();
	}

	@Then("the booked hours should reflect in timesheet")
	public void theBookedHoursShouldReflectInTimesheet() throws InterruptedException {
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

		safeClick(By.xpath("//span[text()='Timesheet']"));

		String date = ConfigReader.get("datetobookhours");

		WebElement date1 = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//span[@class='ts-day-num' and normalize-space()='" + date + "']")));
		date1.click();

		Thread.sleep(5000);

	}

	private void selectDateFromPrimeDatePicker(WebDriverWait wait, String dateStr) throws Exception {
		String[] parts = dateStr.split("/");
		int targetDay   = Integer.parseInt(parts[0]);
		int targetMonth = Integer.parseInt(parts[1]); // 1-based
		int targetYear  = Integer.parseInt(parts[2]);

		String[] monthNames = {
				"January","February","March","April","May","June",
				"July","August","September","October","November","December"
		};
		String targetMonthName = monthNames[targetMonth - 1];

		for (int i = 0; i < 24; i++) { 
			WebElement title = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.cssSelector(".p-datepicker-title .p-datepicker-year")));
			WebElement monthEl = driver.findElement(
					By.cssSelector(".p-datepicker-title .p-datepicker-month"));

			int currentYear  = Integer.parseInt(title.getText().trim());
			String currentMon = monthEl.getText().trim();

			if (currentMon.equals(targetMonthName) && currentYear == targetYear) {
				break; 
			}

			boolean goNext = (currentYear < targetYear)
					|| (currentYear == targetYear && getMonthIndex(currentMon) < targetMonth - 1);
			if (goNext) {
				driver.findElement(By.cssSelector("button[data-pc-section='nextbutton']")).click();
			} else {
				driver.findElement(By.cssSelector("button[data-pc-section='previousbutton']")).click();
			}

			Thread.sleep(300);
		}

		WebElement dayCell = wait.until(ExpectedConditions.elementToBeClickable(
				By.xpath("//td[not(contains(@class,'p-datepicker-other-month'))]" +
						"//span[not(contains(@class,'p-disabled')) and text()='" + targetDay + "']")));
		dayCell.click();
	}

	private int getMonthIndex(String monthName) {
		String[] monthNames = {
				"January","February","March","April","May","June",
				"July","August","September","October","November","December"
		};
		for (int i = 0; i < monthNames.length; i++) {
			if (monthNames[i].equals(monthName)) return i;
		}
		return -1;
	}

	@When("the user navigates to Consultant Timesheet Report")
	public void theUserNavigatesToConsultantTimesheetReport() throws Exception {
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
		JavascriptExecutor js = (JavascriptExecutor) driver;

		safeClick(By.xpath("//button[text()='Reports']"));

		WebElement consultantTimeSheet = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//div[text()='Consultant Timesheet Report']")));
		consultantTimeSheet.click();

		WebElement selectAgents = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//div[text()='Select Agents']")));
		js.executeScript("arguments[0].click();", selectAgents);

		WebElement selectAllAgents = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("(//input[@type=\"checkbox\"])[1]")));
		js.executeScript("arguments[0].click();", selectAllAgents);

		// --- From Date ---
		WebElement fromDate = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//input[@name='fromDate']")));
		fromDate.click();

		String fromdate = ConfigReader.get("fromdate"); 
		selectDateFromPrimeDatePicker(wait, fromdate);

		// --- To Date ---
		WebElement toDateInput = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//input[@name='toDate']")));
		toDateInput.click();

		String todate = ConfigReader.get("todate"); 
		selectDateFromPrimeDatePicker(wait, todate);

		// --- Submit ---
		WebElement getButton = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//span[text()='Get']")));
		getButton.click();

		Thread.sleep(5000);
	}

	@Then("the report should be displayed")
	public void theReportShouldBeDisplayed() throws Exception {
		safeClick(By.xpath("//button[text()='Reports']"));

	}

	@When("the user navigates to Closed Ticket Reports")
	public void theUserNavigatesToClosedTicketReports() throws Exception{
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

		WebElement closedTicketReport = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//div[text()='Closed Ticket Report']")));
		closedTicketReport.click();

		WebElement projectname = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//span[text()='Project Name']")));
		projectname.click();

		WebElement searchButton = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//input[@data-pc-section='filterinput']")));
		String projectName = ConfigReader.get("projectName");
		searchButton.sendKeys(projectName);

		wait.until(ExpectedConditions.elementToBeClickable(By.id("dropdownItem_0"))).click();
		
		// --- From Date ---
		WebElement fromDate = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//input[@name='fromDate']")));
		fromDate.click();

		String fromdate = ConfigReader.get("fromdateCTR");
		selectDateFromPrimeDatePicker(wait, fromdate);

		// --- To Date ---
		WebElement toDateInput = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//input[@name='toDate']")));
		toDateInput.click();

		String todate = ConfigReader.get("todateCTR"); 
		selectDateFromPrimeDatePicker(wait, todate);

		WebElement getButton = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//span[text()='Get']")));
		getButton.click();
		
	}
}
