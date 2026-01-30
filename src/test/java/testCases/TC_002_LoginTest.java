package testCases;

import org.testng.Assert;
import org.testng.annotations.Test;

import pageObjects.HomePage;
import pageObjects.LoginPage;
import pageObjects.MyAccountPage;
import testBase.BaseClass;

public class TC_002_LoginTest extends BaseClass {

    @Test(groups = {"regression", "master"})
    public void verify_login() {

        logger.info("**** Starting TC_002_LoginTest ****");
        logger.debug("capturing application debug logs....");

        try {
            // Home page
            HomePage hp = new HomePage(getDriver());
            hp.clickMyAccount();
            logger.info("clicked on myaccount link on the home page..");

            hp.clickLogin();
            logger.info("clicked on login link under myaccount..");

            // Login page
            LoginPage lp = new LoginPage(getDriver());
            logger.info("Entering valid email and password..");

            lp.setEmail(p.getProperty("email"));
            lp.setPassword(p.getProperty("password"));
            lp.clickLogin();
            logger.info("clicked on login button..");

            // My Account Page
            MyAccountPage macc = new MyAccountPage(getDriver());
            boolean targetPage = macc.isMyAccountPageExists();

            Assert.assertEquals(targetPage, true, "Login failed");

        } catch (Exception e) {
            logger.error("Test failed: " + e.getMessage(), e);
            Assert.fail("Test failed due to exception: " + e.getMessage());
        }

        logger.info("**** Finished TC_002_LoginTest ****");
    }
}