package testBase;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.util.Date;
import java.util.Properties;

import org.apache.commons.lang3.RandomStringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.Platform;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;

import org.openqa.selenium.remote.DesiredCapabilities;
import org.openqa.selenium.remote.RemoteWebDriver;

import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

public class BaseClass {

    //Thread-safe driver for parallel execution
    private static ThreadLocal<WebDriver> tlDriver = new ThreadLocal<>();

    public Logger logger;
    public Properties p;

    // always use this getter in tests/pages
    public WebDriver getDriver() {
        return tlDriver.get();
    }

    @BeforeClass(groups = {"master", "sanity", "regression"})
    @Parameters({"browser", "os"})
    public void setup(@Optional("Chrome") String br, @Optional("Windows") String os) throws IOException {

        // Load properties
        FileReader file = new FileReader(".//resources//config.properties");
        p = new Properties();
        p.load(file);

        logger = LogManager.getLogger(this.getClass());

        String executionEnv = p.getProperty("execution_env").trim().toLowerCase();

        WebDriver driver;

        if (executionEnv.equals("remote")) {

            DesiredCapabilities cap = new DesiredCapabilities();

            // Platform mapping
            if (os.equalsIgnoreCase("Windows")) cap.setPlatform(Platform.WIN11);
            else if (os.equalsIgnoreCase("Linux")) cap.setPlatform(Platform.LINUX);
            else if (os.equalsIgnoreCase("Mac")) cap.setPlatform(Platform.MAC);
            else cap.setPlatform(Platform.ANY);

            // Browser mapping
            switch (br.toLowerCase()) {
                case "chrome":
                    cap.setBrowserName("chrome");
                    break;
                case "edge":
                    cap.setBrowserName("MicrosoftEdge");
                    break;
                case "firefox":
                    cap.setBrowserName("firefox");
                    break;
                default:
                    throw new IllegalArgumentException("Invalid browser name: " + br);
            }

            // Read grid url from config if available, else default
            String hubUrl = p.getProperty("gridURL") != null
                    ? p.getProperty("gridURL").trim()
                    : "http://localhost:4444/wd/hub";

            driver = new RemoteWebDriver(new URL(hubUrl), cap);

        } else {
            //LOCAL execution (initialize only once)
            switch (br.toLowerCase()) {
                case "chrome":
                    driver = new ChromeDriver();
                    break;
                case "edge":
                    driver = new EdgeDriver();
                    break;
                case "firefox":
                    driver = new FirefoxDriver();
                    break;
                default:
                    throw new IllegalArgumentException("Invalid browser name: " + br);
            }
        }

        // store driver in ThreadLocal
        tlDriver.set(driver);

        // Driver setup
        getDriver().manage().deleteAllCookies();
        getDriver().manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        getDriver().get(p.getProperty("appURL"));
        getDriver().manage().window().maximize();
    }

    @AfterClass(groups = {"master", "sanity", "regression"})
    public void tearDown() {
        if (getDriver() != null) {
            // quit is safer for parallel (close only closes current window)
            getDriver().quit();
            tlDriver.remove();
        }
    }

    public String randomeString() {
        return RandomStringUtils.randomAlphabetic(5);
    }

    public String randomeNumber() {
        return RandomStringUtils.randomNumeric(10);
    }

    public String randomeAlphaNumberic() {
        String str = RandomStringUtils.randomAlphabetic(3);
        String num = RandomStringUtils.randomNumeric(3);
        return (str + "@" + num);
    }

    public String captureScreen(String tname) throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMddhhmmss").format(new Date());
        TakesScreenshot takesScreenshot = (TakesScreenshot) getDriver();
        File sourceFile = takesScreenshot.getScreenshotAs(OutputType.FILE);

        String targetFilePath = System.getProperty("user.dir")
                + "\\screenshots\\" + tname + "_" + timeStamp + ".png";

        File targetFile = new File(targetFilePath);
        sourceFile.renameTo(targetFile);
        return targetFilePath;
    }
}